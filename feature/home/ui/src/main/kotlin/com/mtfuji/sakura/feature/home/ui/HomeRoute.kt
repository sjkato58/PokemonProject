package com.mtfuji.sakura.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mtfuji.sakura.core.ui.ObserveAsEvents
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel

@Serializable
data object HomeRoute

fun NavGraphBuilder.homeRoute(
    onShowSnackbar: (String) -> Unit,
) {
    composable<HomeRoute> {
        HomeRoute(
            onShowSnackbar = onShowSnackbar,
        )
    }
}

@Composable
fun HomeRoute(
    onShowSnackbar: (String) -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is HomeEvent.ShowSnackbar -> onShowSnackbar(event.message.asString(context))
        }
    }

    HomeScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}
