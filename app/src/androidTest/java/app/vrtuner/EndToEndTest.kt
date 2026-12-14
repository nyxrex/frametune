package app.vrtuner

import androidx.test.ext.junit.runners.AndroidJUnit4
import app.vrtuner.service.Launcher
import app.vrtuner.service.TunerService
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Really opens Gorilla Tag. Needs the headset on (screen awake). */
@RunWith(AndroidJUnit4::class)
class EndToEndTest {
    private val saved = Dev.snapshot()

    @Before fun setUp() {
        assumeTrue("screen off: put the headset on", Dev.interactive())
        Dev.connect()
        Dev.restore(saved.copy(defaultProfileId = "equilibrado", assignments = saved.assignments + (Dev.GORILLA to "competitivo"),
            options = saved.options.copy(stats = true, autoSaver = false, thermalGuard = false)))
        TunerService.start(Dev.app)
    }

    @After fun tearDown() {
        runBlocking { Dev.shell.run("am force-stop ${Dev.GORILLA}") }
        Dev.restore(saved)
    }

    @Test fun playAppliesGameProfileAndHomeRestoresDefault() {
        val start = System.currentTimeMillis()
        runBlocking { assertTrue(Launcher.play(Dev.app, Dev.GORILLA)) }
        assertTrue("Play applies 120 Hz before launching", Dev.waitFor(3_000) { Dev.prop("refreshRate") == "120" })
        assertTrue("the service detects Gorilla Tag", Dev.waitFor(20_000) { TunerService.status.value.pkg == Dev.GORILLA })
        assertTrue("still 120 inside the game", Dev.prop("refreshRate") == "120" && Dev.prop("foveation.level") == "3")
        runBlocking { Thread.sleep(5_000); Dev.shell.run("am force-stop ${Dev.GORILLA}") }
        assertTrue("al salir vuelve a Equilibrado (90 Hz)", Dev.waitFor(15_000) { Dev.prop("refreshRate") == "90" })
        assertTrue("the session was saved to statistics",
            Dev.waitFor(10_000) { Dev.s.statsDb.since(start).any { it.pkg == Dev.GORILLA && it.profileId == "competitivo" } })
    }

    @Test fun autoSaverOverridesGameProfile() {
        val d = runBlocking { app.vrtuner.service.DeviceSensors(Dev.app, Dev.shell).read(false) }
        assumeTrue("charging: the saver does nothing while charging", !d.charging)
        assumeTrue("needs battery < 95 %", d.batteryPct < 95)
        Dev.restore(Dev.snapshot().let { it.copy(options = it.options.copy(autoSaver = true, saverPct = 95)) })
        assertTrue("below the battery threshold it switches to Saver (72 Hz)", Dev.waitFor(10_000) { Dev.prop("refreshRate") == "72" })
    }
}
