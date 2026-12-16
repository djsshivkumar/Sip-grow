package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.export.ReportExporter
import com.example.ui.CalculatorScreen
import com.example.ui.CalculatorViewModel
import com.example.ui.theme.RupeeGrowTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `calculator tabs step up toggle and share export work end to end`() {
    val viewModel = CalculatorViewModel()
    var darkMode = false

    composeTestRule.setContent {
      RupeeGrowTheme(darkTheme = darkMode) {
        CalculatorScreen(
          viewModel = viewModel,
          isDarkMode = darkMode,
          onToggleDarkMode = { darkMode = !darkMode },
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("tab_sip").assertIsDisplayed()
    composeTestRule.onNodeWithTag("tab_lumpsum").assertIsDisplayed()
    composeTestRule.onNodeWithTag("total_maturity_value_text").assertIsDisplayed()
    composeTestRule.onNodeWithTag("export_pdf_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("share_whatsapp_button").assertIsDisplayed()

    // Toggle Yearly Step-Up SIP on
    composeTestRule.onNodeWithTag("step_up_switch").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("step_up_input").assertIsDisplayed()

    // Switch to Lump Sum tab
    composeTestRule.onNodeWithTag("tab_lumpsum").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Lump Sum Investment").assertIsDisplayed()

    // Toggle Dark Mode
    composeTestRule.onNodeWithTag("dark_mode_toggle").performClick()
    composeTestRule.waitForIdle()
    assertTrue(darkMode)

    // Verify WhatsApp text & PDF generation
    val context = ApplicationProvider.getApplicationContext<Context>()
    val result = viewModel.uiState.value.result
    val shareText = ReportExporter.buildWhatsAppShareText(result)
    assertTrue(shareText.contains("Lump Sum Calculator"))
    assertTrue(shareText.contains("Total Maturity Value"))

    val pdfFile = ReportExporter.generatePdfReport(context, result)
    assertTrue(pdfFile.exists() && pdfFile.length() > 0)
  }
}
