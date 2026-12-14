package app.vrtuner.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import app.vrtuner.core.AppData
import app.vrtuner.core.Backup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private object AppDataSerializer : Serializer<AppData> {
    override val defaultValue = AppData()
    override suspend fun readFrom(input: InputStream): AppData =
        Backup.import(input.readBytes().decodeToString()).getOrElse { throw CorruptionException("datos ilegibles", it) }
    override suspend fun writeTo(t: AppData, output: OutputStream) = output.write(Backup.export(t).encodeToByteArray())
}

class Store private constructor(private val ctx: Context) {
    private val ds: DataStore<AppData> = DataStoreFactory.create(AppDataSerializer) { File(ctx.filesDir, "datastore/appdata.json") }

    val data: Flow<AppData> = ds.data
    suspend fun current(): AppData = ds.data.first()
    suspend fun update(f: (AppData) -> AppData) { ds.updateData(f) }

    suspend fun exportToDownloads(): Uri = writeToDownloads("frametune-backup", "json", "application/json", Backup.export(current())).first

    /** Returns the created file and its name. */
    suspend fun writeToDownloads(prefix: String, ext: String, mime: String, text: String): Pair<Uri, String> = withContext(Dispatchers.IO) {
        val name = "$prefix-" + SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date()) + ".$ext"
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, name)
            put(MediaStore.Downloads.MIME_TYPE, mime)
        }
        val uri = requireNotNull(ctx.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)) { "Could not create the file" }
        ctx.contentResolver.openOutputStream(uri).use { requireNotNull(it).write(text.encodeToByteArray()) }
        uri to name
    }

    /** If the file is invalid nothing is changed. */
    suspend fun importFrom(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching { ctx.contentResolver.openInputStream(uri).use { requireNotNull(it).readBytes().decodeToString() } }
            .mapCatching { Backup.import(it).getOrThrow() }
            .mapCatching { imported -> ds.updateData { imported } }
            .map { }
    }

    companion object {
        @Volatile private var instance: Store? = null
        fun get(ctx: Context): Store = instance ?: synchronized(this) { instance ?: Store(ctx.applicationContext).also { instance = it } }
    }
}
