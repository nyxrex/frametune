package app.vrtuner.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupTest {
    @Test fun backupRoundTrip() {
        val d = AppData(
            customProfiles = listOf(Profile("mine", "Mine", false, mapOf("refreshRate" to "100"))),
            assignments = mapOf("a" to "competitivo"),
            options = Options(autoSaver = true, saverPct = 15),
        )
        assertEquals(d, Backup.import(Backup.export(d)).getOrThrow())
    }

    @Test fun corruptOrFutureBackupLeavesDataUntouched() {
        assertTrue(Backup.import("{nope").isFailure)
        assertTrue(Backup.import("""{"version":99}""").isFailure)
        assertTrue(Backup.import("").isFailure)
    }

    @Test fun importRejectsUnsafeProfileValues() {
        val bad = """{"version":1,"customProfiles":[{"id":"x","name":"x","builtIn":false,"values":{"refreshRate":"90; reboot"}}]}"""
        assertTrue(Backup.import(bad).isFailure)
    }
}
