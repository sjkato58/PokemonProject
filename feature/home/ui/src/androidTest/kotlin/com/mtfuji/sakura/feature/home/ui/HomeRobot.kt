package com.mtfuji.sakura.feature.home.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex

class HomeRobot(private val composeTestRule: ComposeContentTestRule) {
    val actions = mutableListOf<HomeAction>()

    fun setContent(state: HomeState) = apply {
        composeTestRule.setContent {
            HomeScreen(state = state, onAction = { actions += it })
        }
    }

    fun assertLoadingVisible() = apply {
        composeTestRule.onNodeWithTag(HOME_LOADING_TAG).assertIsDisplayed()
    }

    fun assertTextVisible(text: String) = apply {
        composeTestRule.onNodeWithText(text).assertIsDisplayed()
    }

    fun clickRetry() = apply {
        composeTestRule.onNodeWithText("Retry").performClick()
    }

    fun scrollToRow(index: Int) = apply {
        composeTestRule.onNodeWithTag(HOME_LIST_TAG).performScrollToIndex(index)
        composeTestRule.waitForIdle()
    }
}
