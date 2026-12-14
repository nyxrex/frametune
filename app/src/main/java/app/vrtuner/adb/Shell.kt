package app.vrtuner.adb

import kotlinx.coroutines.flow.StateFlow

/** The headset's own shell. Never throws: errors come back as Result.failure. */
interface Shell {
    val connected: StateFlow<Boolean>
    suspend fun run(cmd: String): Result<String>
}
