package app.vrtuner.core

/** Plain-text bug report. Never sent: saved to Downloads, and the person decides who gets it. */
object Report {
    /** Where to send reports; empty = no contact published yet. */
    const val CONTACT = "nyrexx_"
    const val LOG_HEADER = "--- Latest app messages ---"

    fun build(info: List<Pair<String, String>>, log: String, maxLines: Int = 300): String =
        info.joinToString("\n", postfix = "\n") { (k, v) -> "$k: $v" } + "\n$LOG_HEADER\n" + log.lines().takeLast(maxLines).joinToString("\n")
}
