package com.delta.pt3.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.time.Instant

enum class SyncState {
    IDLE, CHECKING, SYNCING, SYNCED, OFFLINE, ERROR, PENDING,
}

enum class BootOutcome {
    OK, NOT_AUTHED, OFFLINE_CACHED, FAILED,
}

/**
 * Single owner of planner state.
 *
 * SAFETY RULE (ported from the web app's boot-clobber guard, made stricter):
 * on launch the app ALWAYS loads fresh state from the server and uses it.
 * The local copy is only a cache for offline display — it is NEVER uploaded
 * over newer server state. Saves always send the whole server-fresh state
 * plus the user's change, so no field (and none of the 107 chapters) is
 * ever dropped.
 *
 * pt3Revised is LOCAL-ONLY: planner-api.php neither returns nor stores it,
 * so revision ticks live in SharedPreferences and are merged into memory
 * after every server load — exactly like the web app's localStorage.
 */
class PlannerRepository(context: Context) {

    private val api = PlannerApi(context)
    private val prefs: SharedPreferences =
        context.getSharedPreferences("pt3_native", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var current: PlannerState? = null

    private val _state = MutableStateFlow<PlannerState?>(null)
    val state: StateFlow<PlannerState?> = _state.asStateFlow()

    private val _sync = MutableStateFlow(SyncState.IDLE)
    val sync: StateFlow<SyncState> = _sync.asStateFlow()

    private val _authExpired = MutableStateFlow(false)
    val authExpired: StateFlow<Boolean> = _authExpired.asStateFlow()

    private var saveJob: Job? = null
    var lastSyncMs: Long = 0L
        private set

    fun currentState(): PlannerState? = current

    // ---- boot / load -------------------------------------------------------

    /**
     * Launch sequence: status check -> server load -> adopt server state ->
     * daily automation -> save if automation mutated anything.
     * Falls back to the local cache (read-only offline) when the server
     * cannot be reached.
     */
    suspend fun boot(): BootOutcome {
        _sync.value = SyncState.CHECKING
        if (!api.status()) {
            _sync.value = SyncState.IDLE
            return BootOutcome.NOT_AUTHED
        }
        val server = api.load()
        if (server == null) {
            val cached = loadCached()
            if (cached != null) {
                mergeLocalPt3Revised(cached)
                adopt(cached)
                _sync.value = SyncState.OFFLINE
                return BootOutcome.OFFLINE_CACHED
            }
            _sync.value = SyncState.ERROR
            return BootOutcome.FAILED
        }
        mergeLocalPt3Revised(server)
        val mutated = runDailyAutomation(server, "sync")
        adopt(server)
        if (mutated) {
            scheduleSave()
        } else {
            lastSyncMs = System.currentTimeMillis()
            _sync.value = SyncState.SYNCED
        }
        return BootOutcome.OK
    }

    /** Re-load fresh state from the server (e.g. pull to refresh). */
    suspend fun refresh(): Boolean {
        val server = api.load() ?: return false
        mergeLocalPt3Revised(server)
        val mutated = runDailyAutomation(server, "sync")
        adopt(server)
        if (mutated) scheduleSave() else _sync.value = SyncState.SYNCED
        return true
    }

    private fun adopt(state: PlannerState) {
        persistCache(state)
        val copy = state.deepCopy()
        current = copy
        _state.value = copy
    }

    private fun loadCached(): PlannerState? {
        val raw = prefs.getString("state_cache", null) ?: return null
        return PlannerState.parse(raw)
    }

    private fun persistCache(state: PlannerState) {
        prefs.edit().putString("state_cache", state.toJsonString()).apply()
    }

    // ---- pt3Revised (local-only) -------------------------------------------

    private fun mergeLocalPt3Revised(state: PlannerState) {
        val raw = prefs.getString("pt3revised", null) ?: return
        try {
            val obj = JSONObject(raw)
            state.root.put("pt3Revised", obj)
        } catch (e: Exception) {
            // Corrupt local ticks: keep the state's own map.
        }
    }

    private fun persistLocalPt3Revised(state: PlannerState) {
        val obj = state.root.optJSONObject("pt3Revised") ?: JSONObject()
        prefs.edit().putString("pt3revised", obj.toString()).apply()
    }

    fun togglePt3Revised(id: Int) {
        mutate { state ->
            val revised = state.pt3RevisedIds().contains(id)
            state.setPt3Revised(id, !revised)
            persistLocalPt3Revised(state)
        }
    }

    // ---- mutations ---------------------------------------------------------

    /**
     * Apply a change to the current state, persist the cache, emit a copy
     * for the UI, and schedule a debounced (600ms) server save — the same
     * rhythm as the web app's save().
     */
    fun mutate(action: (PlannerState) -> Unit) {
        val s = current ?: return
        action(s)
        s.root.put("updatedAt", Instant.now().toString())
        persistCache(s)
        val copy = s.deepCopy()
        current = copy
        _state.value = copy
        scheduleSave()
    }

    fun scheduleSave() {
        saveJob?.cancel()
        saveJob = scope.launch {
            delay(600)
            doSave()
        }
    }

    fun retrySync() {
        scope.launch { doSave() }
    }

    private suspend fun doSave() {
        val s = current ?: return
        _sync.value = SyncState.SYNCING
        val ok = api.save(s)
        if (ok) {
            lastSyncMs = System.currentTimeMillis()
            _sync.value = SyncState.SYNCED
        } else {
            // Distinguish a dead session from a dead network.
            if (!api.status()) {
                _authExpired.value = true
                _sync.value = SyncState.ERROR
            } else {
                _sync.value = SyncState.PENDING
            }
        }
    }

    // ---- auth ---------------------------------------------------------------

    suspend fun login(password: String): PlannerApi.LoginResult {
        val res = api.login(password)
        if (res is PlannerApi.LoginResult.Ok) {
            _authExpired.value = false
            boot()
        }
        return res
    }

    suspend fun checkAuth(): Boolean = api.status()

    suspend fun logout() {
        saveJob?.cancel()
        try {
            api.logout()
        } catch (e: Exception) {
            api.clearSession()
        }
        current = null
        _state.value = null
        _sync.value = SyncState.IDLE
    }

    fun clearAuthExpired() {
        _authExpired.value = false
    }
}
