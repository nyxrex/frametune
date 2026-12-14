package app.vrtuner.core

object Thermal {
    const val CMD = "dumpsys thermalservice"
    // 3S calibration: the "Cached temperatures" section never updates (stuck at 55.47 °C while playing); the HAL one does.
    // The system throttles on its own at 89/92/95 °C (soc-usr thresholds).
    // Quest 2 has no soc-usr: take the hottest chip, CPU or GPU sensor (they throttle at 95 °C).
    private val SOC = Regex("""mValue=([\d.]+), mType=\d+, mName=(soc-usr|cpuss-[\w-]+|gpuss-[\w-]+)""")

    fun socFromDumpsys(text: String): Float? {
        val live = text.substringAfter("Current temperatures from HAL:", "").substringBefore("Current cooling devices")
        return SOC.findAll(live).mapNotNull { it.groupValues[1].toFloatOrNull() }.maxOrNull()
    }
}
