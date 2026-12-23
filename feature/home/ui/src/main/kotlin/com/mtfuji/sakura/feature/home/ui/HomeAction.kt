package com.mtfuji.sakura.feature.home.ui

sealed interface HomeAction {
    data object OnRetryClick : HomeAction
    data object OnListEndReached : HomeAction
}
