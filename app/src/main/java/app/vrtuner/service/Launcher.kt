package app.vrtuner.service

import android.content.Context
import app.vrtuner.App
import app.vrtuner.data.Store

object Launcher {
    /** Applies the game's profile, then opens it. Returns false if the game cannot be opened. */
    suspend fun play(ctx: Context, pkg: String): Boolean {
        val app = ctx.applicationContext as App
        val intent = Games.launchIntent(ctx, pkg) ?: return false
        app.tuner.apply(Store.get(ctx).current().profileFor(pkg, app.model))
        ctx.startActivity(intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
        return true
    }
}
