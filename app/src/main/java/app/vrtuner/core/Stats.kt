package app.vrtuner.core

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class Session(
    val pkg: String, val profileId: String, val startMs: Long, val endMs: Long,
    val startPct: Int, val endPct: Int, val charging: Boolean,
)

object Stats {
    private const val MIN_MS = 5 * 60_000L
    private val json = Json { ignoreUnknownKeys = true }

    /** Battery % per hour; ignores sessions while charging or under 5 min. */
    fun drainPerHour(sessions: List<Session>): Double? {
        val valid = sessions.filter { !it.charging && it.endMs - it.startMs >= MIN_MS }
        if (valid.isEmpty()) return null
        val hours = valid.sumOf { it.endMs - it.startMs } / 3_600_000.0
        return valid.sumOf { it.startPct - it.endPct } / hours
    }

    fun minutes(sessions: List<Session>): Long = sessions.sumOf { it.endMs - it.startMs } / 60_000

    fun line(s: Session): String = json.encodeToString(Session.serializer(), s)

    /** One session per line; a broken line (power cut mid-write) is skipped. */
    fun parse(text: String): List<Session> = text.lineSequence().filter { it.isNotBlank() }
        .mapNotNull { runCatching { json.decodeFromString(Session.serializer(), it) }.getOrNull() }.toList()
}
