package app.vrtuner.adb

import android.content.Context
import android.os.Build
import io.github.muntashirakon.adb.AbsAdbConnectionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import java.io.File
import java.math.BigInteger
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.cert.Certificate
import java.security.cert.CertificateFactory
import java.security.spec.PKCS8EncodedKeySpec
import java.util.Date
import kotlin.random.Random

/** The app's ADB connection to the headset's own adbd (always 127.0.0.1). */
class AdbManager private constructor(private val ctx: Context) : AbsAdbConnectionManager() {
    private val key: PrivateKey
    private val cert: Certificate

    init {
        setApi(Build.VERSION.SDK_INT)
        val keyFile = File(ctx.filesDir, "adb.key")
        val certFile = File(ctx.filesDir, "adb.crt")
        if (keyFile.exists() && certFile.exists()) {
            key = KeyFactory.getInstance("RSA").generatePrivate(PKCS8EncodedKeySpec(keyFile.readBytes()))
            cert = certFile.inputStream().use { CertificateFactory.getInstance("X.509").generateCertificate(it) }
        } else {
            val pair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048, SecureRandom()) }.generateKeyPair()
            key = pair.private
            cert = selfSigned(pair.public, pair.private)
            keyFile.writeBytes(key.encoded)
            certFile.writeBytes(cert.encoded)
        }
    }

    override fun getPrivateKey(): PrivateKey = key
    override fun getCertificate(): Certificate = cert
    override fun getDeviceName(): String = "FrameTune"

    suspend fun pairLocal(port: Int, code: String): Boolean = withContext(Dispatchers.IO) { pair(HOST, port, code) }
    suspend fun connectLocal(port: Int): Boolean = withContext(Dispatchers.IO) { connect(HOST, port) }
    suspend fun connectTlsAuto(timeoutMs: Long = 8000): Boolean = withContext(Dispatchers.IO) { connectTls(ctx, timeoutMs) }
    suspend fun connectAuto(timeoutMs: Long = 5000): Boolean = withContext(Dispatchers.IO) { autoConnect(ctx, timeoutMs) }

    /**
     * Runs a shell command and returns its full output.
     * With Horizon's adbd, libadb sometimes loses the end of the output or never reports the close, so every command
     * ends with a marker and is read until the marker shows up. No marker (cut off, or no reply within `timeoutMs`) →
     * IOException, and AdbShell reconnects and retries.
     */
    suspend fun run(cmd: String, timeoutMs: Long = 8_000): String = withContext(Dispatchers.IO) {
        val stream = java.util.concurrent.atomic.AtomicReference<io.github.muntashirakon.adb.AdbStream?>(null)
        val done = java.util.concurrent.atomic.AtomicBoolean(false)
        val watchdog = Thread {
            try { Thread.sleep(timeoutMs) } catch (_: InterruptedException) { return@Thread }
            // Closing the stream wakes up the blocked read.
            if (!done.get()) runCatching { stream.get()?.close() }
        }.apply { isDaemon = true; start() }
        try {
            openStream("shell:$cmd; echo $END_MARK").also(stream::set).use { s ->
                val out = java.io.ByteArrayOutputStream()
                val buf = ByteArray(8192)
                val input = s.openInputStream()
                runCatching {
                    while (true) {
                        val n = input.read(buf); if (n < 0) break
                        out.write(buf, 0, n)
                        if (out.toString(Charsets.UTF_8.name()).endsWith("$END_MARK\n")) break
                    }
                }
                val text = out.toString(Charsets.UTF_8.name())
                if (!text.endsWith("$END_MARK\n")) throw java.io.IOException("incomplete output from: $cmd")
                text.removeSuffix("$END_MARK\n")
            }
        } finally { done.set(true); watchdog.interrupt() }
    }

    private fun selfSigned(pub: java.security.PublicKey, priv: PrivateKey): Certificate {
        val name = X500Name("CN=FrameTune")
        val from = Date()
        val to = Date(from.time + 10L * 365 * 24 * 3600 * 1000)
        val holder = JcaX509v3CertificateBuilder(name, BigInteger.valueOf(Random.nextLong(1, Long.MAX_VALUE)), from, to, name, pub)
            .build(JcaContentSignerBuilder("SHA256withRSA").build(priv))
        return JcaX509CertificateConverter().getCertificate(holder)
    }

    companion object {
        const val HOST = "127.0.0.1"
        private const val END_MARK = "__VRTUNER_FIN__"
        @Volatile private var instance: AdbManager? = null
        fun get(ctx: Context): AdbManager =
            instance ?: synchronized(this) { instance ?: AdbManager(ctx.applicationContext).also { instance = it } }
    }
}
