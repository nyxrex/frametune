package app.vrtuner.core

object Presets {
    const val DEFAULT_ID = "equilibrado"

    // shortcut: no resolution in Saver/Quality until the default per model is known.
    fun all(m: HeadsetModel): List<Profile> = listOf(
        Profile("ahorro", "Saver", true, mapOf("refreshRate" to "72", "foveation.level" to "3")),
        Profile(DEFAULT_ID, "Balanced", true, mapOf("refreshRate" to "90", "foveation.level" to "2")),
        // Quest 2 cannot hold 120 Hz in Gorilla Tag (85-105 FPS measured): there Competitive runs a steady 90.
        Profile("competitivo", "Competitive", true, mapOf("refreshRate" to if (m == HeadsetModel.QUEST_2) "90" else "120", "foveation.level" to "3")),
        Profile("calidad", "Quality", true, mapOf("refreshRate" to "90", "foveation.level" to "1")),
    )
}
