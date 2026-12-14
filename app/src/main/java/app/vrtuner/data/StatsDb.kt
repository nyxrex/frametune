package app.vrtuner.data

import android.content.Context
import app.vrtuner.core.Session
import app.vrtuner.core.Stats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Play sessions, one per line in a private app file. */
class StatsDb(ctx: Context) {
    private val file = File(ctx.filesDir, "sessions.jsonl")

    suspend fun add(s: Session) = withContext(Dispatchers.IO) { file.appendText(Stats.line(s) + "\n") }

    suspend fun since(ms: Long): List<Session> = withContext(Dispatchers.IO) {
        if (file.exists()) Stats.parse(file.readText()).filter { it.endMs >= ms } else emptyList()
    }

    suspend fun clear() = withContext(Dispatchers.IO) { file.delete(); Unit }
}
