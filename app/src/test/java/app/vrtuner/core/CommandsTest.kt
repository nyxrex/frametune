package app.vrtuner.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandsTest {
    @Test fun buildsSingleCommandAndClearsDropped() = assertEquals(
        "setprop debug.oculus.refreshRate 90; setprop debug.oculus.msaaLevel ''",
        Commands.apply(mapOf("refreshRate" to "90"), setOf("refreshRate", "msaaLevel")),
    )

    @Test fun rejectsShellMetacharacters() {
        listOf("90; reboot", "1 2", "\$(id)", "a'b", "a\"b", "1\nreboot", "`id`", "a|b", "a>b", "x".repeat(65)).forEach { v ->
            assertThrows(v, IllegalArgumentException::class.java) { Commands.apply(mapOf("refreshRate" to v), emptySet()) }
        }
    }

    @Test fun acceptsNormalValues() {
        listOf("90", "0.85", "1832", "true", "a_b-c:1,2").forEach { assertTrue(it, Commands.isSafeValue(it)) }
    }

    @Test fun blocksGuardianAndForeignKeys() {
        assertFalse(Commands.isAllowedKey("guardian_pause"))
        assertFalse(Commands.isAllowedKey("Boundary.x"))
        assertFalse(Commands.isAllowedKey("../persist.x"))
        assertFalse(Commands.isAllowedKey("a b"))
        assertFalse(Commands.isAllowedKey(""))
        assertTrue(Commands.isAllowedKey("foveation.level"))
        assertThrows(IllegalArgumentException::class.java) { Commands.apply(mapOf("guardian_x" to "1"), emptySet()) }
        assertThrows(IllegalArgumentException::class.java) { Commands.reset(setOf("x;reboot")) }
    }

    @Test fun resetClearsAll() = assertEquals("setprop debug.oculus.a ''; setprop debug.oculus.b ''", Commands.reset(setOf("b", "a")))
}
