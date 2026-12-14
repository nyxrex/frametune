package app.vrtuner.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class AutoRulesTest {
    private val comp = Presets.all(HeadsetModel.QUEST_3S).first { it.id == "competitivo" }

    @Test fun batteryHysteresisNoFlapping() {
        val r = AutoRules(HeadsetModel.QUEST_3S); val o = Options(autoSaver = true, saverPct = 20, thermalC = 45)
        assertEquals("ahorro", r.decide(comp, DeviceState(19, false, 30f), o).id)
        assertEquals("ahorro", r.decide(comp, DeviceState(21, false, 30f), o).id)
        assertEquals("ahorro", r.decide(comp, DeviceState(24, false, 30f), o).id)
        assertEquals("competitivo", r.decide(comp, DeviceState(25, false, 30f), o).id)
        assertEquals("competitivo", r.decide(comp, DeviceState(10, true, 30f), o).id)
    }

    @Test fun thermalStepsDownAndRecovers() {
        val r = AutoRules(HeadsetModel.QUEST_3S); val o = Options(thermalGuard = true, thermalC = 45)
        assertEquals("equilibrado", r.decide(comp, DeviceState(80, false, 46f), o).id)
        assertEquals("ahorro", r.decide(comp, DeviceState(80, false, 46f), o).id)
        assertEquals("ahorro", r.decide(comp, DeviceState(80, false, 43f), o).id)
        assertEquals("competitivo", r.decide(comp, DeviceState(80, false, 41.9f), o).id)
    }

    @Test fun disabledOptionsPassThrough() {
        val r = AutoRules(HeadsetModel.QUEST_3S); val p = Presets.all(HeadsetModel.QUEST_3S)[2]
        assertSame(p, r.decide(p, DeviceState(5, false, 90f), Options(thermalC = 45)))
    }
}
