package com.nicefactory.mp3editorstudio

import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nicefactory.mp3editorstudio.storage.TempAttachmentManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Generated Android Instrumentation / UI smoke test.
 * Run on an attached Android device or emulator with:
 *   ./gradlew connectedDebugAndroidTest
 */
@RunWith(AndroidJUnit4::class)
class AppInstrumentationTest {

    @Test
    fun appContextPackageMatches() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        assertTrue(ctx.packageName.startsWith("com.nicefactory.mp3editorstudio"))
    }

    @Test
    fun mainActivityLaunchesWithoutCrash() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertNotNull(activity)
            }
        }
    }

    @Test
    fun tempSessionAutoDeleteVerifiesEmptyDirectory() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val sessionId = TempAttachmentManager.createSessionId("inst")
        val cleared = TempAttachmentManager.clearSessionAndVerify(ctx, sessionId)
        assertEquals(true, cleared.verified)
        assertEquals(0, cleared.remainingCount)
    }

    @Test
    fun safPickerIntentResolvesOnDevice() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val openIntent = android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(android.content.Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        assertNotNull(openIntent.resolveActivity(ctx.packageManager))
    }

    @Test
    fun safCreateDocumentIntentResolvesOnDevice() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val createIntent = android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(android.content.Intent.CATEGORY_OPENABLE)
            type = "audio/mpeg"
        }
        assertNotNull(createIntent.resolveActivity(ctx.packageManager))
    }

    @Test
    fun audioRangeValidationWorksOnRuntime() {
        assertTrue(com.nicefactory.mp3editorstudio.media.AudioPlaybackHelper.isValidRange(1000L, 5000L))
        assertEquals(false, com.nicefactory.mp3editorstudio.media.AudioPlaybackHelper.isValidRange(5000L, 1000L))
    }
}
