package com.nuvio.app.features.autosync

import java.io.InputStream
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.time.Duration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.future.await
import kotlinx.coroutines.job
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val CONTAINER_INDEX_TIMEOUT_MS = 5_000L
private const val SUBTITLE_TIMEOUT_MS = 60_000L

private val autoSyncHttpClient: HttpClient by lazy {
    HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build()
}

internal actual suspend fun <T> autoSyncHttpGet(
    url: String,
    headers: Map<String, String>,
    kind: AutoSyncHttpClientKind,
    timeoutMs: Long?,
    block: suspend (AutoSyncHttpResponse) -> T,
): T {
    val limitMs = timeoutMs ?: when (kind) {
        AutoSyncHttpClientKind.CONTAINER_INDEX -> CONTAINER_INDEX_TIMEOUT_MS
        AutoSyncHttpClientKind.SUBTITLE -> SUBTITLE_TIMEOUT_MS
    }
    val request = HttpRequest.newBuilder(URI.create(url)).GET().timeout(Duration.ofMillis(limitMs))
    headers.forEach { (name, value) -> runCatching { request.setHeader(name, value) } }
    return withTimeout(limitMs) {
        val response = autoSyncHttpClient
            .sendAsync(request.build(), HttpResponse.BodyHandlers.ofInputStream())
            .await()
        val closeOnCancel = currentCoroutineContext().job.invokeOnCompletion { cause ->
            if (cause != null) runCatching { response.body().close() }
        }
        try {
            response.body().use { stream ->
                withContext(Dispatchers.IO) { block(response.toAutoSyncResponse(stream)) }
            }
        } finally {
            closeOnCancel.dispose()
        }
    }
}

private fun HttpResponse<InputStream>.toAutoSyncResponse(stream: InputStream) = AutoSyncHttpResponse(
    status = statusCode(),
    statusText = "",
    finalUrl = uri().toString(),
    headers = headers().map().entries.associate { (name, values) -> name.lowercase() to values.joinToString(",") },
    body = object : AutoSyncHttpBody {
        override suspend fun read(buffer: ByteArray, offset: Int, length: Int): Int =
            runInterruptible { stream.read(buffer, offset, length) }
    },
)

internal actual fun autoSyncIsCharsetSupported(charsetName: String): Boolean =
    runCatching { Charset.isSupported(charsetName) }.getOrDefault(false)

internal actual fun autoSyncDecodeBytes(
    bytes: ByteArray,
    offset: Int,
    length: Int,
    charsetName: String,
    strict: Boolean,
): String? {
    val charset = runCatching { Charset.forName(charsetName) }.getOrNull() ?: return null
    if (!strict) return String(bytes, offset, length, charset)
    return runCatching {
        charset.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(bytes, offset, length))
            .toString()
    }.getOrNull()
}
