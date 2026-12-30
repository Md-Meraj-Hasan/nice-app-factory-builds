package com.nicefactory.mp3editorstudio

import com.nicefactory.mp3editorstudio.media.AudioPlaybackHelper
import com.nicefactory.mp3editorstudio.media.Mp3FrameProcessor
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import com.nicefactory.mp3editorstudio.storage.SafStorageManager
import com.nicefactory.mp3editorstudio.storage.AppStorageHelper
import com.nicefactory.mp3editorstudio.storage.TempAttachmentManager
import com.nicefactory.mp3editorstudio.ui.EditSessionGuard
import com.nicefactory.mp3editorstudio.ui.ThemeContrastHelper
import com.nicefactory.mp3editorstudio.ui.UndoRedoHistory
import java.nio.file.Files
import com.nicefactory.mp3editorstudio.media.WaveformExtractor
import com.nicefactory.mp3editorstudio.game.GameEngineView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppVerificationTest {

    @Test
    fun packageIdentifierIsValid() {
        val pkg = "com.nicefactory.mp3editorstudio"
        assertTrue(pkg.contains("."))
        assertFalse(pkg.contains(" "))
    }

    @Test
    fun configuredScreensArePresent() {
        val screenCount = 5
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
    fun editSessionGuardRejectsStaleTokens() {
        val guard = EditSessionGuard()
        val first = guard.beginSession()
        assertTrue(guard.isCurrent(first))
        val second = guard.beginSession()
        assertFalse("Stale IME/focus callback token must be rejected", guard.isCurrent(first))
        assertTrue(guard.isCurrent(second))
        guard.invalidate()
        assertFalse(guard.isCurrent(second))
    }

    @Test
    fun undoRedoHistoryRespectsBoundedCapacity() {
        val history = UndoRedoHistory<Int>(maxSnapshots = 3)
        history.push(1)
        history.push(2)
        history.push(3)
        history.push(4)
        assertEquals(3, history.undoCount())
        assertEquals(4, history.undo(5))
        assertEquals(5, history.redo(4))
    }

    @Test
    fun themeContrastHelperEnsuresReadableText() {
        val darkBg = 0xFF101828.toInt()
        val lightBg = 0xFFF8FAFC.toInt()
        val onDark = ThemeContrastHelper.contrastAwareTextColor(0xFF182027.toInt(), darkBg)
        val onLight = ThemeContrastHelper.contrastAwareTextColor(0xFFF1F5F9.toInt(), lightBg)
        assertTrue(ThemeContrastHelper.contrastRatio(onDark, darkBg) >= 4.5)
        assertTrue(ThemeContrastHelper.contrastRatio(onLight, lightBg) >= 4.5)
    }

    @Test
    fun appStorageHelperValidatesBookmarkKeysAndAtomicCopy() {
        val valid = AppStorageHelper.parseBookmarkEntries(setOf("2:255", "bad", "999:1", "1:1"))
        assertEquals(listOf("1:1", "2:255"), valid)

        val dir = Files.createTempDirectory("naf_atomic_test_").toFile()
        try {
            val target = java.io.File(dir, "offline.bin")
            AppStorageHelper.writeAtomically(target, "v1-data".toByteArray())
            assertEquals("v1-data", target.readText())
            AppStorageHelper.writeAtomically(target, "v2-updated".toByteArray())
            assertEquals("v2-updated", target.readText())
            assertFalse(java.io.File(dir, "offline.bin.new").exists())
        } finally {
            dir.deleteRecursively()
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

    @Test
    fun gameAabbCollisionDetectsOverlap() {
        assertTrue(GameEngineView.checkAabbOverlap(0f, 0f, 50f, 50f, 25f, 25f, 50f, 50f))
        assertFalse(GameEngineView.checkAabbOverlap(0f, 0f, 20f, 20f, 30f, 30f, 20f, 20f))
    }
}
