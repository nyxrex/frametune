package app.vrtuner.adb

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Headset shell over local ADB. Never throws to callers. */
class AdbShell private constructor(private val ctx: Context) : Shell {
    private val adb = AdbManager.get(ctx)
    private val mutex = Mutex()
    private val _connected = MutableStateFlow(false)
    override val connected: StateFlow<Boolean> = _connected

    /** Granted once from a PC with `pm grant app.frametune android.permission.WRITE_SECURE_SETTINGS`. */
    fun hasSetupPermission(): Boolean =
        ctx.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED

    fun wirelessEnabled(): Boolean = Settings.Global.getInt(ctx.contentResolver, "adb_wifi_enabled", 0) == 1

    private fun enableWireless(): Boolean =
        runCatching { Settings.Global.putInt(ctx.contentResolver, "adb_wifi_enabled", 1) }.getOrDefault(false)

    /** 5555 if the PC left it open; otherwise turns on wireless debugging and connects over TLS (port found by mDNS). */
    suspend fun reconnect(): Boolean = mutex.withLock {
        if (_connected.value && ping()) return@withLock true
        // A fresh connection sometimes does not answer: check it with an echo and retry.
        var ok = false
        for (i in 1..3) {
            runCatching { adb.disconnect() }
            val linked = attempt { adb.connectLocal(LEGACY_PORT) } || (hasSetupPermission() && wireless() && attempt { adb.connectTlsAuto() })
            if (!linked) break
            if (ping()) { ok = true; break }
            Log.w(TAG, "connection not answering (attempt $i)")
        }
        _connected.value = ok
        ok
    }

    override suspend fun run(cmd: String): Result<String> {
        if (!_connected.value) return Result.failure(IllegalStateException("ADB desconectado"))
        val first = runCatching { adb.run(cmd) }
        if (first.isSuccess) return first
        Log.w(TAG, "shell failed, reconnecting and retrying once", first.exceptionOrNull())
        _connected.value = false
        if (!reconnect()) return first
        return runCatching { adb.run(cmd) }.onFailure {
            Log.w(TAG, "shell failed again, marking disconnected", it)
            _connected.value = false
        }
    }

    /** It is off after a restart: turn it on and give adbd time to open the TLS port. */
    private suspend fun wireless(): Boolean {
        if (wirelessEnabled()) return true
        if (!enableWireless()) return false
        kotlinx.coroutines.delay(3_000)
        return true
    }

    private suspend fun ping(): Boolean = runCatching { adb.run("echo ok", timeoutMs = 3_000).trim() == "ok" }.getOrDefault(false)

    private suspend fun attempt(f: suspend () -> Boolean): Boolean =
        runCatching { f() }.onFailure { Log.i(TAG, "connection attempt failed: ${it.message}") }.getOrDefault(false)

    companion object {
        private const val TAG = "vrtuner"
        const val LEGACY_PORT = 5555
        @Volatile private var instance: AdbShell? = null
        fun get(ctx: Context): AdbShell =
            instance ?: synchronized(this) { instance ?: AdbShell(ctx.applicationContext).also { instance = it } }
    }
}
