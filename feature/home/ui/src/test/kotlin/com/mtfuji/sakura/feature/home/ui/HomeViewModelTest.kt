package com.mtfuji.sakura.feature.home.ui

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.mtfuji.sakura.core.ui.toUiText
import com.mtfuji.sakura.domain.common.DataError
import com.mtfuji.sakura.domain.pokemon.FakeGetPokemonPageUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val getPokemonPage = FakeGetPokemonPageUseCase()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `given first page is pending when view model is created then loading is shown until it arrives`() = runTest {
        getPokemonPage.isPaused = true
        val viewModel = HomeViewModel(getPokemonPage)
        assertThat(viewModel.state.value.isLoading).isTrue()

        getPokemonPage.resume()

        assertThat(viewModel.state.value.isLoading).isFalse()
        assertThat(viewModel.state.value.pokemon.map { it.name }).containsExactly("Bulbasaur")
    }

    @Test
    fun `given first page fails when retry is clicked then error is replaced by pokemon`() = runTest {
        getPokemonPage.error = DataError.Network.NO_INTERNET
        val viewModel = HomeViewModel(getPokemonPage)
        assertThat(viewModel.state.value.error).isEqualTo(DataError.Network.NO_INTERNET.toUiText())
        assertThat(viewModel.state.value.pokemon).isEmpty()

        getPokemonPage.error = null
        viewModel.onAction(HomeAction.OnRetryClick)

        assertThat(viewModel.state.value.error).isNull()
        assertThat(viewModel.state.value.pokemon.map { it.name }).containsExactly("Bulbasaur")
    }

    @Test
    fun `given more pages when list end is reached then next page is appended`() = runTest {
        val viewModel = HomeViewModel(getPokemonPage)

        viewModel.onAction(HomeAction.OnListEndReached)

        assertThat(viewModel.state.value.pokemon.map { it.name }).containsExactly("Bulbasaur", "Ivysaur")
        assertThat(getPokemonPage.requestedOffsets).containsExactly(0, 1)
    }

    @Test
    fun `given a page is loading when list end is reached again then only one request is made`() = runTest {
        val viewModel = HomeViewModel(getPokemonPage)
        getPokemonPage.isPaused = true

        viewModel.onAction(HomeAction.OnListEndReached)
        viewModel.onAction(HomeAction.OnListEndReached)

        assertThat(viewModel.state.value.isLoadingMore).isTrue()
        assertThat(getPokemonPage.requestedOffsets).containsExactly(0, 1)
    }

    @Test
    fun `given last page is loaded when list end is reached then nothing is requested`() = runTest {
        val viewModel = HomeViewModel(getPokemonPage)
        viewModel.onAction(HomeAction.OnListEndReached)

        viewModel.onAction(HomeAction.OnListEndReached)

        assertThat(getPokemonPage.requestedOffsets).containsExactly(0, 1)
    }

    @Test
    fun `given next page fails when list end is reached then list is kept and snackbar is shown`() = runTest {
        val viewModel = HomeViewModel(getPokemonPage)
        getPokemonPage.error = DataError.Network.SERVER_ERROR

        viewModel.onAction(HomeAction.OnListEndReached)

        assertThat(viewModel.events.first())
            .isEqualTo(HomeEvent.ShowSnackbar(DataError.Network.SERVER_ERROR.toUiText()))
        assertThat(viewModel.state.value.hasLoadMoreFailed).isTrue()
        assertThat(viewModel.state.value.error).isNull()
        assertThat(viewModel.state.value.pokemon.map { it.name }).containsExactly("Bulbasaur")
    }
}
