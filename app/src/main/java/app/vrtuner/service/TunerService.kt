package app.vrtuner.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.PowerManager
import app.vrtuner.App
import app.vrtuner.core.AutoRules
import app.vrtuner.core.DeviceState
import app.vrtuner.core.Session
import app.vrtuner.data.StatsDb
import app.vrtuner.data.Store
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class LiveStatus(val pkg: String? = null, val device: DeviceState? = null, val reconnecting: Boolean = false)

/** Loop every 2 s while the screen is on: open game → profile → automatic rules → apply. */
class TunerService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var fg: ForegroundApp
    private lateinit var sensors: DeviceSensors
    private lateinit var stats: StatsDb
    private val rules by lazy { AutoRules((application as App).model) }
    private var lastReconnectTry = 0L
    private var open: Session? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        val app = application as App
        fg = ForegroundApp(this, app.shell); sensors = DeviceSensors(this, app.shell); stats = StatsDb(this)
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "FrameTune", NotificationManager.IMPORTANCE_MIN))
        val n = Notification.Builder(this, CHANNEL).setContentTitle("FrameTune")
            .setSmallIcon(android.R.drawable.ic_menu_manage).setOngoing(true).build()
        startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        scope.launch { loop() }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY

    override fun onDestroy() { scope.cancel(); _status.value = LiveStatus(); super.onDestroy() }

    private suspend fun loop() {
        val power = getSystemService(PowerManager::class.java)
        while (scope.isActive) {
            if (power.isInteractive) runCatching { tick() }.onFailure { android.util.Log.w("vrtuner", "tick failed", it) }
            else closeSession(System.currentTimeMillis())
            delay(INTERVAL_MS)
        }
    }

    private suspend fun tick() {
        val app = application as App
        val now = System.currentTimeMillis()
        if (!app.shell.connected.value) {
            if (now - lastReconnectTry < RECONNECT_EVERY_MS) return
            lastReconnectTry = now
            _status.value = _status.value.copy(reconnecting = true)
            val ok = app.shell.reconnect()
            android.util.Log.i("vrtuner", "reconnect: $ok")
            _status.value = _status.value.copy(reconnecting = false)
            if (!ok) return
            fg.grantUsageAccess()
            app.tuner.onReconnected()
        }
        val data = Store.get(this).current()
        val pkg = fg.current()
        val device = sensors.read(withSoc = data.options.thermalGuard)
        val profile = rules.decide(data.profileFor(pkg, app.model), device, data.options)
        app.tuner.apply(profile)
        _status.value = LiveStatus(pkg, device)
        if (data.options.stats) track(pkg, profile.id, device, now) else open = null
    }

    private suspend fun track(pkg: String?, profileId: String, d: DeviceState, now: Long) {
        val cur = open
        if (cur != null && cur.pkg == pkg && cur.profileId == profileId) {
            open = cur.copy(endMs = now, endPct = d.batteryPct, charging = cur.charging || d.charging)
            return
        }
        closeSession(now)
        if (pkg != null && Games.launchIntent(this, pkg) != null && pkg != packageName)
            open = Session(pkg, profileId, now, now, d.batteryPct, d.batteryPct, d.charging)
    }

    private suspend fun closeSession(now: Long) {
        open?.let { stats.add(it.copy(endMs = maxOf(it.endMs, now))) }
        open = null
    }

    companion object {
        private const val CHANNEL = "tuner"
        private const val INTERVAL_MS = 2_000L
        private const val RECONNECT_EVERY_MS = 30_000L
        private val _status = MutableStateFlow(LiveStatus())
        val status: StateFlow<LiveStatus> = _status

        fun start(ctx: Context) = ctx.startForegroundService(Intent(ctx, TunerService::class.java))
    }
}
