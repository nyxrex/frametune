package app.vrtuner.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** After a restart: starts the service, which turns on wireless debugging and reapplies the profile. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) TunerService.start(ctx)
    }
}
