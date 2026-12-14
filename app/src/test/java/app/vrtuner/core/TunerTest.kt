package app.vrtuner.core

import app.vrtuner.adb.Shell
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeShell(connected: Boolean) : Shell {
    private val c = MutableStateFlow(connected)
    override val connected: StateFlow<Boolean> = c
    val commands = mutableListOf<String>()
    fun setConnected(v: Boolean) { c.value = v }
    override suspend fun run(cmd: String): Result<String> =
        if (c.value) Result.success("").also { commands += cmd } else Result.failure(IllegalStateException("desconectado"))
}

class TunerTest {
    @Test fun appliesOnceAndClearsDroppedKeys() = runTest {
        val sh = FakeShell(connected = true); val t = Tuner(sh)
        t.apply(Profile("a", "A", false, mapOf("refreshRate" to "120", "msaaLevel" to "4")))
        t.apply(Profile("a", "A", false, mapOf("refreshRate" to "120", "msaaLevel" to "4")))
        t.apply(Profile("b", "B", false, mapOf("refreshRate" to "90")))
        assertEquals(
            listOf(
                "setprop debug.oculus.refreshRate 120; setprop debug.oculus.msaaLevel 4",
                "setprop debug.oculus.refreshRate 90; setprop debug.oculus.msaaLevel ''",
            ),
            sh.commands,
        )
    }

    @Test fun applyWhileDisconnectedQueuesAndFlushesOnReconnect() = runTest {
        val sh = FakeShell(connected = false); val t = Tuner(sh)
        t.apply(Presets.all(HeadsetModel.QUEST_3S)[1])
        assertTrue(sh.commands.isEmpty())
        sh.setConnected(true); t.onReconnected()
        assertEquals(1, sh.commands.size)
        assertEquals("equilibrado", t.active.value?.id)
    }

    @Test fun resetAllClearsAppliedAndExtraKeys() = runTest {
        val sh = FakeShell(connected = true); val t = Tuner(sh)
        t.apply(Profile("a", "A", false, mapOf("refreshRate" to "120")))
        t.resetAll(setOf("msaaLevel"))
        assertEquals("setprop debug.oculus.msaaLevel ''; setprop debug.oculus.refreshRate ''", sh.commands.last())
        assertNull(t.active.value)
    }
}
