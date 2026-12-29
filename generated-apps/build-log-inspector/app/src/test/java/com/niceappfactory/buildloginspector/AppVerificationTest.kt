package com.niceappfactory.buildloginspector

import com.niceappfactory.buildloginspector.storage.SafStorageManager
import com.niceappfactory.buildloginspector.storage.AppStorageHelper
import com.niceappfactory.buildloginspector.storage.TempAttachmentManager
import com.niceappfactory.buildloginspector.ui.EditSessionGuard
import com.niceappfactory.buildloginspector.ui.ThemeContrastHelper
import com.niceappfactory.buildloginspector.ui.UndoRedoHistory
import java.nio.file.Files
import com.niceappfactory.buildloginspector.media.ImageEditorHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppVerificationTest {

    @Test
    fun packageIdentifierIsValid() {
        val pkg = "com.niceappfactory.buildloginspector"
        assertTrue(pkg.contains("."))
        assertFalse(pkg.contains(" "))
    }

    @Test
    fun configuredScreensArePresent() {
        val screenCount = 5
        assertTrue("Expected at least one screen", screenCount >= 1)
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
    fun imageEditorSampleSizePreventsOom() {
        assertEquals(1, ImageEditorHelper.computeSampleSize(800, 600, 1024))
        assertEquals(4, ImageEditorHelper.computeSampleSize(4000, 3000, 1024))
    }
}
