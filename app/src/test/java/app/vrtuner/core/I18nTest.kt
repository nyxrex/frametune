package app.vrtuner.core

import app.vrtuner.ui.Dest
import app.vrtuner.ui.Palettes
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class I18nTest {
    @After fun reset() { I18n.lang = "en" }

    /** Every text that goes through tr(): code literals and names translated when shown. */
    private fun allKeys(): Set<String> {
        val inCode = File("src/main/java").walk().filter { it.extension == "kt" }.flatMap { f ->
            Regex("""\btr\("((?:[^"\\]|\\.)*)"""").findAll(f.readText()).map { it.groupValues[1].replace("\\\"", "\"") }
        }
        val data = Dest.entries.map { it.label } + Section.entries.map { it.label } + Palettes.all.map { it.label } +
            Presets.all(HeadsetModel.QUEST_3S).map { it.name } +
            SettingCatalog.forModel(HeadsetModel.QUEST_3S, listOf(72)).flatMap { listOf(it.label, it.help) }
        return (inCode + data).toSet()
    }

    @Test fun everyTextHasEveryLanguage() {
        val keys = allKeys()
        assertTrue(keys.size > 150)
        val missing = keys - I18n.TABLE.keys
        assertTrue("Untranslated: $missing", missing.isEmpty())
        val holes = Regex("""\{\d}""")
        I18n.TABLE.forEach { (en, t) ->
            assertEquals(en, 4, t.size)
            t.forEach { assertTrue(en, it.isNotBlank()); assertEquals(en, holes.findAll(en).map { m -> m.value }.toSet(), holes.findAll(it).map { m -> m.value }.toSet()) }
        }
    }

    @Test fun englishIsTheDefaultAndTheSource() {
        assertEquals("en", Options().lang)
        I18n.lang = "en"; assertEquals("Play", tr("Play")); assertEquals("Active: Balanced", tr("Active: {0}", tr("Balanced")))
        I18n.lang = "es"; assertEquals("Jugar", tr("Play")); assertEquals("Mi perfil 3", tr("My profile {0}", 3))
        I18n.lang = "de"; assertEquals("Spielen", tr("Play"))
    }

    @Test fun onlyBuiltInProfileNamesAreTranslated() {
        I18n.lang = "es"
        assertEquals("Ahorro", Profile("ahorro", "Saver", true, emptyMap()).shown)
        assertEquals("Saver", Profile("mine-1", "Saver", false, emptyMap()).shown)
    }
}
