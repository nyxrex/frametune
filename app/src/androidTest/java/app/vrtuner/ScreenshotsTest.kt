package app.vrtuner

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Store screenshots: every screen to `Android/data/app.frametune/files/screenshots`. Not a behavior test. */
@RunWith(AndroidJUnit4::class)
class ScreenshotsTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private val saved = Dev.snapshot()

    // Store screenshots: in English, with the FrameTune style.
    @Before fun setUp() {
        Dev.connect(); Dev.restore(saved.copy(options = saved.options.copy(lang = "en", theme = "frametune")))
        rule.waitUntil(5_000) { app.vrtuner.core.I18n.lang == "en" }
    }
    @org.junit.After fun tearDown() = Dev.restore(saved)

    @Test fun screenshots() {
        val dir = File(Dev.app.getExternalFilesDir(null), "screenshots").apply { mkdirs() }
        listOf("Home" to "1-inicio", "Profiles" to "2-perfiles", "Automatic" to "3-automatico", "Statistics" to "4-estadisticas", "Connection" to "5-conexion")
            .forEach { (dest, name) ->
                rule.onAllNodesWithText(dest).onFirst().performClick(); rule.waitForIdle(); Thread.sleep(800); rule.waitForIdle()
                File(dir, "$name.png").outputStream().use { rule.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
    }
}
