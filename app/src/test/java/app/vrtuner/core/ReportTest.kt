package app.vrtuner.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportTest {
    @Test fun headerThenOnlyTheLastLogLines() {
        val log = (1..10).joinToString("\n") { "line $it" }
        val r = Report.build(listOf("Version" to "0.1.0", "Headset" to "Quest 3S"), log, maxLines = 3)
        assertTrue(r.startsWith("Version: 0.1.0\nHeadset: Quest 3S\n"))
        assertEquals(listOf("line 8", "line 9", "line 10"), r.substringAfter(Report.LOG_HEADER).trim().lines())
    }
}
