package com.mtfuji.sakura.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mtfuji.sakura.core.ui.UiText
import com.mtfuji.sakura.core.ui.theme.PokemonProjectTheme
import com.mtfuji.sakura.feature.home.ui.models.PokemonUi

internal const val HOME_LOADING_TAG = "home_loading"
internal const val HOME_LIST_TAG = "home_list"

/** How many rows before the end of the list the next page is requested. */
private const val LOAD_MORE_THRESHOLD = 10

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeState,
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(title = { Text(stringResource(R.string.home_title)) })
        when {
            state.isLoading -> LoadingContent()
            state.error != null -> ErrorContent(
                message = state.error,
                onRetryClick = { onAction(HomeAction.OnRetryClick) },
            )
            else -> PokemonList(state = state, onAction = onAction)
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.testTag(HOME_LOADING_TAG))
    }
}

@Composable
private fun ErrorContent(message: UiText, onRetryClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = message.asString(), textAlign = TextAlign.Center)
        Button(onClick = onRetryClick) {
            Text(stringResource(R.string.home_retry))
        }
    }
}

@Composable
private fun PokemonList(state: HomeState, onAction: (HomeAction) -> Unit) {
    val listState = rememberLazyListState()
    val isNearEnd by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index
            lastVisible != null && lastVisible >= layoutInfo.totalItemsCount - LOAD_MORE_THRESHOLD
        }
    }
    val currentOnAction by rememberUpdatedState(onAction)
    // Keyed on the size too, so a page too short to fill the screen still triggers the next one.
    LaunchedEffect(isNearEnd, state.pokemon.size) {
        if (isNearEnd) currentOnAction(HomeAction.OnListEndReached)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .testTag(HOME_LIST_TAG),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items = state.pokemon, key = { it.id }) { pokemon ->
            PokemonRow(pokemon)
        }
        if (state.isLoadingMore) {
            item(key = "loading_more") {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
        if (state.hasLoadMoreFailed) {
            item(key = "load_more_failed") {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextButton(onClick = { onAction(HomeAction.OnRetryClick) }) {
                        Text(stringResource(R.string.home_retry))
                    }
                }
            }
        }
    }
}

@Composable
private fun PokemonRow(pokemon: PokemonUi) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = pokemon.imageUrl,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
            )
            Column {
                Text(
                    text = pokemon.number,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(text = pokemon.name, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    PokemonProjectTheme {
        HomeScreen(
            state = HomeState(
                pokemon = listOf(
                    PokemonUi(1, "Bulbasaur", "#0001", ""),
                    PokemonUi(2, "Ivysaur", "#0002", ""),
                ),
            ),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenErrorPreview() {
    PokemonProjectTheme {
        HomeScreen(
            state = HomeState(error = UiText.DynamicString("Something went wrong.")),
            onAction = {},
        )
    }
}
