package com.delta.pt3.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * HTTP client for planner-api.php on glaxfy.in.
 *
 * Endpoints (see planner-api.php): ping | status (GET) | login (POST
 * {password}) | logout (POST) | load (GET, session) | save (POST {state}).
 * Auth is a PHP session cookie (HttpOnly, Secure, 30 days) held by the
 * CookieJar below and persisted in SharedPreferences so login survives
 * app restarts. No secret is ever stored in code. CORS does not apply to
 * native HTTP clients, and OkHttp sends no Origin header, so the API's
 * light CSRF origin check never triggers.
 */
class PlannerApi(context: Context) {

    companion object {
        const val BASE_URL = "https://glaxfy.in/planner-api.php"
        private const val PREFS = "pt3_api"
        private const val KEY_COOKIES = "cookies_json"
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private val cookieJar = PersistentCookieJar(prefs)

    private val client: OkHttpClient = OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    sealed class LoginResult {
        object Ok : LoginResult()
        object WrongPassword : LoginResult()
        object Blocked : LoginResult()
        object NetworkError : LoginResult()
    }

    /** GET ?action=status — true when the stored session is still authed. */
    suspend fun status(): Boolean = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$BASE_URL?action=status").get().build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@withContext false
                val body = res.body?.string() ?: return@withContext false
                val obj = JSONObject(body)
                obj.optBoolean("ok", false) && obj.optBoolean("authed", false)
            }
        } catch (e: IOException) {
            false
        } catch (e: Exception) {
            false
        }
    }

    /** POST ?action=login {password}. 5 wrong tries -> 10-min block (429). */
    suspend fun login(password: String): LoginResult = withContext(Dispatchers.IO) {
        try {
            val body = JSONObject().put("password", password).toString()
                .toRequestBody(jsonMedia)
            val req = Request.Builder().url("$BASE_URL?action=login").post(body).build()
            client.newCall(req).execute().use { res ->
                when (res.code) {
                    200 -> {
                        val obj = JSONObject(res.body?.string() ?: "{}")
                        if (obj.optBoolean("ok", false)) LoginResult.Ok else LoginResult.WrongPassword
                    }
                    401 -> LoginResult.WrongPassword
                    429 -> LoginResult.Blocked
                    else -> LoginResult.NetworkError
                }
            }
        } catch (e: IOException) {
            LoginResult.NetworkError
        } catch (e: Exception) {
            LoginResult.NetworkError
        }
    }

    /** GET ?action=load — the full server state, normalized like the web app. */
    suspend fun load(): PlannerState? = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$BASE_URL?action=load").get().build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@withContext null
                val body = res.body?.string() ?: return@withContext null
                val obj = JSONObject(body)
                if (!obj.optBoolean("ok", false)) return@withContext null
                val stateObj = obj.optJSONObject("state") ?: return@withContext null
                PlannerState.normalize(stateObj)
            }
        } catch (e: IOException) {
            null
        } catch (e: Exception) {
            null
        }
    }

    /**
     * POST ?action=save {state} — sends the COMPLETE state (all 107 chapters,
     * tasks, profile, days, xpEvents). Returns false on network/401/500.
     */
    suspend fun save(state: PlannerState): Boolean = withContext(Dispatchers.IO) {
        try {
            val body = JSONObject().put("state", state.root).toString()
                .toRequestBody(jsonMedia)
            val req = Request.Builder().url("$BASE_URL?action=save").post(body).build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@withContext false
                val obj = JSONObject(res.body?.string() ?: "{}")
                obj.optBoolean("ok", false)
            }
        } catch (e: IOException) {
            false
        } catch (e: Exception) {
            false
        }
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url("$BASE_URL?action=logout")
                .post(ByteArray(0).toRequestBody(null)).build()
            client.newCall(req).execute().close()
        } catch (e: Exception) {
            // Best effort — session is dead locally either way.
        } finally {
            cookieJar.clear()
        }
    }

    fun clearSession() = cookieJar.clear()

    /** CookieJar that persists the PHP session cookie across app restarts. */
    private class PersistentCookieJar(
        private val prefs: SharedPreferences,
    ) : CookieJar {

        private val lock = Any()

        private fun readStored(): MutableMap<String, Cookie> {
            val out = LinkedHashMap<String, Cookie>()
            val raw = prefs.getString(KEY_COOKIES, null) ?: return out
            try {
                val obj = JSONObject(raw)
                val now = System.currentTimeMillis()
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val c = obj.optJSONObject(k) ?: continue
                    if (c.optLong("expiresAt", Long.MAX_VALUE) <= now) continue
                    val cookie = Cookie.Builder()
                        .name(c.optString("name", k))
                        .value(c.optString("value", ""))
                        .domain(c.optString("domain", "glaxfy.in"))
                        .path(c.optString("path", "/"))
                        .expiresAt(c.optLong("expiresAt", Long.MAX_VALUE))
                        .apply {
                            if (c.optBoolean("secure", true)) secure()
                            if (c.optBoolean("httpOnly", true)) httpOnly()
                        }
                        .build()
                    out[k] = cookie
                }
            } catch (e: Exception) {
                // Corrupt cookie store: start clean.
            }
            return out
        }

        private fun writeStored(map: Map<String, Cookie>) {
            val obj = JSONObject()
            for ((k, c) in map) {
                val o = JSONObject()
                o.put("name", c.name)
                o.put("value", c.value)
                o.put("domain", c.domain)
                o.put("path", c.path)
                o.put("expiresAt", c.expiresAt)
                o.put("secure", c.secure)
                o.put("httpOnly", c.httpOnly)
                obj.put(k, o)
            }
            prefs.edit().putString(KEY_COOKIES, obj.toString()).apply()
        }

        override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
            synchronized(lock) {
                val stored = readStored()
                for (c in cookies) stored[c.name] = c
                writeStored(stored)
            }
        }

        override fun loadForRequest(url: HttpUrl): List<Cookie> {
            synchronized(lock) {
                val now = System.currentTimeMillis()
                return readStored().values.filter { it.expiresAt > now && it.matches(url) }
            }
        }

        fun clear() {
            synchronized(lock) {
                prefs.edit().remove(KEY_COOKIES).apply()
            }
        }
    }
}
