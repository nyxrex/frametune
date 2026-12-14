package app.vrtuner.service

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import app.vrtuner.adb.Shell
import app.vrtuner.core.DeviceState

class DeviceSensors(private val ctx: Context, private val shell: Shell) {
    /** `withSoc`: read the chip temperature through the shell (only when the heat guard is on). */
    suspend fun read(withSoc: Boolean): DeviceState {
        val b = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = b?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = b?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val plugged = (b?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0
        val battTemp = (b?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
        val soc = if (withSoc) socTemp() else null
        return DeviceState(if (level < 0) 100 else level * 100 / scale, plugged, soc ?: battTemp)
    }

    private suspend fun socTemp(): Float? = shell.run(app.vrtuner.core.Thermal.CMD).getOrNull()?.let(app.vrtuner.core.Thermal::socFromDumpsys)
}
