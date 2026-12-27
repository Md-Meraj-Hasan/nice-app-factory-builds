package com.nicefactory.mp3editorstudio.media

import android.content.Context
import android.net.Uri
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

data class Mp3FrameHeader(
    val mpegVersion: Int,
    val bitrateKbps: Int,
    val sampleRateHz: Int,
    val frameLengthBytes: Int,
    val durationMs: Double
)

data class TrimResult(
    val framesWritten: Long,
    val bytesWritten: Long,
    val durationMsWritten: Long
)

data class JoinResult(
    val filesMerged: Int,
    val bytesWritten: Long
)

/**
 * Pure-Kotlin streaming MPEG-1/2/2.5 Layer III frame-sync cutter & joiner.
 * Uses bounded 64-128 KB buffers so very large (500 MB+) MP3 files can be trimmed
 * and merged losslessly without loading the whole file into memory.
 */
object Mp3FrameProcessor {

    private const val STREAM_BUFFER_SIZE = 64 * 1024
    private const val FRAME_WINDOW_SIZE = 128 * 1024
    private const val ID3V1_TAG_SIZE = 128

    private val BITRATES_MPEG1_L3 = intArrayOf(
        0, 32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320, 0
    )
    private val BITRATES_MPEG2_L3 = intArrayOf(
        0, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160, 0
    )
    private val SAMPLE_RATES_MPEG1 = intArrayOf(44100, 48000, 32000)
    private val SAMPLE_RATES_MPEG2 = intArrayOf(22050, 24000, 16000)
    private val SAMPLE_RATES_MPEG25 = intArrayOf(11025, 12000, 8000)

    fun decodeSynchsafeInt(b0: Int, b1: Int, b2: Int, b3: Int): Int {
        return ((b0 and 0x7F) shl 21) or
            ((b1 and 0x7F) shl 14) or
            ((b2 and 0x7F) shl 7) or
            (b3 and 0x7F)
    }

    fun isSyncWord(b0: Int, b1: Int): Boolean {
        return (b0 and 0xFF) == 0xFF && (b1 and 0xE0) == 0xE0
    }

    fun parseFrameHeader(b0: Int, b1: Int, b2: Int, b3: Int): Mp3FrameHeader? {
        if (!isSyncWord(b0, b1)) return null
        val versionBits = (b1 ushr 3) and 0x03
        val layerBits = (b1 ushr 1) and 0x03
        if (versionBits == 1 || layerBits != 1) return null // Layer III only

        val bitrateIndex = (b2 ushr 4) and 0x0F
        val sampleRateIndex = (b2 ushr 2) and 0x03
        val padding = (b2 ushr 1) and 0x01
        if (bitrateIndex == 0 || bitrateIndex == 15 || sampleRateIndex == 3) return null

        val isMpeg1 = versionBits == 3
        val bitrateKbps = if (isMpeg1) {
            BITRATES_MPEG1_L3[bitrateIndex]
        } else {
            BITRATES_MPEG2_L3[bitrateIndex]
        }
        val sampleRate = when (versionBits) {
            3 -> SAMPLE_RATES_MPEG1[sampleRateIndex]
            2 -> SAMPLE_RATES_MPEG2[sampleRateIndex]
            else -> SAMPLE_RATES_MPEG25[sampleRateIndex]
        }
        if (bitrateKbps <= 0 || sampleRate <= 0) return null

        val samplesPerFrame = if (isMpeg1) 1152 else 576
        val coefficient = if (isMpeg1) 144 else 72
        val frameLength = ((coefficient * (bitrateKbps * 1000)) / sampleRate) + padding
        if (frameLength < 24 || frameLength > 2880) return null

        val durationMs = (samplesPerFrame.toDouble() * 1000.0) / sampleRate.toDouble()
        val version = when (versionBits) {
            3 -> 1
            2 -> 2
            else -> 25
        }
        // Check unused 4th byte isn't invalid reserved emphasis
        val emphasis = b3 and 0x03
        if (emphasis == 2) return null

        return Mp3FrameHeader(version, bitrateKbps, sampleRate, frameLength, durationMs)
    }

    fun trimMp3Stream(
        input: InputStream,
        output: OutputStream,
        startMs: Long,
        endMs: Long,
        onProgressBytes: (Long) -> Unit = {}
    ): TrimResult {
        val safeStart = startMs.coerceAtLeast(0L)
        val buffer = ByteArray(FRAME_WINDOW_SIZE)
        var bufPos = 0
        var bufLen = 0
        var eof = false
        var bytesScanned = 0L

        fun ensureBytes(needed: Int): Boolean {
            if (bufLen - bufPos >= needed) return true
            if (eof) return false
            val remaining = bufLen - bufPos
            if (bufPos > 0 && remaining > 0) {
                System.arraycopy(buffer, bufPos, buffer, 0, remaining)
            }
            bufPos = 0
            bufLen = remaining
            while (bufLen < needed && bufLen < buffer.size) {
                val read = input.read(buffer, bufLen, buffer.size - bufLen)
                if (read <= 0) {
                    eof = true
                    break
                }
                bufLen += read
                bytesScanned += read
                onProgressBytes(bytesScanned)
            }
            return bufLen >= needed
        }

        fun skipExact(count: Long) {
            var remaining = count
            val inBuf = (bufLen - bufPos).toLong()
            if (remaining <= inBuf) {
                bufPos += remaining.toInt()
                return
            }
            remaining -= inBuf
            bufPos = 0
            bufLen = 0
            val discard = ByteArray(minOf(STREAM_BUFFER_SIZE, 32 * 1024))
            while (remaining > 0L) {
                val toRead = minOf(remaining, discard.size.toLong()).toInt()
                val read = input.read(discard, 0, toRead)
                if (read <= 0) {
                    eof = true
                    break
                }
                remaining -= read
                bytesScanned += read
            }
        }

        // Skip leading ID3v2 tag if present
        if (ensureBytes(10) &&
            buffer[bufPos] == 'I'.code.toByte() &&
            buffer[bufPos + 1] == 'D'.code.toByte() &&
            buffer[bufPos + 2] == '3'.code.toByte()
        ) {
            val flags = buffer[bufPos + 5].toInt() and 0xFF
            val tagSize = decodeSynchsafeInt(
                buffer[bufPos + 6].toInt(),
                buffer[bufPos + 7].toInt(),
                buffer[bufPos + 8].toInt(),
                buffer[bufPos + 9].toInt()
            )
            val footerSize = if ((flags and 0x10) != 0) 10 else 0
            skipExact((10 + tagSize + footerSize).toLong())
        }

        var elapsedMs = 0.0
        var framesWritten = 0L
        var bytesWritten = 0L
        var durationWrittenMs = 0.0
        var framesValidated = 0L

        while (ensureBytes(4)) {
            val header = parseFrameHeader(
                buffer[bufPos].toInt() and 0xFF,
                buffer[bufPos + 1].toInt() and 0xFF,
                buffer[bufPos + 2].toInt() and 0xFF,
                buffer[bufPos + 3].toInt() and 0xFF
            )
            if (header == null) {
                bufPos++
                continue
            }
            if (!ensureBytes(header.frameLengthBytes)) {
                break
            }
            // For the initial sync, confirm the next header also starts with sync word
            if (framesValidated == 0L && ensureBytes(header.frameLengthBytes + 2)) {
                val nextOff = bufPos + header.frameLengthBytes
                if (!isSyncWord(buffer[nextOff].toInt() and 0xFF, buffer[nextOff + 1].toInt() and 0xFF)) {
                    bufPos++
                    continue
                }
            }
            framesValidated++

            val inRange = elapsedMs + header.durationMs > safeStart.toDouble() &&
                (endMs <= 0L || elapsedMs < endMs.toDouble())

            if (inRange) {
                output.write(buffer, bufPos, header.frameLengthBytes)
                framesWritten++
                bytesWritten += header.frameLengthBytes
                durationWrittenMs += header.durationMs
            }

            elapsedMs += header.durationMs
            bufPos += header.frameLengthBytes

            if (endMs > 0L && elapsedMs >= endMs.toDouble()) {
                break
            }
        }
        output.flush()
        return TrimResult(framesWritten, bytesWritten, durationWrittenMs.toLong())
    }

    fun joinMp3Streams(
        sources: List<() -> InputStream?>,
        output: OutputStream,
        onFileProgress: (Int, Int) -> Unit = { _, _ -> }
    ): JoinResult {
        val chunk = ByteArray(STREAM_BUFFER_SIZE)
        var bytesWritten = 0L
        var merged = 0

        sources.forEachIndexed { index, opener ->
            onFileProgress(index + 1, sources.size)
            val stream = opener() ?: return@forEachIndexed
            stream.use { input ->
                // Check and skip ID3v2 header
                val header10 = ByteArray(10)
                var headerRead = 0
                while (headerRead < 10) {
                    val r = input.read(header10, headerRead, 10 - headerRead)
                    if (r <= 0) break
                    headerRead += r
                }

                val tail = ByteArray(ID3V1_TAG_SIZE)
                var tailLen = 0

                fun writeWithTailHoldback(data: ByteArray, length: Int) {
                    if (length <= 0) return
                    val combined = ByteArray(tailLen + length)
                    if (tailLen > 0) System.arraycopy(tail, 0, combined, 0, tailLen)
                    System.arraycopy(data, 0, combined, tailLen, length)
                    val total = combined.size
                    if (total > ID3V1_TAG_SIZE) {
                        val flushCount = total - ID3V1_TAG_SIZE
                        output.write(combined, 0, flushCount)
                        bytesWritten += flushCount
                        System.arraycopy(combined, flushCount, tail, 0, ID3V1_TAG_SIZE)
                        tailLen = ID3V1_TAG_SIZE
                    } else {
                        System.arraycopy(combined, 0, tail, 0, total)
                        tailLen = total
                    }
                }

                if (headerRead == 10 &&
                    header10[0] == 'I'.code.toByte() &&
                    header10[1] == 'D'.code.toByte() &&
                    header10[2] == '3'.code.toByte()
                ) {
                    val flags = header10[5].toInt() and 0xFF
                    val tagSize = decodeSynchsafeInt(
                        header10[6].toInt(),
                        header10[7].toInt(),
                        header10[8].toInt(),
                        header10[9].toInt()
                    )
                    var toSkip = tagSize.toLong() + if ((flags and 0x10) != 0) 10L else 0L
                    while (toSkip > 0L) {
                        val r = input.read(chunk, 0, minOf(toSkip, chunk.size.toLong()).toInt())
                        if (r <= 0) break
                        toSkip -= r
                    }
                } else if (headerRead > 0) {
                    writeWithTailHoldback(header10, headerRead)
                }

                while (true) {
                    val read = input.read(chunk)
                    if (read <= 0) break
                    writeWithTailHoldback(chunk, read)
                }

                // Drop trailing ID3v1 "TAG" (128 bytes) if present
                val hasId3v1 = tailLen == ID3V1_TAG_SIZE &&
                    tail[0] == 'T'.code.toByte() &&
                    tail[1] == 'A'.code.toByte() &&
                    tail[2] == 'G'.code.toByte()
                if (!hasId3v1 && tailLen > 0) {
                    output.write(tail, 0, tailLen)
                    bytesWritten += tailLen
                }
                merged++
            }
        }
        output.flush()
        return JoinResult(merged, bytesWritten)
    }

    fun trimMp3Uri(
        context: Context,
        sourceUri: Uri,
        targetUri: Uri,
        startMs: Long,
        endMs: Long,
        onProgressBytes: (Long) -> Unit = {}
    ): Result<TrimResult> {
        return try {
            val resolver = context.contentResolver
            val input = resolver.openInputStream(sourceUri)
                ?: return Result.failure(IOException("Unable to read source MP3."))
            val output = resolver.openOutputStream(targetUri)
                ?: return Result.failure(IOException("Unable to open output destination."))
            val result = input.use { inp ->
                output.use { out ->
                    trimMp3Stream(inp, out, startMs, endMs, onProgressBytes)
                }
            }
            if (result.framesWritten == 0L) {
                Result.failure(IOException("No valid MP3 frames found in selected range. Check start/end time or verify file is MP3."))
            } else {
                Result.success(result)
            }
        } catch (err: Exception) {
            Result.failure(err)
        }
    }

    fun joinMp3Uris(
        context: Context,
        sourceUris: List<Uri>,
        targetUri: Uri,
        onFileProgress: (Int, Int) -> Unit = { _, _ -> }
    ): Result<JoinResult> {
        return try {
            if (sourceUris.size < 2) {
                return Result.failure(IOException("Select at least 2 MP3 files to join."))
            }
            val resolver = context.contentResolver
            val output = resolver.openOutputStream(targetUri)
                ?: return Result.failure(IOException("Unable to open output destination."))
            val result = output.use { out ->
                joinMp3Streams(
                    sourceUris.map { uri -> { resolver.openInputStream(uri) } },
                    out,
                    onFileProgress
                )
            }
            if (result.bytesWritten == 0L) {
                Result.failure(IOException("Merged output was empty."))
            } else {
                Result.success(result)
            }
        } catch (err: Exception) {
            Result.failure(err)
        }
    }
}
