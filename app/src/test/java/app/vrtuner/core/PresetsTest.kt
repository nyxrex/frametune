package app.vrtuner.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PresetsTest {
    @Test fun presetsMatchSpec() {
        val list = Presets.all(HeadsetModel.QUEST_3S)
        val p = list.associateBy { it.id }
        assertEquals(listOf("ahorro", "equilibrado", "competitivo", "calidad"), list.map { it.id })
        assertEquals("72", p["ahorro"]!!.values["refreshRate"])
        assertEquals(mapOf("refreshRate" to "90", "foveation.level" to "2"), p["equilibrado"]!!.values)
        assertEquals("120", p["competitivo"]!!.values["refreshRate"])
        assertEquals("3", p["competitivo"]!!.values["foveation.level"])
        assertEquals("1", p["calidad"]!!.values["foveation.level"])
        assertTrue(list.all { it.builtIn && "cpuLevel" !in it.values && "gpuLevel" !in it.values })
    }

    @Test fun modelFromProduct() {
        assertEquals(HeadsetModel.QUEST_3S, HeadsetModel.fromProduct("panther"))
        assertEquals(HeadsetModel.QUEST_3, HeadsetModel.fromProduct("eureka"))
        assertEquals(HeadsetModel.QUEST_2, HeadsetModel.fromProduct("hollywood"))
        assertEquals(HeadsetModel.UNKNOWN, HeadsetModel.fromProduct("x"))
    }

    @Test fun catalogOffersReportedRefreshRates() {
        val hz = SettingCatalog.forModel(HeadsetModel.QUEST_3S, listOf(72, 80, 90, 96, 100, 120)).first { it.key == "refreshRate" }
        assertEquals(ValueType.Choice(listOf("72", "80", "90", "96", "100", "120")), hz.type)
    }

    // Measured with setprop: Android's Display only reports 90 Hz on Quest 2.
    @Test fun presetRatesAreSelectableOnTestedModels() = listOf(HeadsetModel.QUEST_2, HeadsetModel.QUEST_3S).forEach { m ->
        Presets.all(m).forEach { p -> assertTrue("${m.label} ${p.id}", p.values.getValue("refreshRate").toInt() in m.rates) }
    }

    // Measured: Quest 2 in Gorilla Tag at 120 Hz stays at 85-105 FPS; a steady 90 plays better.
    @Test fun quest2CompetitiveUses90Hz() =
        assertEquals("90", Presets.all(HeadsetModel.QUEST_2).first { it.id == "competitivo" }.values["refreshRate"])
}
