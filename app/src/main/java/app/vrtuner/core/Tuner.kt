package app.vrtuner.core

import app.vrtuner.adb.Shell
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Applies profiles through the shell, remembering which keys it set so it can clear them later. */
class Tuner(private val shell: Shell) {
    private val mutex = Mutex()
    private val _active = MutableStateFlow<Profile?>(null)
    val active: StateFlow<Profile?> = _active
    private var setKeys: Set<String> = emptySet()
    private var pending: Profile? = null

    suspend fun apply(p: Profile) = mutex.withLock { applyLocked(p, force = false) }

    /** After reconnecting: apply what is pending, or reapply the active profile in case it was lost (idempotent). */
    suspend fun onReconnected() = mutex.withLock {
        (pending ?: _active.value)?.let { applyLocked(it, force = true) }
    }

    /** Factory reset: clears what the app set, plus `extraKeys` (e.g. the whole catalog). */
    suspend fun resetAll(extraKeys: Set<String> = emptySet()) = mutex.withLock {
        val keys = setKeys + extraKeys
        if (keys.isEmpty()) return@withLock
        shell.run(Commands.reset(keys)).onSuccess {
            setKeys = emptySet(); _active.value = null; pending = null
        }
    }

    private suspend fun applyLocked(p: Profile, force: Boolean) {
        if (!force && p == _active.value && pending == null) return
        if (!shell.connected.value) { pending = p; return }
        shell.run(Commands.apply(p.values, setKeys))
            .onSuccess { setKeys = p.values.keys; _active.value = p; pending = null }
            .onFailure { pending = p }
    }
}
