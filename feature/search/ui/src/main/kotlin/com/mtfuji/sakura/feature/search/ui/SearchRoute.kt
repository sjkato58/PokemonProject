package com.mtfuji.sakura.feature.search.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data object SearchRoute

fun NavGraphBuilder.searchRoute() {
    composable<SearchRoute> {
        SearchRoute()
    }
}

@Composable
fun SearchRoute() {
    SearchScreen()
}
