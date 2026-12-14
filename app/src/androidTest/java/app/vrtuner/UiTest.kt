package app.vrtuner

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Walks the real UI the way a user would with a controller. */
@RunWith(AndroidJUnit4::class)
class UiTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()
    private val saved = Dev.snapshot()

    // Tests run in English, the source language.
    @Before fun setUp() {
        Dev.connect(); Dev.restore(saved.copy(options = saved.options.copy(lang = "en")))
        rule.waitUntil(5_000) { app.vrtuner.core.I18n.lang == "en" }
    }
    @After fun tearDown() { Dev.restore(saved); if (Dev.s.paused.value) Dev.s.resume() }

    private fun go(label: String) { rule.onAllNodesWithText(label).onFirst().performClick(); rule.waitForIdle() }
    private fun seen(text: String, ms: Long = 5_000) = rule.waitUntil(ms) { rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty() }
    private fun data() = runBlocking { Dev.s.store.current() }

    @Test fun everyScreenOpens() {
        go("Home"); seen("Default profile"); seen("Your games")
        go("Profiles"); seen("BUILT-IN"); seen("Performance")
        go("Automatic"); seen("Auto saver"); seen("Backup")
        go("Statistics"); seen("Play time")
        go("Expert"); runCatching { rule.onNodeWithText("Got it").performClick() }; seen("hidden settings", 15_000)
        go("Connection"); seen("STEP 1"); seen("Connected")
    }

    // The list only draws what is visible: search first, as a user would.
    @Test fun gamesAppearOnHomeAndSearchFilters() {
        go("Home"); seen("Your games")
        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("gorilla tag")
        seen("Gorilla Tag")
        assertTrue(rule.onAllNodesWithText("Play").fetchSemanticsNodes().size == 1)
    }

    @Test fun chooseDefaultProfile() {
        go("Home"); rule.onAllNodesWithText("Quality").onFirst().performClick()
        rule.waitUntil(5_000) { data().defaultProfileId == "calidad" }
    }

    @Test fun createEditSaveAndDeleteProfile() {
        go("Profiles"); rule.onNodeWithText("+ New profile").performClick()
        rule.onNodeWithText("120 Hz").performClick()
        rule.onNodeWithText("Save").performClick()
        rule.waitUntil(5_000) { data().customProfiles.any { it.values["refreshRate"] == "120" } }
        seen("YOURS")
        rule.onNodeWithText("Delete").performClick()
        rule.onAllNodesWithText("Delete").onLast().performClick()
        rule.waitUntil(5_000) { data().customProfiles.size == saved.customProfiles.size }
    }

    @Test fun builtInProfilesAreReadOnly() {
        go("Profiles"); rule.onNodeWithText("Saver").performClick()
        seen("can't be changed")
        assertTrue(rule.onAllNodesWithText("Save").fetchSemanticsNodes().isEmpty())
    }

    @Test fun duplicateBuiltInThenSave() {
        go("Profiles"); rule.onNodeWithText("Competitive").performClick()
        rule.onNodeWithText("Duplicate").performClick()
        rule.onNodeWithText("Save").performClick()
        rule.waitUntil(5_000) { data().customProfiles.any { it.name == "Competitive (copy)" && it.values == app.vrtuner.core.Presets.all(Dev.app.model).first { p -> p.id == "competitivo" }.values } }
    }

    @Test fun switchLanguage() {
        rule.onNodeWithText("English", substring = true).performClick(); rule.waitForIdle()
        rule.onNodeWithText("Español").performClick()
        rule.waitUntil(5_000) { data().options.lang == "es" }
        seen("Inicio"); seen("Perfil por defecto")
    }

    @Test fun chooseAppStyle() {
        go("Automatic"); rule.onNodeWithText("Black").performClick()
        rule.waitUntil(5_000) { data().options.theme == "oled" }
    }

    @Test fun automaticOptionsToggle() {
        go("Automatic")
        val before = data().options
        rule.onAllNodes(isToggleable()).onFirst().performClick()
        rule.waitUntil(5_000) { data().options.autoSaver != before.autoSaver }
    }

    @Test fun factoryResetCancelThenConfirmThenResume() {
        go("Home"); rule.onNodeWithText("Factory reset").performClick()
        rule.onNodeWithText("Cancel").performClick()
        assertTrue(!Dev.s.paused.value)
        rule.onNodeWithText("Factory reset").performClick()
        rule.onNodeWithText("Reset").performClick()
        rule.waitUntil(10_000) { Dev.s.paused.value }
        assertTrue("factory reset restores the default Hz", Dev.waitFor { Dev.prop("refreshRate") == "" })
        seen("is paused")
        rule.onNodeWithText("Resume").performClick()
        rule.waitUntil(5_000) { !Dev.s.paused.value }
    }

    @Test fun expertSearchSelectAndApply() {
        go("Expert"); runCatching { rule.onNodeWithText("Got it").performClick() }
        seen("hidden settings", 15_000)
        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("foveation.lev")
        rule.onNodeWithText("foveation.level").performClick()
        seen("debug.oculus.foveation.level"); seen("Current value")
    }

    @Test fun importingCorruptFileShowsError() {
        val f = java.io.File(Dev.app.cacheDir, "bad.json").apply { writeText("{broken") }
        val before = data()
        Dev.s.importBackup(android.net.Uri.fromFile(f))
        seen("isn't a valid backup")
        assertEquals(before, data())
    }
}
