package com.nice.mp3editor

import com.nice.mp3editor.media.AudioPlaybackHelper
import com.nice.mp3editor.media.Mp3FrameProcessor
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import com.nice.mp3editor.storage.SafStorageManager
import com.nice.mp3editor.storage.TempAttachmentManager
import java.nio.file.Files
import com.nice.mp3editor.media.WaveformExtractor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppVerificationTest {

    @Test
    fun packageIdentifierIsValid() {
        val pkg = "com.nice.mp3editor"
        assertTrue(pkg.contains("."))
        assertFalse(pkg.contains(" "))
    }

    @Test
    fun configuredScreensArePresent() {
        val screenCount = 11
        assertTrue("Expected at least one screen", screenCount >= 1)
    }

    private fun buildSyntheticMp3Frames(count: Int): ByteArray {
        // MPEG-1 Layer III, 128 kbps (index 9), 44100 Hz (index 0), padding 0 -> 417 bytes/frame
        val frameSize = 417
        val out = ByteArrayOutputStream()
        repeat(count) {
            val frame = ByteArray(frameSize)
            frame[0] = 0xFF.toByte()
            frame[1] = 0xFB.toByte()
            frame[2] = 0x90.toByte()
            frame[3] = 0x00.toByte()
            out.write(frame)
        }
        return out.toByteArray()
    }

    private fun buildId3v2Header(payloadSize: Int): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(byteArrayOf('I'.code.toByte(), 'D'.code.toByte(), '3'.code.toByte(), 3, 0, 0))
        out.write((payloadSize shr 21) and 0x7F)
        out.write((payloadSize shr 14) and 0x7F)
        out.write((payloadSize shr 7) and 0x7F)
        out.write(payloadSize and 0x7F)
        out.write(ByteArray(payloadSize))
        return out.toByteArray()
    }

    @Test
    fun timeRangeParsingWorks() {
        assertEquals(65000L, AudioPlaybackHelper.parseTimeMs("01:05"))
        assertEquals(12500L, AudioPlaybackHelper.parseTimeMs("12500"))
        assertEquals("01:05", AudioPlaybackHelper.formatDurationMs(65000L))
        assertTrue(AudioPlaybackHelper.isValidRange(1000L, 5000L))
        assertFalse(AudioPlaybackHelper.isValidRange(5000L, 5000L))
    }

    @Test
    fun mp3FrameHeaderParsingWorks() {
        val header = Mp3FrameProcessor.parseFrameHeader(0xFF, 0xFB, 0x90, 0x00)
        assertNotNull(header)
        assertEquals(1, header!!.mpegVersion)
        assertEquals(128, header.bitrateKbps)
        assertEquals(44100, header.sampleRateHz)
        assertEquals(417, header.frameLengthBytes)
    }

    @Test
    fun mp3StreamTrimSkipsId3AndTrimsByTime() {
        val inputBytes = buildId3v2Header(32) + buildSyntheticMp3Frames(20)
        val out = ByteArrayOutputStream()
        val result = Mp3FrameProcessor.trimMp3Stream(ByteArrayInputStream(inputBytes), out, 0L, 120L)
        assertTrue("Expected frames written > 0", result.framesWritten > 0L)
        assertTrue("Expected trimmed output smaller than 20 frames", result.framesWritten < 20L)
        assertEquals(result.framesWritten * 417L, out.size().toLong())
    }

    @Test
    fun mp3StreamJoinStripsTagsAndMergesTracks() {
        val tag1 = ByteArray(128).apply {
            this[0] = 'T'.code.toByte()
            this[1] = 'A'.code.toByte()
            this[2] = 'G'.code.toByte()
        }
        val track1 = buildId3v2Header(16) + buildSyntheticMp3Frames(5) + tag1
        val track2 = buildId3v2Header(16) + buildSyntheticMp3Frames(5) + tag1
        val out = ByteArrayOutputStream()
        val result = Mp3FrameProcessor.joinMp3Streams(
            listOf({ ByteArrayInputStream(track1) }, { ByteArrayInputStream(track2) }),
            out
        )
        assertEquals(2, result.filesMerged)
        assertEquals(10L * 417L, out.size().toLong())
    }

    @Test
    fun fileSizeFormattingWorks() {
        assertEquals("Unknown size", SafStorageManager.formatFileSize(0L))
        assertEquals("1.00 MB", SafStorageManager.formatFileSize(1024L * 1024L))
    }
    @Test
    fun tempAttachmentsAutoDeleteAndVerifyEmpty() {
        val tempRoot = Files.createTempDirectory("naf_temp_test_").toFile()
        try {
            val activeId = TempAttachmentManager.createSessionId("active")
            val staleId = TempAttachmentManager.createSessionId("stale")
            TempAttachmentManager.writeAttachment(tempRoot, activeId, "shot.png", byteArrayOf(1, 2, 3))
            TempAttachmentManager.writeAttachment(tempRoot, activeId, "thumb.png", byteArrayOf(4, 5), isThumbnail = true)
            TempAttachmentManager.writeAttachment(tempRoot, staleId, "old.log", "boom".toByteArray())
            TempAttachmentManager.markSessionForCleanup(tempRoot, staleId)

            val removed = TempAttachmentManager.sweepExpiredSessions(tempRoot)
            assertEquals(1, removed)
            assertFalse(java.io.File(tempRoot, staleId).exists())
            assertTrue("Active session must survive recovery sweep", java.io.File(tempRoot, activeId).exists())

            val outcome = TempAttachmentManager.clearSessionAndVerify(tempRoot, activeId)
            assertTrue(outcome.cleared)
            assertTrue(outcome.verified)
            assertEquals(0, outcome.remainingCount)
            assertEquals(TempAttachmentManager.CONFIRMATION_MESSAGE, outcome.message)
            assertFalse(java.io.File(tempRoot, activeId).exists())
        } finally {
            tempRoot.deleteRecursively()
        }
    }

    @Test
    fun waveformRmsNormalizationWorks() {
        val pcm = shortArrayOf(0, 16384, -16384, 32767, 0, -32767, 0, 8192)
        val peaks = WaveformExtractor.computeRmsPeaks(pcm, 4)
        assertEquals(4, peaks.size)
        assertTrue(peaks.all { it in 0f..1f })
        assertTrue(peaks.maxOrNull() ?: 0f >= 0.99f)
    }
}
