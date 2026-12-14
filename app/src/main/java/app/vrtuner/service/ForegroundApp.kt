package app.vrtuner.service

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process
import app.vrtuner.adb.Shell

/** Package of the foreground activity. */
class ForegroundApp(private val ctx: Context, private val shell: Shell) {
    private val usm = ctx.getSystemService(UsageStatsManager::class.java)
    private var last: String? = null
    private var since = System.currentTimeMillis() - 10 * 60_000

    fun hasUsageAccess(): Boolean = ctx.getSystemService(AppOpsManager::class.java)
        .unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName) == AppOpsManager.MODE_ALLOWED

    /** The app grants this to itself through its ADB shell (once). */
    suspend fun grantUsageAccess(): Boolean =
        hasUsageAccess() || shell.run("appops set ${ctx.packageName} GET_USAGE_STATS allow").isSuccess && hasUsageAccess()

    suspend fun current(): String? {
        if (!hasUsageAccess()) return fromShell()
        val now = System.currentTimeMillis()
        val events = usm.queryEvents(since, now)
        since = now
        val e = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(e)
            if (e.eventType == UsageEvents.Event.ACTIVITY_RESUMED) last = e.packageName
        }
        return last
    }

    private suspend fun fromShell(): String? = shell.run("dumpsys activity activities | grep -m1 ResumedActivity").getOrNull()
        ?.let { RESUMED.find(it)?.groupValues?.get(1) }

    private companion object {
        val RESUMED = Regex("""u\d+ ([\w.]+)/""")
    }
}
