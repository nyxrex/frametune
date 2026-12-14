package app.vrtuner.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AppDataTest {
    private val m = HeadsetModel.QUEST_3S

    @Test fun deletedProfileFallsBackToDefault() {
        val d = AppData(assignments = mapOf("com.AnotherAxiom.GorillaTag" to "borrado"))
        assertEquals("equilibrado", d.profileFor("com.AnotherAxiom.GorillaTag", m).id)
        assertEquals("equilibrado", d.profileFor(null, m).id)
    }

    @Test fun assignedPresetAndCustomProfiles() {
        val mine = Profile("mine", "Mine", false, mapOf("refreshRate" to "100"))
        val d = AppData(customProfiles = listOf(mine), assignments = mapOf("a" to "competitivo", "b" to "mine"), defaultProfileId = "ahorro")
        assertEquals("competitivo", d.profileFor("a", m).id)
        assertEquals("mine", d.profileFor("b", m).id)
        assertEquals("ahorro", d.profileFor("otro", m).id)
    }

    @Test fun missingDefaultFallsBackToBalanced() =
        assertEquals("equilibrado", AppData(defaultProfileId = "nada").profileFor(null, m).id)
}
