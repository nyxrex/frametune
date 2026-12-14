package app.vrtuner

import android.app.Application
import android.os.Build
import app.vrtuner.adb.AdbShell
import app.vrtuner.core.HeadsetModel
import app.vrtuner.core.Tuner
import org.conscrypt.Conscrypt
import java.security.Security

class App : Application() {
    val shell by lazy { AdbShell.get(this) }
    val tuner by lazy { Tuner(shell) }
    val model by lazy { HeadsetModel.fromProduct(Build.PRODUCT) }
    val ui by lazy { app.vrtuner.ui.AppState(this) }

    override fun onCreate() {
        super.onCreate()
        // libadb needs its own Conscrypt for TLS pairing (exportKeyingMaterial).
        Security.insertProviderAt(Conscrypt.newProvider(), 1)
    }
}
