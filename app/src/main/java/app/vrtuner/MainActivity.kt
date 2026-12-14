package app.vrtuner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import app.vrtuner.service.TunerService
import app.vrtuner.ui.AppTheme
import app.vrtuner.ui.MainScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as App
        if (!app.ui.paused.value) TunerService.start(this)
        setContent { AppTheme { MainScreen(app.ui) } }
    }

    override fun onResume() {
        super.onResume()
        (application as App).ui.reloadGames()
    }
}
