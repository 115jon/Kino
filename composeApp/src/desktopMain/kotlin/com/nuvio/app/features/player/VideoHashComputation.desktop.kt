package com.nuvio.app.features.player

import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val HASH_CHUNK_BYTES = 65_536
private const val HASH_TIMEOUT_MS = 5_000

internal actual suspend fun computeVideoHash(
    url: String,
    headers: Map<String, String>,
): Pair<String, Long>? = withContext(Dispatchers.IO) {
    try {
        val size = videoContentLength(url, headers) ?: return@withContext null
        if (size < HASH_CHUNK_BYTES * 2L) return@withContext null
        val head = videoChunk(url, headers, 0L) ?: return@withContext null
        val tail = videoChunk(url, headers, size - HASH_CHUNK_BYTES) ?: return@withContext null
        openSubtitlesHash(size, head, tail) to size
    } catch (error: CancellationException) {
        throw error
    } catch (_: Exception) {
        null
    }
}

internal fun openSubtitlesHash(size: Long, head: ByteArray, tail: ByteArray): String =
    "%016x".format(size + littleEndianSum(head) + littleEndianSum(tail))

private fun littleEndianSum(bytes: ByteArray): Long {
    val values = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asLongBuffer()
    var sum = 0L
    while (values.hasRemaining()) sum += values.get()
    return sum
}

private fun videoContentLength(url: String, headers: Map<String, String>): Long? =
    withVideoConnection(url, headers, "HEAD") { connection ->
        connection.contentLengthLong.takeIf {
            connection.responseCode in 200..299 &&
                !connection.getHeaderField("Accept-Ranges").equals("none", ignoreCase = true) &&
                it > 0L
        }
    }

private fun videoChunk(url: String, headers: Map<String, String>, offset: Long): ByteArray? =
    withVideoConnection(url, headers + ("Range" to "bytes=$offset-${offset + HASH_CHUNK_BYTES - 1}"), "GET") { connection ->
        if (connection.responseCode != HttpURLConnection.HTTP_PARTIAL) return@withVideoConnection null
        connection.inputStream.use { stream: InputStream -> stream.readNBytes(HASH_CHUNK_BYTES) }
            .takeIf { it.size == HASH_CHUNK_BYTES }
    }

private fun <T> withVideoConnection(
    url: String,
    headers: Map<String, String>,
    method: String,
    block: (HttpURLConnection) -> T,
): T {
    val connection = URI.create(url).toURL().openConnection() as HttpURLConnection
    return try {
        connection.requestMethod = method
        connection.connectTimeout = HASH_TIMEOUT_MS
        connection.readTimeout = HASH_TIMEOUT_MS
        headers.forEach(connection::setRequestProperty)
        block(connection)
    } finally {
        connection.disconnect()
    }
}
