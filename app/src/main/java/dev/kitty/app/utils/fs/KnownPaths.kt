package dev.kitty.app.utils.fs

import android.os.Environment
import dev.kitty.app.BuildConfig
import dev.kitty.app.utils.HostInfo
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.div

object KnownPaths {
    /**
     * Directory name used both for the external module root and for the legacy private root.
     *
     * Keep the directory names *below* the root stable: script loaders and extension runtimes use
     * their relative layout as part of their contract.
     */
    private const val DATA_DIR_NAME = "kitty"

    /** Name of the private directory that holds the Room database, kept off external storage. */
    private const val DATABASE_DIR_NAME = "kitty-db"

    /**
     * Module data root, laid out like WcS: `/sdcard/Android/data/<host>/kitty`.
     *
     * External storage is FUSE-backed and only mounted after the user unlocks the device. Writes
     * before that would fail, so the root falls back to the app-private directory whenever the
     * external volume is missing or not writable.
     */
    val moduleRoot: Path by lazy {
        val external =
            Environment.getExternalStorageDirectory().asPath /
                "Android" /
                "data" /
                (runCatching { HostInfo.packageName }.getOrDefault("com.tencent.mm")) /
                DATA_DIR_NAME
        val mounted = Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED
        val root =
            if (mounted && external.createDirsSafe().toFile().canWrite()) {
                migrateLegacyFiles(external)
                external
            } else {
                privateRoot.createDirsSafe()
            }
        root
    }

    /** App-private root; also the legacy location used before data moved to external storage. */
    val privateRoot: Path by lazy {
        (HostInfo.application.filesDir.asPath / DATA_DIR_NAME)
    }

    /**
     * Room database path. SQLite on FUSE-emulated storage corrupts under WAL + multi-process
     * contention, so the database deliberately stays in app-private storage even when [moduleRoot]
     * is external (same split WcS uses for `wcs-agent/weagent.db`).
     */
    val databaseFile: Path by lazy {
        val directory = (HostInfo.application.filesDir.asPath / DATABASE_DIR_NAME).createDirsSafe()
        val target = directory / "kitty.db"
        migrateLegacyDatabase(target)
        target
    }

    /**
     * Root for unpacked runtimes and working directories that have to stay executable. External
     * storage is mounted `noexec`, so anything a shell or interpreter launches from disk belongs
     * here instead of [moduleRoot].
     */
    val runtimeRoot: Path by lazy {
        (HostInfo.application.filesDir.asPath / "kitty-runtime").createDirsSafe()
    }

    val internalStorage: Path by lazy {
        Environment.getExternalStorageDirectory().asPath
    }

    val codeCacheDir: Path by lazy {
        HostInfo.application.codeCacheDir.asPath
    }

    val moduleCache by lazy {
        (moduleRoot / "cache").createDirsSafe()
    }

    val moduleAssets by lazy {
        (moduleRoot / "assets").createDirsSafe()
    }

    val downloads by lazy {
        (Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).toPath() /
                BuildConfig.TAG)
            .createDirsSafe()
    }

    /**
     * Copies the pre-external root into [target] once, so themes, imported assets and scripts
     * survive the move. Nothing is deleted and existing targets win.
     */
    private fun migrateLegacyFiles(target: Path) {
        val legacy = HostInfo.application.filesDir.asPath / DATA_DIR_NAME
        if (legacy == target || !Files.isDirectory(legacy)) return
        runCatching {
            Files.newDirectoryStream(legacy).use { entries ->
                for (entry in entries) {
                    val name = entry.fileName.toString()
                    // The database moves on its own, and the cache is regenerable.
                    if (name == "kitty.db" || name.endsWith(".db-wal") || name.endsWith(".db-shm") ||
                        name == "cache"
                    ) {
                        continue
                    }
                    val destination = target / name
                    if (Files.exists(destination)) continue
                    val walk = Files.walk(entry)
                    try {
                        for (path in walk) {
                            val output = destination.resolve(entry.relativize(path).toString())
                            if (Files.isDirectory(path)) {
                                Files.createDirectories(output)
                            } else {
                                Files.createDirectories(output.parent ?: target)
                                Files.copy(path, output, StandardCopyOption.REPLACE_EXISTING)
                            }
                        }
                    } finally {
                        walk.close()
                    }
                }
            }
        }
    }

    /**
     * Moves the legacy database out of the old private root. The copy is published with an atomic
     * rename and the sidecars follow, so a failure leaves the legacy file untouched and the caller
     * simply starts from a fresh database.
     */
    private fun migrateLegacyDatabase(target: Path) {
        if (Files.exists(target)) return
        val legacy = HostInfo.application.filesDir.asPath / DATA_DIR_NAME / "kitty.db"
        if (!Files.isRegularFile(legacy)) return
        runCatching {
            val staging = target.resolveSibling("${target.fileName}.migrating")
            Files.copy(legacy, staging, StandardCopyOption.REPLACE_EXISTING)
            Files.move(staging, target, StandardCopyOption.ATOMIC_MOVE)
            for (suffix in listOf("-wal", "-shm")) {
                val source = legacy.resolveSibling("${legacy.fileName}$suffix")
                if (!Files.isRegularFile(source)) continue
                Files.copy(
                    source,
                    target.resolveSibling("${target.fileName}$suffix"),
                    StandardCopyOption.REPLACE_EXISTING,
                )
            }
        }
    }
}
