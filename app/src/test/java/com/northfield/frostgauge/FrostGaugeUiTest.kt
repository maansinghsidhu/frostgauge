package com.northfield.frostgauge

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FrostGaugeUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldLaunchShowsDualManifoldDeckAndUpdatesPressure() {
        composeRule.onNodeWithTag("btn_select_refrigerant").assertIsDisplayed()
        composeRule.onNodeWithTag("dial_suction").assertIsDisplayed()
        composeRule.onNodeWithTag("dial_liquid").assertIsDisplayed()
        composeRule.onNodeWithTag("txt_charge_verdict").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("btn_suction_plus").performScrollTo().performClick()
        composeRule.onNodeWithTag("txt_superheat_value").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun ptChartSearchAndFilterWork() {
        composeRule.onNodeWithTag("tab_pt_chart").performClick()
        composeRule.onNodeWithTag("input_pt_search").assertIsDisplayed()
        composeRule.onNodeWithTag("chip_filter_a2l").performClick()
        composeRule.onNodeWithTag("pt_card_r454b").assertIsDisplayed()
        composeRule.onNodeWithTag("input_pt_search").performTextInput("R-32")
        composeRule.onNodeWithTag("pt_card_r32").assertIsDisplayed()
    }

    @Test
    fun loggingReadingPersistsInTicketsTab() {
        composeRule.onNodeWithTag("btn_log_reading").performScrollTo().performClick()
        composeRule.onNodeWithTag("input_customer_name").performTextInput("Apex Cold Storage")
        composeRule.onNodeWithTag("input_unit_tag").performTextInput("Rack-A")
        composeRule.onNodeWithTag("btn_confirm_save_ticket").performClick()

        composeRule.onNodeWithTag("tab_tickets").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("btn_export_csv").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Apex Cold Storage · Rack-A").assertIsDisplayed()
    }

    @Test
    fun testProPreviewToggleUnlocksProTier() {
        composeRule.onNodeWithTag("tab_settings").performClick()
        composeRule.onNodeWithTag("txt_tier_status").assertIsDisplayed()
        composeRule.onNodeWithTag("switch_test_pro_preview").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Pro Active").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Pro Active").performScrollTo().assertIsDisplayed()
    }
}
