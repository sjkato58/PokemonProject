package com.mtfuji.sakura.feature.home.ui

import com.mtfuji.sakura.core.ui.UiText

sealed interface HomeEvent {
    data class ShowSnackbar(val message: UiText) : HomeEvent
}
