package app.vrtuner.core

import kotlinx.serialization.json.Json

object Backup {
    const val VERSION = 1
    val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; prettyPrint = true }

    fun export(d: AppData): String = json.encodeToString(AppData.serializer(), d)

    /** The file comes from outside: validate everything before accepting it. */
    fun import(text: String): Result<AppData> = runCatching {
        val d = json.decodeFromString(AppData.serializer(), text)
        require(d.version in 1..VERSION) { "Unsupported backup version: ${d.version}" }
        d.customProfiles.forEach { p ->
            p.values.forEach { (k, v) -> require(Commands.isAllowedKey(k) && Commands.isSafeValue(v)) { "Invalid value in ${p.name}" } }
        }
        d
    }
}
