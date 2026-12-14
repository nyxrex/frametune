package app.vrtuner.core

data class DeviceState(val batteryPct: Int, val charging: Boolean, val socTempC: Float)

/** Decides which profile really applies, given battery and temperature. Keeps state so it does not flip back and forth. */
class AutoRules(private val model: HeadsetModel) {
    private var saving = false
    private var thermalSteps = 0

    fun decide(wanted: Profile, s: DeviceState, o: Options): Profile {
        saving = o.autoSaver && when {
            s.charging || s.batteryPct >= o.saverPct + 5 -> false
            s.batteryPct < o.saverPct -> true
            else -> saving
        }
        thermalSteps = if (!o.thermalGuard) 0 else when {
            s.socTempC >= o.thermalC -> thermalSteps + 1
            s.socTempC <= o.thermalC - 3 -> 0
            else -> thermalSteps
        }
        val ladder = ladderFrom(wanted)
        thermalSteps = thermalSteps.coerceAtMost(ladder.lastIndex)
        return if (saving) ladder.last() else ladder[thermalSteps]
    }

    /** competitive/quality/custom → balanced → saver */
    private fun ladderFrom(wanted: Profile): List<Profile> {
        val p = Presets.all(model).associateBy { it.id }
        val saver = p.getValue("ahorro"); val balanced = p.getValue(Presets.DEFAULT_ID)
        return when (wanted.id) {
            "ahorro" -> listOf(wanted)
            Presets.DEFAULT_ID -> listOf(wanted, saver)
            else -> listOf(wanted, balanced, saver)
        }
    }
}
