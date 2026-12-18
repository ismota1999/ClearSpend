package com.example.clearspend

import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Runs against a fresh installation on a dedicated, unlocked test emulator. */
@RunWith(AndroidJUnit4::class)
class PortfolioCaptureTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun waitFor(label: String) {
        ui.waitUntil(15000) { ui.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty() }
        ui.waitForIdle()
    }

    @Test fun walkthrough() {
        waitFor("€60 left")
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        val path = "/sdcard/Movies/ClearSpend-" + System.currentTimeMillis() + ".mp4"
        val pipe = automation.executeShellCommand("screenrecord --bit-rate 6500000 --time-limit 40 $path")
        try {
            Thread.sleep(2400)
            ui.onNodeWithText("＋  Add expense").performClick()
            Thread.sleep(850)
            ui.onNodeWithText("Expense name").performTextInput("Vinyl record")
            Thread.sleep(900)
            ui.onNodeWithText("Amount (€)").performTextInput("35")
            Thread.sleep(900)
            ui.onNodeWithText("Save expense").performClick()
            waitFor("€25 left")
            Thread.sleep(1800)
            ui.onNodeWithText("Music budget").performClick()
            waitFor("Edit monthly limit")
            Thread.sleep(2400)
            ui.onNodeWithText("‹ Back").performClick()
            waitFor("Music budget")
            Thread.sleep(750)
            ui.onNodeWithText("Undo").performClick()
            waitFor("€60 left")
            Thread.sleep(1500)
            ui.onNodeWithContentDescription("Hide balance").performClick()
            ui.onNodeWithContentDescription("Balance hidden").assertExists()
            Thread.sleep(1300)
            ui.onNodeWithContentDescription("Show balance").performClick()
            waitFor("€1,319.70")
            Thread.sleep(900)
            ui.onNodeWithText("See all").performClick()
            waitFor("All transactions")
            Thread.sleep(1600)
            ui.onNodeWithText("‹ Back").performClick()
            waitFor("Music budget")
        } finally {
            ParcelFileDescriptor.AutoCloseInputStream(pipe).bufferedReader().use { it.readText() }
        }
        android.util.Log.i("ClearSpendCapture", "complete $path")
    }
}
