package com.nuvio.app.features.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.platform.Font
import java.awt.FileDialog
import java.awt.Frame
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import kotlin.io.path.createDirectories
import kotlin.io.path.deleteIfExists
import kotlin.io.path.fileSize
import kotlin.io.path.isRegularFile
import kotlin.io.path.readBytes
import kotlin.io.path.writeBytes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal actual object SubtitleFontStorage {
    val directory: Path = Paths.get(
        System.getProperty("user.home"),
        "Library",
        "Application Support",
        "Nuvio",
        "subtitle-fonts",
    )

    actual fun defaultFamily(): FontFamily = FontFamily.SansSerif

    fun file(name: String): Path {
        require(name == "fonts.json" || name.matches(Regex("custom-[a-f0-9-]{36}")))
        return directory.resolve(name)
    }

    actual fun read(name: String): ByteArray? =
        file(name).takeIf { it.isRegularFile() && it.fileSize() <= MaxSubtitleFontBytes }?.readBytes()

    actual fun write(name: String, bytes: ByteArray) {
        val target = file(name)
        directory.createDirectories()
        val temporary = directory.resolve("$name.tmp")
        temporary.writeBytes(bytes)
        Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING)
    }

    actual fun remove(name: String) {
        file(name).deleteIfExists()
    }

    actual fun fontFamily(id: String): FontFamily? =
        file(id).takeIf { it.isRegularFile() }?.let { FontFamily(Font(it.toFile())) }

    actual fun lineHeightEm(id: String): Float? = when (id) {
        "default", "sans", "serif", "mono" -> null
        else -> read(id)?.let(::subtitleFontLineHeightEm)
    }
}

@Composable
internal actual fun rememberSubtitleFontImporter(onResult: (Result<SubtitleFont>) -> Unit): () -> Unit {
    val scope = rememberCoroutineScope()
    val latestResult = rememberUpdatedState(onResult)
    return remember(scope) {
        {
            scope.launch {
                val selected = chooseFontFile() ?: return@launch
                latestResult.value(
                    withContext(Dispatchers.IO) {
                        runCatching {
                            require(selected.fileSize() <= MaxSubtitleFontBytes)
                            SubtitleFonts.import(selected.fileName.toString(), selected.readBytes())
                        }
                    },
                )
            }
        }
    }
}

private fun chooseFontFile(): Path? {
    val dialog = FileDialog(null as Frame?).apply {
        mode = FileDialog.LOAD
        file = "*.ttf;*.otf"
        setFilenameFilter { _, name -> name.endsWith(".ttf", true) || name.endsWith(".otf", true) }
        isVisible = true
    }
    return dialog.files.firstOrNull()?.toPath()
}
