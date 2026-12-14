package app.vrtuner.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {
    private val cat = SettingCatalog.forModel(HeadsetModel.QUEST_3S, listOf(72, 90, 120)).associateBy { it.key }

    @Test fun keysWithNoVisibleEffectAreExpertOnly() {
        val hidden = cat.values.filter { it.expertOnly }.map { it.key }.toSet()
        assertEquals(setOf("brightnessScale", "desaturationFactor", "forceAdaptiveNightDisplay", "forceSpaceWarp", "adaptiveSpaceWarp", "forceBicubic"), hidden)
    }

    @Test fun calibratedChoicesAreSafeAndApplyAtLaunch() {
        val tint = cat.getValue("colorScale")
        assertTrue(tint.needsLaunch && cat.getValue("taa.sharpening").needsLaunch)
        val opts = (tint.type as ValueType.Choice).options + (cat.getValue("textureWidth").type as ValueType.Choice).options
        assertTrue(opts.all(Commands::isSafeValue))
        assertTrue("2112" in opts && "2208" in (cat.getValue("textureHeight").type as ValueType.Choice).options)
    }

    @Test fun everyVisibleSettingExplainsItself() =
        assertTrue(cat.values.filter { !it.expertOnly && it.help.isBlank() }.map { it.key }.toString(), cat.values.none { !it.expertOnly && it.help.isBlank() })
}
