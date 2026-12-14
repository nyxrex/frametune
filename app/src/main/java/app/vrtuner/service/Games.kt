package app.vrtuner.service

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.drawable.Drawable

data class Game(val pkg: String, val name: String, val icon: Drawable?)

/** Games = user-installed apps that open with MAIN + LAUNCHER or MAIN + Meta's VR category. */
object Games {
    const val VR_CATEGORY = "com.oculus.intent.category.VR"
    private val SKIP_PREFIXES = listOf("com.oculus.", "com.meta.")

    fun list(ctx: Context): List<Game> {
        val pm = ctx.packageManager
        return listOf(Intent.CATEGORY_LAUNCHER, VR_CATEGORY)
            .flatMap { pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(it), 0) }
            .map { it.activityInfo.applicationInfo }
            .filter { it.flags and ApplicationInfo.FLAG_SYSTEM == 0 && it.packageName != ctx.packageName && SKIP_PREFIXES.none(it.packageName::startsWith) }
            .distinctBy { it.packageName }
            .map { Game(it.packageName, pm.getApplicationLabel(it).toString(), runCatching { pm.getApplicationIcon(it) }.getOrNull()) }
            .sortedBy { it.name.lowercase() }
    }

    fun launchIntent(ctx: Context, pkg: String): Intent? {
        ctx.packageManager.getLaunchIntentForPackage(pkg)?.let { return it }
        val vr = Intent(Intent.ACTION_MAIN).addCategory(VR_CATEGORY).setPackage(pkg)
        val info = ctx.packageManager.queryIntentActivities(vr, 0).firstOrNull()?.activityInfo ?: return null
        return vr.setClassName(info.packageName, info.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
