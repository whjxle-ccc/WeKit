package dev.kitty.app.activity.settings

import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import dev.kitty.app.R
import dev.kitty.app.activity.TransparentActivity
import dev.kitty.app.i18n.localizedString
import dev.kitty.app.utils.HostInfo
import dev.kitty.app.utils.WeLogger
import dev.kitty.app.utils.android.showToast
import dev.kitty.app.utils.android.showToastSuspend
import dev.kitty.app.utils.restartHost
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Shared configuration I/O used by both settings engines. */
object SettingsConfigActions {
    /** A backup is already running; further taps must not start a second one and fight its lock. */
    private val exporting = AtomicBoolean(false)

    fun export(platformContext: Context) {
        val started = exporting.compareAndSet(false, true)
        // Packaging a few hundred megabytes takes long enough that a silent start reads as a
        // dropped tap, so acknowledge every tap; only the first one actually starts a backup.
        showToast(localizedString(R.string.config_export_running))
        if (!started) return
        // Writing straight into the system Download collection avoids the document picker and the
        // transparent host entirely: on some ROMs that chain never returns, leaving an invisible
        // window over WeChat and a zero-byte file behind.
        CoroutineScope(Dispatchers.IO).launch {
            val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
            val name = "kitty-backup-$stamp.kittybackup"
            val temporary = File(platformContext.cacheDir, ".kitty-export-$stamp")
            try {
                val result =
                    runCatching {
                        BackupCoordinator.create(platformContext, temporary)
                        WeLogger.d(
                            "BackupCoordinator",
                            "export package ready: ${temporary.length()} bytes",
                        )
                        val values =
                            ContentValues().apply {
                                put(MediaStore.Downloads.DISPLAY_NAME, name)
                                put(MediaStore.Downloads.MIME_TYPE, "application/octet-stream")
                                put(
                                    MediaStore.Downloads.RELATIVE_PATH,
                                    Environment.DIRECTORY_DOWNLOADS,
                                )
                            }
                        val uri =
                            platformContext.contentResolver.insert(
                                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                                values,
                            ) ?: error("无法在 Download 目录创建文件")
                        platformContext.contentResolver.openOutputStream(uri)!!.use { output ->
                            temporary.inputStream().use { it.copyTo(output) }
                            output.flush()
                        }
                        WeLogger.d("BackupCoordinator", "export written: $name")
                        name
                    }
                result
                    .onFailure {
                        WeLogger.e("BackupCoordinator", "failed to export backup", it)
                        showToast(localizedString(R.string.config_export_failed))
                    }
                    .onSuccess { written ->
                        showToast(
                            localizedString(R.string.config_export_success) +
                                " · Download/" +
                                written,
                        )
                    }
            } finally {
                temporary.delete()
                exporting.set(false)
            }
        }
    }

    fun importFromDocument(platformContext: Context) {
        TransparentActivity.launch(platformContext) {
            val importLauncher =
                registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                    if (uri == null) {
                        finish()
                        return@registerForActivityResult
                    }
                    lifecycleScope.launch(Dispatchers.IO) {
                        val temporary =
                            File(
                                platformContext.cacheDir,
                                ".kitty-import-${UUID.randomUUID()}.kittybackup",
                            )
                        val result = runCatching {
                            platformContext.contentResolver.openInputStream(uri)!!.use { input ->
                                temporary.outputStream().use { output -> input.copyTo(output) }
                            }
                            // Preserve a complete rollback point before replacing any live file.
                            BackupCoordinator.createPreImportBackup(platformContext)
                            BackupCoordinator.import(platformContext, temporary)
                        }
                        result.exceptionOrNull()?.let {
                            showToastSuspend(localizedString(R.string.config_import_failed))
                            WeLogger.e("BackupCoordinator", "failed to import backup", it)
                        }
                        if (result.isSuccess) {
                            showToastSuspend(localizedString(R.string.config_import_success))
                        }
                        temporary.delete()
                        withContext(Dispatchers.Main) {
                            finish()
                            if (result.isSuccess) BackupCoordinator.restartAfterImport()
                        }
                    }
                }
            importLauncher.launch(
                arrayOf("application/zip", "application/octet-stream", "application/x-kittybackup"),
            )
        }
    }

    fun clear() {
        BackupCoordinator.clearAll(HostInfo.application)
    }

    fun clearAndRestart() {
        clear()
        restartHost()
    }
}
