package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.model.LineType
import com.example.model.TerminalLine
import com.example.terminal.KaliTerminalEngine
import com.example.ui.components.InteractiveTerminalEmulator
import com.example.util.CryptoUtils
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun readStringFromContext() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Kali Linux Mobile", appName)
  }

  @Test
  fun testCryptoUtilsHashAndBase64() {
    val input = "kali"
    val md5 = CryptoUtils.hash(input, "MD5")
    val sha256 = CryptoUtils.hash(input, "SHA-256")
    assertNotNull(md5)
    assertNotNull(sha256)
    assertEquals(32, md5.length)
    assertEquals(64, sha256.length)

    val b64 = CryptoUtils.toBase64(input)
    val decoded = CryptoUtils.fromBase64(b64)
    assertEquals(input, decoded)

    val rot13 = CryptoUtils.rot13("Hello")
    assertEquals("Uryyb", rot13)
  }

  @Test
  fun testTerminalEngineExecution() = runBlocking {
    val engine = KaliTerminalEngine()
    engine.executeCommand("whoami")
    val lines = engine.lines.value
    assertTrue(lines.isNotEmpty())
    assertTrue(lines.any { it.text.contains("kali") })
  }

  @Test
  fun testInteractiveTerminalEmulatorComponent() {
    val testLines = listOf(
      TerminalLine(id = 1L, type = LineType.BANNER, text = "=== KALI TERMINAL ==="),
      TerminalLine(id = 2L, type = LineType.OUTPUT, text = "Welcome to Kali Linux NetHunter")
    )

    composeTestRule.setContent {
      InteractiveTerminalEmulator(
        lines = testLines,
        onExecuteCommand = {},
        prompt = "kali@mobile:~$ ",
        commandHistory = listOf("whoami", "ifconfig", "nmap 127.0.0.1")
      )
    }

    composeTestRule.onNodeWithTag("interactive_terminal_emulator").assertIsDisplayed()
    composeTestRule.onNodeWithTag("terminal_scrollable_output").assertIsDisplayed()
    composeTestRule.onNodeWithTag("terminal_command_input_field").assertIsDisplayed()
    composeTestRule.onNodeWithTag("copy_to_clipboard_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("terminal_history_up_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("terminal_history_down_button").assertIsDisplayed()

    // Test cycling history up
    composeTestRule.onNodeWithTag("terminal_history_up_button").performClick()
    composeTestRule.onNodeWithTag("terminal_command_input_field").assertTextContains("nmap 127.0.0.1")

    composeTestRule.onNodeWithTag("terminal_history_up_button").performClick()
    composeTestRule.onNodeWithTag("terminal_command_input_field").assertTextContains("ifconfig")

    // Test cycling history down
    composeTestRule.onNodeWithTag("terminal_history_down_button").performClick()
    composeTestRule.onNodeWithTag("terminal_command_input_field").assertTextContains("nmap 127.0.0.1")
  }

  @Test
  fun testLiveNetworkScannerComponent() {
    composeTestRule.setContent {
      com.example.ui.components.LiveNetworkScanner(
        initialSubnet = "192.168.1."
      )
    }

    composeTestRule.onNodeWithTag("live_network_scanner_component").assertIsDisplayed()
    composeTestRule.onNodeWithTag("radar_animation_hud").assertIsDisplayed()
    composeTestRule.onNodeWithTag("network_scan_action_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("subnet_prefix_input").assertIsDisplayed()
  }

  @Test
  fun testNetHunterGuideComponent() {
    composeTestRule.setContent {
      com.example.ui.components.NetHunterGuideComponent(
        isPersianLanguage = false
      )
    }

    composeTestRule.onNodeWithTag("nethunter_guide_component").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nethunter_guide_categories_tabrow").assertIsDisplayed()
    composeTestRule.onNodeWithTag("guide_tab_installation").assertIsDisplayed()
    composeTestRule.onNodeWithTag("guide_tab_configuration").assertIsDisplayed()
    composeTestRule.onNodeWithTag("guide_tab_kernel_management").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nethunter_guide_expandable_list").assertIsDisplayed()
  }

  @Test
  fun testWebSecurityAuditorComponent() {
    composeTestRule.setContent {
      com.example.ui.components.WebSecurityAuditorComponent(
        isPersianLanguage = false,
        initialTarget = "https://kali.org"
      )
    }

    composeTestRule.onNodeWithTag("web_security_auditor_component").assertIsDisplayed()
    composeTestRule.onNodeWithTag("audit_target_input").assertIsDisplayed()
    composeTestRule.onNodeWithTag("run_audit_button").assertIsDisplayed()
  }

  @Test
  fun testToolArsenalGridComponent() {
    composeTestRule.setContent {
      com.example.ui.components.ToolArsenalGridComponent(
        isPersianLanguage = false
      )
    }

    composeTestRule.onNodeWithTag("tool_arsenal_component").assertIsDisplayed()
    composeTestRule.onNodeWithTag("arsenal_search_input").assertIsDisplayed()
    composeTestRule.onNodeWithTag("toggle_grid_list_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("arsenal_categories_row").assertIsDisplayed()
    composeTestRule.onNodeWithTag("tool_arsenal_grid").assertIsDisplayed()
    composeTestRule.onNodeWithTag("run_tool_button_nmap").assertIsDisplayed()
  }

  @Test
  fun testGradleStructureViewerComponent() {
    composeTestRule.setContent {
      com.example.ui.components.GradleStructureViewer(
        isPersianLanguage = true,
        onRunInTerminal = {},
        onCopyPath = {}
      )
    }

    composeTestRule.onNodeWithTag("gradle_structure_viewer").assertIsDisplayed()
    composeTestRule.onNodeWithTag("gradle_search_field").assertIsDisplayed()
    composeTestRule.onNodeWithTag("gradle_items_list").assertIsDisplayed()
    composeTestRule.onNodeWithTag("gradle_item_settings.gradle.kts").assertIsDisplayed()
    composeTestRule.onNodeWithTag("copy_path_settings.gradle.kts").assertIsDisplayed()
    composeTestRule.onNodeWithTag("terminal_explore_settings.gradle.kts").assertIsDisplayed()
  }
}
