package com.mtfuji.sakura.feature.home.ui

import com.mtfuji.sakura.core.ui.UiText
import com.mtfuji.sakura.feature.home.ui.models.PokemonUi

/**
 * @property error failure of the first page, shown in place of the list.
 * @property hasLoadMoreFailed failure of a later page, shown as a retry row under the list.
 */
data class HomeState(
    val pokemon: List<PokemonUi> = emptyList(),
    val isLoading: Boolean = false,
    val error: UiText? = null,
    val isLoadingMore: Boolean = false,
    val hasLoadMoreFailed: Boolean = false,
)
