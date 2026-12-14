package app.vrtuner

import android.os.PowerManager
import androidx.test.platform.app.InstrumentationRegistry
import app.vrtuner.core.AppData
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

/** Access to the real app inside the headset, plus a copy of the user's data to restore it afterwards. */
object Dev {
    val app: App get() = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as App
    val s get() = app.ui
    val shell get() = app.shell
    const val TEST_KEY = "vrtunerTest"
    const val GORILLA = "com.AnotherAxiom.GorillaTag"

    fun log(m: String) = android.util.Log.i("vrtunerTest", m)
    fun connect() = runBlocking {
        log("connect: inicio")
        Thread {
            Thread.sleep(20_000)
            Thread.getAllStackTraces().forEach { (t, st) ->
                if (st.any { it.className.startsWith("app.vrtuner") || it.className.contains("muntashirakon") })
                    log("HILO ${t.name} ${t.state}\n" + st.take(25).joinToString("\n") { "  at $it" })
            }
        }.apply { isDaemon = true }.start()
        val ok = kotlinx.coroutines.withTimeout(30_000) { shell.reconnect() }
        log("connect: $ok")
        check(ok) { "No ADB connection: do step 1 on the Connection screen" }
    }
    fun prop(key: String): String = runBlocking { shell.run("getprop debug.oculus.$key").getOrThrow().trim() }
    fun interactive() = app.getSystemService(PowerManager::class.java).isInteractive

    fun snapshot(): AppData = runBlocking {
        log("snapshot: inicio"); kotlinx.coroutines.withTimeout(15_000) { s.store.current() }.also { log("snapshot: ok") }
    }
    fun restore(d: AppData) = runBlocking { s.store.update { d } }

    /** Waits until `cond` is true (polls every 250 ms). */
    fun waitFor(timeoutMs: Long = 10_000, cond: suspend () -> Boolean): Boolean = runBlocking {
        withTimeoutOrNull(timeoutMs) { while (!cond()) delay(250); true } ?: false
    }
}
