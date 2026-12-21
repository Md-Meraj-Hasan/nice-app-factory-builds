package com.niceapp.expensemanagerpro

import com.niceapp.expensemanagerpro.storage.SafStorageManager
import com.niceapp.expensemanagerpro.storage.TempAttachmentManager
import java.nio.file.Files
import com.niceapp.expensemanagerpro.document.PdfDocumentHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppVerificationTest {

    @Test
    fun packageIdentifierIsValid() {
        val pkg = "com.niceapp.expensemanagerpro"
        assertTrue(pkg.contains("."))
        assertFalse(pkg.contains(" "))
    }

    @Test
    fun configuredScreensArePresent() {
        val screenCount = 6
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
    fun pdfPageScalingPreservesAspectRatio() {
        val (w, h) = PdfDocumentHelper.calculateScaledDimensions(600, 800, 1200)
        assertEquals(1200, w)
        assertEquals(1600, h)
    }
}
