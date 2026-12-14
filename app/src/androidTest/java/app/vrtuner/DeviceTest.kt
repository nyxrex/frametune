package app.vrtuner

import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.vrtuner.Dev.TEST_KEY
import app.vrtuner.core.Commands
import app.vrtuner.core.ExpertKeys
import app.vrtuner.core.Profile
import app.vrtuner.core.Tuner
import app.vrtuner.service.DeviceSensors
import app.vrtuner.service.Games
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Tests against the headset's real system (ADB, properties, games, sensors, files). */
@RunWith(AndroidJUnit4::class)
class DeviceTest {
    private val saved = Dev.snapshot()

    @Before fun setUp() = Dev.connect()

    @After fun tearDown() {
        runBlocking { Dev.shell.run(Commands.reset(setOf(TEST_KEY, "${TEST_KEY}B"))) }
        Dev.restore(saved)
    }

    @Test fun shellRunsCommandsWithAndWithoutOutput() = runBlocking {
        assertEquals("hola", Dev.shell.run("echo hola").getOrThrow().trim())
        assertTrue(Dev.shell.run("setprop debug.oculus.$TEST_KEY 1").isSuccess)
        assertTrue("a command with no output must not disconnect", Dev.shell.connected.value)
        assertEquals("1", Dev.prop(TEST_KEY))
    }

    @Test fun manyCommandsInARowStayConnected() = runBlocking {
        repeat(30) { assertTrue(Dev.shell.run("setprop debug.oculus.$TEST_KEY $it").isSuccess) }
        assertEquals("29", Dev.prop(TEST_KEY))
        assertTrue(Dev.shell.connected.value)
    }

    @Test fun reconnectWhenAlreadyConnectedIsCheap() = runBlocking {
        assertTrue(Dev.shell.reconnect()); assertTrue(Dev.shell.reconnect())
        assertEquals("ok", Dev.shell.run("echo ok").getOrThrow().trim())
    }

    @Test fun injectionNeverReachesShell() = runBlocking {
        Dev.shell.run("setprop debug.oculus.$TEST_KEY seguro")
        listOf("1;reboot", "1 && id", "\$(id)", "a'b", "x\ny").forEach { assertFalse(it, Dev.s.setExpert(TEST_KEY, it)) }
        assertEquals("seguro", Dev.prop(TEST_KEY))
    }

    @Test fun guardianKeysBlocked() = runBlocking {
        assertFalse(Dev.s.setExpert("guardian_test", "1"))
        assertEquals("", Dev.prop("guardian_test"))
    }

    @Test fun tunerAppliesSwitchesAndResets() = runBlocking {
        val t = Tuner(Dev.shell)
        t.apply(Profile("a", "A", false, mapOf(TEST_KEY to "7", "${TEST_KEY}B" to "8")))
        assertEquals("7", Dev.prop(TEST_KEY)); assertEquals("8", Dev.prop("${TEST_KEY}B"))
        t.apply(Profile("b", "B", false, mapOf(TEST_KEY to "9")))
        assertEquals("9", Dev.prop(TEST_KEY)); assertEquals("the new profile clears keys it no longer sets", "", Dev.prop("${TEST_KEY}B"))
        t.resetAll()
        assertEquals("", Dev.prop(TEST_KEY))
    }

    @Test fun expertSettingsReadFromHeadset() = runBlocking {
        val keys = ExpertKeys.parse(Dev.shell.run(ExpertKeys.SOURCE_CMD).getOrThrow())
        assertTrue("solo ${keys.size} claves", keys.size >= 900)
        assertTrue(keys.containsAll(listOf("refreshRate", "foveation.level")))
        assertTrue(keys.none { it.contains("guardian", true) || it.contains("boundary", true) })
        assertTrue(Dev.s.setExpert(TEST_KEY, "0.85")); assertEquals("0.85", Dev.s.getprop(TEST_KEY))
        assertTrue(Dev.s.setExpert(TEST_KEY, null)); assertEquals("", Dev.s.getprop(TEST_KEY))
    }

    @Test fun sensorsReadBatteryAndChip() = runBlocking {
        val d = DeviceSensors(Dev.app, Dev.shell).read(withSoc = true)
        assertTrue("battery ${d.batteryPct}", d.batteryPct in 0..100)
        assertTrue("temperatura ${d.socTempC}", d.socTempC in 10f..95f)
    }

    @Test fun gamesListAndLaunchIntents() {
        val games = Games.list(Dev.app).map { it.pkg }
        assertTrue(games.toString(), Dev.GORILLA in games)
        val vail = runCatching { Dev.app.packageManager.getPackageInfo("com.AEXLAB.VAIL", 0) }.isSuccess
        if (vail) assertTrue("VAIL only has Meta's VR category", "com.AEXLAB.VAIL" in games)
        assertTrue(games.none { it == Dev.app.packageName || it.startsWith("com.oculus.") || it.startsWith("com.meta.") })
        games.forEach { assertNotNull("no se puede abrir $it", Games.launchIntent(Dev.app, it)) }
    }

    @Test fun refreshRatesAreTheMeasuredOnesForThisModel() {
        assertTrue(Dev.app.model.label, Dev.app.model.rates.isNotEmpty())
        assertEquals(Dev.app.model.rates, Dev.s.refreshRates)
    }

    @Test fun backupExportThenImportRoundTrip() = runBlocking {
        val uri = Dev.s.store.exportToDownloads()
        try {
            val before = Dev.s.store.current()
            Dev.s.store.update { it.copy(defaultProfileId = "ahorro") }
            assertTrue(Dev.s.store.importFrom(uri).isSuccess)
            assertEquals(before, Dev.s.store.current())
        } finally { Dev.app.contentResolver.delete(uri, null, null) }
    }

    @Test fun corruptBackupLeavesDataUntouched() = runBlocking {
        val before = Dev.s.store.current()
        listOf("{roto", """{"version":99}""", """{"version":1,"customProfiles":[{"id":"x","name":"x","builtIn":false,"values":{"refreshRate":"90; reboot"}}]}""").forEach { text ->
            val f = File(Dev.app.cacheDir, "mala.json").apply { writeText(text) }
            assertTrue(text, Dev.s.store.importFrom(Uri.fromFile(f)).isFailure)
            assertEquals(before, Dev.s.store.current())
        }
    }

    @Test fun statsDbSurvivesBrokenLines() = runBlocking {
        val f = File(Dev.app.filesDir, "sessions.jsonl")
        val old = if (f.exists()) f.readText() else null
        try {
            f.writeText("{broken\n")
            Dev.s.statsDb.add(app.vrtuner.core.Session("p", "ahorro", 1, 2, 90, 89, false))
            assertEquals(1, Dev.s.statsDb.since(0).size)
        } finally { if (old == null) f.delete() else f.writeText(old) }
    }


    @Test fun reportIsSavedToDownloadsWithAppLog() {
        app.vrtuner.core.I18n.lang = "en"
        Dev.s.message.value = null
        Dev.s.makeReport()
        assertTrue(Dev.s.message.value.toString(), Dev.waitFor(10_000) { Dev.s.message.value?.startsWith("Report saved") == true })
        val name = Dev.s.message.value!!.substringAfter("Downloads: ").substringBefore(".txt") + ".txt"
        val r = Dev.app.contentResolver
        val c = r.query(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, arrayOf(android.provider.MediaStore.Downloads._ID),
            "${android.provider.MediaStore.Downloads.DISPLAY_NAME}=?", arrayOf(name), null)!!
        val uri = c.use { assertTrue(name, it.moveToFirst()); android.content.ContentUris.withAppendedId(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, it.getLong(0)) }
        try {
            val text = r.openInputStream(uri)!!.use { it.readBytes().decodeToString() }
            assertTrue(text, text.startsWith("Version: ") && app.vrtuner.core.Report.LOG_HEADER in text)
        } finally { r.delete(uri, null, null) }
    }
}
