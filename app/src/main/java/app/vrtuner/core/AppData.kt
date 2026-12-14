package app.vrtuner.core

import kotlinx.serialization.Serializable

@Serializable
data class Options(
    val autoSaver: Boolean = false,
    val saverPct: Int = 20,
    val thermalGuard: Boolean = false,
    val thermalC: Int = 80, // 3S calibration: ~68 °C playing at 120 Hz; the system throttles at 89 °C
    val stats: Boolean = false,
    val backup: Boolean = true,
    /** UI style: frametune, azul (blue) or oled (black). */
    val theme: String = "frametune",
    /** UI language (I18n.LANGS). */
    val lang: String = "en",
)

@Serializable
data class AppData(
    val version: Int = 1,
    val customProfiles: List<Profile> = emptyList(),
    val defaultProfileId: String = Presets.DEFAULT_ID,
    /** game package → profile id */
    val assignments: Map<String, String> = emptyMap(),
    val options: Options = Options(),
) {
    fun allProfiles(m: HeadsetModel): List<Profile> = Presets.all(m) + customProfiles

    /** The game's profile; if none or deleted, the default one; if that is gone too, Balanced. */
    fun profileFor(pkg: String?, m: HeadsetModel): Profile {
        val all = allProfiles(m).associateBy { it.id }
        return pkg?.let { assignments[it] }?.let(all::get)
            ?: all[defaultProfileId]
            ?: all.getValue(Presets.DEFAULT_ID)
    }
}
