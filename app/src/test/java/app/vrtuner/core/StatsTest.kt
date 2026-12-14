package app.vrtuner.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StatsTest {
    @Test fun drainPerHourIgnoresChargingAndShort() {
        val h = 3_600_000L
        val s = listOf(
            Session("g", "competitivo", 0, h, 100, 70, false), Session("g", "competitivo", 0, h / 2, 70, 50, false),
            Session("g", "competitivo", 0, h, 50, 60, true), Session("g", "competitivo", 0, 60_000, 50, 49, false),
        )
        assertEquals(33.33, Stats.drainPerHour(s)!!, 0.01)
        assertEquals(151, Stats.minutes(s))
        assertNull(Stats.drainPerHour(emptyList()))
    }

    @Test fun sessionLineRoundTripAndBadLinesSkipped() {
        val s = Session("com.x", "ahorro", 1, 2, 90, 80, false)
        assertEquals(listOf(s), Stats.parse(Stats.line(s) + "\n{roto\n\n"))
    }
}
