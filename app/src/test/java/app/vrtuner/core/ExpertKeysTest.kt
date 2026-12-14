package app.vrtuner.core

import org.junit.Assert.assertEquals
import org.junit.Test

class ExpertKeysTest {
    @Test fun parsesDedupesAndBlocks() = assertEquals(
        listOf("msaaLevel", "refreshRate"),
        ExpertKeys.parse("debug.oculus.refreshRate\ndebug.oculus.msaaLevel\ndebug.oculus.refreshRate\ndebug.oculus.guardian_x\n"),
    )

    @Test fun dropsTrailingDotsAndEmpty() =
        assertEquals(listOf("a.b"), ExpertKeys.parse("debug.oculus.\ndebug.oculus.a.b.\n\n"))
}
