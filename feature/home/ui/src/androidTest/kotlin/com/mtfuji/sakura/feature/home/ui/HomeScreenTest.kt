package com.mtfuji.sakura.feature.home.ui

import androidx.compose.ui.test.junit4.createComposeRule
import com.mtfuji.sakura.core.ui.UiText
import com.mtfuji.sakura.feature.home.ui.models.PokemonUi
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val robot by lazy { HomeRobot(composeTestRule) }

    @Test
    fun given_loading_state_when_content_is_set_then_spinner_is_visible() {
        robot
            .setContent(HomeState(isLoading = true))
            .assertLoadingVisible()
    }

    @Test
    fun given_pokemon_when_content_is_set_then_name_and_number_are_visible() {
        robot
            .setContent(HomeState(pokemon = pokemon(1)))
            .assertTextVisible("Pokemon 1")
            .assertTextVisible("#1")
    }

    @Test
    fun given_error_when_retry_is_clicked_then_retry_action_is_sent() {
        robot
            .setContent(HomeState(error = UiText.DynamicString("No connection")))
            .assertTextVisible("No connection")
            .clickRetry()

        assertEquals(listOf(HomeAction.OnRetryClick), robot.actions)
    }

    @Test
    fun given_long_list_when_scrolled_to_the_end_then_end_reached_action_is_sent_once() {
        robot.setContent(HomeState(pokemon = pokemon(100)))
        assertEquals(emptyList<HomeAction>(), robot.actions)

        robot.scrollToRow(99)

        assertEquals(listOf(HomeAction.OnListEndReached), robot.actions)
    }

    private fun pokemon(count: Int) = (1..count).map { id ->
        PokemonUi(id = id, name = "Pokemon $id", number = "#$id", imageUrl = "")
    }
}
