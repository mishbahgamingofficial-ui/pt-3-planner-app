package com.delta.pt3.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AuthState {
    CHECKING, LOGGED_OUT, LOGGED_IN, LOAD_FAILED,
}

/**
 * UI-facing state and actions. All planner mutations go through here so
 * XP feedback and the Daily Challenge bonus stay consistent.
 */
class PlannerViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = PlannerRepository(app.applicationContext)

    val state = repo.state
    val sync = repo.sync
    val authExpired = repo.authExpired

    private val _auth = MutableStateFlow(AuthState.CHECKING)
    val auth: StateFlow<AuthState> = _auth.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _loginBusy = MutableStateFlow(false)
    val loginBusy: StateFlow<Boolean> = _loginBusy.asStateFlow()

    private val _toast = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast.asStateFlow()

    val derived: StateFlow<Derived?> = repo.state
        .map { it?.let { s -> computeDerived(s) } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Last successful server sync, epoch ms (0 = never). Read at composition. */
    val lastSyncMs: Long get() = repo.lastSyncMs

    val challenge: StateFlow<DailyChallenge?> = combine(repo.state, derived) { s, d ->
        if (s != null && d != null) computeDailyChallenge(s, d) else null
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        boot()
    }

    fun boot() {
        viewModelScope.launch {
            _auth.value = AuthState.CHECKING
            when (repo.boot()) {
                BootOutcome.OK, BootOutcome.OFFLINE_CACHED -> _auth.value = AuthState.LOGGED_IN
                BootOutcome.NOT_AUTHED -> _auth.value = AuthState.LOGGED_OUT
                BootOutcome.FAILED -> _auth.value = AuthState.LOAD_FAILED
            }
        }
    }

    fun login(password: String) {
        viewModelScope.launch {
            _loginBusy.value = true
            _loginError.value = null
            when (repo.login(password)) {
                is PlannerApi.LoginResult.Ok -> _auth.value = AuthState.LOGGED_IN
                is PlannerApi.LoginResult.WrongPassword ->
                    _loginError.value = "Galat password — dobara try karo"
                is PlannerApi.LoginResult.Blocked ->
                    _loginError.value = "Bahut baar galat — 10 minute baad try karo"
                is PlannerApi.LoginResult.NetworkError ->
                    _loginError.value = "Login nahi ho paya — net check karke dobara try karo."
            }
            _loginBusy.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            repo.logout()
            _auth.value = AuthState.LOGGED_OUT
        }
    }

    fun showToast(msg: String) {
        _toast.value = msg
    }

    fun clearToast() {
        _toast.value = null
    }

    fun onAuthExpiredShown() {
        repo.clearAuthExpired()
        _auth.value = AuthState.LOGGED_OUT
        _loginError.value = "Session khatam ho gaya — dobara login karo."
    }

    fun refresh() {
        viewModelScope.launch { repo.refresh() }
    }

    fun retrySync() {
        repo.retrySync()
    }

    // ---- user actions (all XP-awarding, exactly like the web app) ----------

    private fun mutateWithXpFeedback(action: (PlannerState) -> Unit) {
        val before = repo.currentState()?.profile()?.xp ?: 0
        repo.mutate(action)
        val after = repo.currentState()?.profile()?.xp ?: 0
        if (after > before) _toast.value = "+${after - before} XP ⚡"
        checkDailyBonus()
    }

    /** Daily Challenge all-done bonus (+10 XP, event auto-dc-bonus-<today>). */
    private fun checkDailyBonus() {
        val s = repo.currentState() ?: return
        val d = computeDerived(s)
        val ch = computeDailyChallenge(s, d)
        if (ch.bonusDue) {
            repo.mutate { awardXp(it, "task", "auto-dc-bonus-" + todayStr()) }
            _toast.value = "🏆 Daily Challenge complete! +10 BONUS XP"
        }
    }

    fun toggleTask(id: Int, done: Boolean) {
        mutateWithXpFeedback { doToggleTask(it, id, done) }
    }

    fun chapterDone(id: Int) {
        mutateWithXpFeedback { doChapterDone(it, id) }
    }

    fun lecturePlus(id: Int) {
        mutateWithXpFeedback { doLecturePlus(it, id) }
    }

    fun addRevision(id: Int) {
        mutateWithXpFeedback { addRevision(it, id) }
    }

    fun undoChapter(id: Int) {
        repo.mutate { undoChapter(it, id) }
        _toast.value = "Chapter wapas Doing me kar diya"
    }

    fun togglePt3Revised(id: Int) {
        repo.togglePt3Revised(id)
    }

    fun repairStreak() {
        var repaired = false
        repo.mutate { repaired = repairStreak(it) }
        if (repaired) _toast.value = "Streak repair ho gayi!"
    }

    fun setGoal(xp: Int) {
        repo.mutate { it.putProfile(it.profile().copy(goalXp = xp)) }
    }

    fun claimChest() {
        var claimed = false
        repo.mutate { claimed = checkChest(it) }
        if (claimed) _toast.value = "🎁 Chest khula: +25 stars ⭐"
    }
}
