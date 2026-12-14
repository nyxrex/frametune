package app.vrtuner.core

enum class Section(val label: String) {
    PERFORMANCE("Performance"), RESOLUTION("Resolution"), QUALITY("Image quality"),
    SMOOTHNESS("Smoothness"), COLOR("Color & display"), CAPTURE("Recording")
}

sealed interface ValueType {
    data class Choice(val options: List<String>) : ValueType
    data class IntRange(val min: Int, val max: Int) : ValueType
    data class FloatRange(val min: Float, val max: Float) : ValueType
    data object Toggle : ValueType
}

/** `key` has no `debug.oculus.` prefix. */
data class SettingDef(
    val key: String,
    val section: Section,
    val label: String,
    val type: ValueType,
    val needsLaunch: Boolean,
    val expertOnly: Boolean = false,
    /** One sentence: what it does and what it costs. */
    val help: String = "",
)

object SettingCatalog {
    // Calibrated on Quest 3S with Gorilla Tag (docs/calibration.md): keys with no visible effect are Expert only.
    fun forModel(m: HeadsetModel, refreshRates: List<Int>): List<SettingDef> = listOf(
        SettingDef("refreshRate", Section.PERFORMANCE, "Refresh rate", ValueType.Choice(refreshRates.map(Int::toString)), needsLaunch = false, help = "More Hz: smoother with less lag, but uses more battery and runs hotter."),
        SettingDef("cpuLevel", Section.PERFORMANCE, "CPU level", ValueType.IntRange(0, 5), needsLaunch = false, help = "Minimum processor power. The system already raises it on its own when needed."),
        SettingDef("gpuLevel", Section.PERFORMANCE, "GPU level", ValueType.IntRange(0, 5), needsLaunch = false, help = "Minimum graphics power. Higher: fewer stutters, more power use."),
        SettingDef("adaptiveRefreshRate", Section.PERFORMANCE, "Adaptive Hz", ValueType.Toggle, needsLaunch = false, help = "Lowers Hz only when the game can't keep up, to avoid stutters."),
        SettingDef("textureWidth", Section.RESOLUTION, "Render width", ValueType.Choice(listOf("1440", "1832", "2112")), needsLaunch = true, help = "Resolution the game is drawn at. Higher: sharper and heavier."),
        SettingDef("textureHeight", Section.RESOLUTION, "Render height", ValueType.Choice(listOf("1536", "1920", "2208")), needsLaunch = true, help = "Goes with the width: raise both together."),
        SettingDef("dynResScaler", Section.RESOLUTION, "Dynamic resolution", ValueType.Toggle, needsLaunch = true, help = "Lowers resolution in heavy moments to keep FPS up."),
        SettingDef("foveation.level", Section.QUALITY, "Foveated rendering (game-dependent)", ValueType.Choice(listOf("0", "1", "2", "3", "4")), needsLaunch = false, help = "Draws the edges with less detail to gain FPS. Some games use their own."),
        SettingDef("foveation.dynamic", Section.QUALITY, "Dynamic foveation", ValueType.Toggle, needsLaunch = false, help = "Raises foveation only when the game needs it."),
        SettingDef("msaaLevel", Section.QUALITY, "Antialiasing (MSAA, may blur)", ValueType.Choice(listOf("1", "2", "4")), needsLaunch = true, help = "Smooths jagged edges. Some games look blurrier."),
        SettingDef("taa.sharpening", Section.QUALITY, "Sharpness", ValueType.FloatRange(0f, 1f), needsLaunch = true, help = "Makes the image a bit sharper."),
        SettingDef("forceBicubic", Section.QUALITY, "Bicubic filter", ValueType.Toggle, needsLaunch = true, expertOnly = true, help = "Smoother texture filter. No visible difference in testing."),
        SettingDef("forcePanelAntiAliasing", Section.QUALITY, "Menu antialiasing", ValueType.Toggle, needsLaunch = false, help = "Smooths the edges of menus and windows."),
        SettingDef("forceSpaceWarp", Section.SMOOTHNESS, "Forced Space Warp", ValueType.Toggle, needsLaunch = false, expertOnly = true, help = "Generates in-between frames. May leave artifacts when you move."),
        SettingDef("adaptiveSpaceWarp", Section.SMOOTHNESS, "Adaptive Space Warp", ValueType.Toggle, needsLaunch = false, expertOnly = true, help = "Turns on Space Warp only when the game can't keep up."),
        SettingDef("brightnessScale", Section.COLOR, "Brightness scale", ValueType.FloatRange(0.5f, 1.5f), needsLaunch = false, expertOnly = true, help = "Game brightness. Made no difference in testing."),
        SettingDef("colorScale", Section.COLOR, "Color tone", ValueType.Choice(listOf("1.0,0.95,0.8", "1.0,0.9,0.65", "0.85,0.95,1.0")), needsLaunch = true, help = "Image tone. Warm is easier on the eyes at night."),
        SettingDef("desaturationFactor", Section.COLOR, "Desaturation", ValueType.FloatRange(0f, 1f), needsLaunch = false, expertOnly = true, help = "Removes color from the image."),
        SettingDef("forceAdaptiveNightDisplay", Section.COLOR, "Night mode", ValueType.Toggle, needsLaunch = false, expertOnly = true, help = "Automatically warmer tone at night."),
        SettingDef("fullRateCapture", Section.CAPTURE, "Record at full FPS", ValueType.Toggle, needsLaunch = false, help = "Your recordings come out at the same FPS as the game. Uses more power."),
    )
}
