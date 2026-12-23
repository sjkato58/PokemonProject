package com.mtfuji.sakura.feature.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mtfuji.sakura.core.ui.toUiText
import com.mtfuji.sakura.domain.common.onFailure
import com.mtfuji.sakura.domain.common.onSuccess
import com.mtfuji.sakura.domain.pokemon.usecases.GetPokemonPageUseCase
import com.mtfuji.sakura.feature.home.ui.mappers.toPokemonUi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getPokemonPage: GetPokemonPageUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state = _state.asStateFlow()

    private val _events = Channel<HomeEvent>()
    val events = _events.receiveAsFlow()

    /** Offset of the next page to load, or null once the last page has been loaded. */
    private var nextOffset: Int? = 0

    init {
        loadNextPage()
    }

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.OnRetryClick,
            HomeAction.OnListEndReached -> loadNextPage()
        }
    }

    private fun loadNextPage() {
        val offset = nextOffset ?: return
        if (_state.value.isLoading || _state.value.isLoadingMore) return

        val isFirstPage = _state.value.pokemon.isEmpty()
        _state.update {
            it.copy(
                isLoading = isFirstPage,
                isLoadingMore = !isFirstPage,
                error = null,
                hasLoadMoreFailed = false,
            )
        }

        viewModelScope.launch {
            getPokemonPage(offset)
                .onSuccess { page ->
                    nextOffset = page.nextOffset
                    _state.update { state ->
                        state.copy(
                            pokemon = (state.pokemon + page.pokemon.map { it.toPokemonUi() })
                                .distinctBy { it.id },
                            isLoading = false,
                            isLoadingMore = false,
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            error = if (isFirstPage) error.toUiText() else null,
                            hasLoadMoreFailed = !isFirstPage,
                        )
                    }
                    if (!isFirstPage) {
                        _events.send(HomeEvent.ShowSnackbar(error.toUiText()))
                    }
                }
        }
    }
}
