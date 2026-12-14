package app.vrtuner.ui

import app.vrtuner.core.tr
import app.vrtuner.core.Report
import android.hardware.display.DisplayManager
import android.net.Uri
import android.view.Display
import app.vrtuner.App
import app.vrtuner.core.AppData
import app.vrtuner.core.Commands
import app.vrtuner.core.ExpertKeys
import app.vrtuner.core.Profile
import app.vrtuner.core.SettingCatalog
import app.vrtuner.data.StatsDb
import app.vrtuner.data.Store
import app.vrtuner.service.Game
import app.vrtuner.service.Games
import app.vrtuner.service.Launcher
import app.vrtuner.service.TunerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/** UI state and actions. Lives in App so it survives activity recreation. */
class AppState(private val app: App) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val store = Store.get(app)
    val statsDb = StatsDb(app)

    val data: StateFlow<AppData> = store.data.stateIn(scope, SharingStarted.Eagerly, AppData())
    val connected = app.shell.connected
    val active = app.tuner.active
    val live = TunerService.status
    val games = MutableStateFlow<List<Game>>(emptyList())
    val paused = MutableStateFlow(false)
    val message = MutableStateFlow<String?>(null)
    val model get() = app.model
    val shell get() = app.shell

    val refreshRates: List<Int> = app.model.rates.ifEmpty { null } ?: app.getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY)
        ?.supportedModes?.map { it.refreshRate.roundToInt() }?.distinct()?.sorted()?.takeIf { it.isNotEmpty() }
        ?: listOf(72, 90)
    val catalog = SettingCatalog.forModel(app.model, refreshRates)

    init { reloadGames() }

    fun reloadGames() = scope.launch { games.value = withContext(Dispatchers.IO) { Games.list(app) } }

    fun say(text: String) { message.value = text }

    fun update(f: (AppData) -> AppData) = scope.launch { store.update(f) }

    fun allProfiles(d: AppData = data.value): List<Profile> = d.allProfiles(model)

    fun play(pkg: String) = scope.launch {
        if (!Launcher.play(app, pkg)) say(tr("Couldn't open the game"))
    }

    fun saveProfile(p: Profile) = update { d ->
        val list = d.customProfiles.toMutableList()
        val i = list.indexOfFirst { it.id == p.id }
        if (i >= 0) list[i] = p else list += p
        d.copy(customProfiles = list)
    }

    fun deleteProfile(id: String) = update { d -> d.copy(customProfiles = d.customProfiles.filterNot { it.id == id }) }

    /** Factory reset: pauses the service (otherwise it would reapply) and clears the whole catalog. */
    fun factoryReset() = scope.launch {
        app.stopService(android.content.Intent(app, TunerService::class.java))
        paused.value = true
        app.tuner.resetAll(catalog.map { it.key }.toSet())
        say(if (connected.value) tr("Factory settings restored. FrameTune paused.") else tr("Not connected: couldn't reset"))
    }

    fun resume() { paused.value = false; TunerService.start(app) }

    fun reconnect() = scope.launch {
        say(if (app.shell.reconnect()) tr("Connected") else tr("Couldn't connect. Check Wi-Fi and accept the debugging prompt."))
    }

    fun exportBackup() = scope.launch {
        runCatching { store.exportToDownloads() }
            .onSuccess { say(tr("Backup saved to Downloads")) }
            .onFailure { say(tr("Couldn't save the backup")) }
    }

    fun makeReport() = scope.launch {
        runCatching {
            val d = data.value
            val info = listOf(
                "Version" to app.packageManager.getPackageInfo(app.packageName, 0).versionName.orEmpty(),
                "Headset" to "${app.model.label} (${android.os.Build.PRODUCT})",
                "System" to "Android ${android.os.Build.VERSION.RELEASE} · ${android.os.Build.DISPLAY}",
                "Connected" to connected.value.toString(),
                "Active profile" to active.value.toString(),
                "Default profile" to d.defaultProfileId,
                "Options" to d.options.toString(),
                "Paused" to paused.value.toString(),
            )
            // Only this process's messages: nothing from other apps is read.
            val log = withContext(Dispatchers.IO) {
                Runtime.getRuntime().exec(arrayOf("logcat", "-d", "-t", "300", "--pid", android.os.Process.myPid().toString()))
                    .inputStream.bufferedReader().use { it.readText() }
            }
            store.writeToDownloads("frametune-informe", "txt", "text/plain", Report.build(info, log)).second
        }.onSuccess { name ->
            say(tr("Report saved to Downloads: {0}.", name) + " " + tr("Send it to {0} on Discord.", Report.CONTACT))
        }.onFailure { say(tr("Couldn't create the report")) }
    }

    fun importBackup(uri: Uri) = scope.launch {
        store.importFrom(uri)
            .onSuccess { say(tr("Backup imported")) }
            .onFailure { say(tr("That file isn't a valid backup. Nothing was changed.")) }
    }

    // --- Expert mode ---
    val expertKeys = MutableStateFlow<List<String>?>(null)

    fun loadExpertKeys() = scope.launch {
        if (expertKeys.value != null) return@launch
        app.shell.run(ExpertKeys.SOURCE_CMD)
            .onSuccess { expertKeys.value = ExpertKeys.parse(it) }
            .onFailure { say(tr("Connect first to read the settings")) }
    }

    suspend fun getprop(key: String): String? =
        if (Commands.isAllowedKey(key)) app.shell.run("getprop ${Commands.PREFIX}$key").getOrNull()?.trim() else null

    suspend fun setExpert(key: String, value: String?): Boolean {
        val cmd = runCatching { if (value == null) Commands.reset(setOf(key)) else Commands.apply(mapOf(key to value), emptySet()) }
            .getOrElse { return false }
        return app.shell.run(cmd).isSuccess
    }
}
