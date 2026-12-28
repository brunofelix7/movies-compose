package dev.brunofelix.movies.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.brunofelix.movies.designsystem.components.EmptyState
import dev.brunofelix.movies.designsystem.components.GradientBackground
import dev.brunofelix.movies.designsystem.components.LoadingState
import dev.brunofelix.movies.designsystem.components.SelectorContentSpacing
import dev.brunofelix.movies.designsystem.components.SelectorTopSpacing
import dev.brunofelix.movies.designsystem.theme.PMovieTheme
import dev.brunofelix.movies.designsystem.theme.spacing12
import dev.brunofelix.movies.designsystem.theme.spacing16
import dev.brunofelix.movies.domain.model.Media
import dev.brunofelix.movies.domain.model.WatchProvider
import dev.brunofelix.movies.domain.model.enums.MediaType
import dev.brunofelix.movies.feature.favorite.R
import dev.brunofelix.movies.presentation.components.CategorySelector
import dev.brunofelix.movies.presentation.components.ErrorLayout
import dev.brunofelix.movies.presentation.components.FavoriteGrid
import dev.brunofelix.movies.presentation.components.WatchProviderSelector
import dev.brunofelix.movies.presentation.model.FavoriteCategory
import dev.brunofelix.movies.presentation.util.ObserveAsEvents
import dev.brunofelix.movies.presentation.util.UiState
import dev.brunofelix.movies.presentation.util.UiText

@Composable
internal fun FavoriteRoute(
    paddingValues: PaddingValues,
    onNavigateToDetails: (Media) -> Unit,
    viewModel: FavoriteViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.uiEvent) { event ->
        when (event) {
            is FavoriteUiEvent.NavigateToDetails -> onNavigateToDetails(event.media)
        }
    }

    FavoriteScreen(
        uiState = uiState,
        onAction = viewModel::onAction,
        paddingValues = paddingValues
    )
}

@Composable
internal fun FavoriteScreen(
    uiState: FavoriteUiState,
    onAction: (FavoriteUiAction) -> Unit,
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues = PaddingValues()
) {
    // One state per category, otherwise every category lands on the scroll position of the
    // last one that was scrolled.
    val gridStates = FavoriteCategory.entries.map { category ->
        key(category) { rememberLazyGridState() }
    }
    val gridState = gridStates[uiState.selectedCategory.ordinal]

    val topInset = paddingValues.calculateTopPadding()
    val bottomInset = paddingValues.calculateBottomPadding()
    val medias = uiState.medias

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topInset)
        ) {
            CategorySelector(
                categories = FavoriteCategory.entries,
                selectedCategory = uiState.selectedCategory,
                onCategorySelected = { category ->
                    if (category is FavoriteCategory) {
                        onAction(FavoriteUiAction.OnCategorySelected(category))
                    }
                },
                modifier = Modifier.padding(top = SelectorTopSpacing)
            )

            if (uiState.providers.isNotEmpty()) {
                WatchProviderSelector(
                    providers = uiState.providers,
                    selectedProviderId = uiState.selectedProviderId,
                    onProviderSelected = { onAction(FavoriteUiAction.OnProviderSelected(it)) },
                    modifier = Modifier.padding(top = spacing12)
                )
            }

            if (medias is UiState.Success) {
                FavoriteGrid(
                    medias = medias.data,
                    state = gridState,
                    contentPadding = PaddingValues(bottom = bottomInset + spacing16),
                    onMediaClick = { media -> onAction(FavoriteUiAction.OnMediaClick(media)) },
                    modifier = Modifier.padding(start = spacing16, end = spacing16, top = SelectorContentSpacing)
                )
            }
        }

        // Centred against the whole content area rather than the space left below the selector,
        // which is what used to push these states under the middle of the screen.
        val stateModifier = Modifier.padding(top = topInset, bottom = bottomInset)

        when (medias) {
            is UiState.Loading -> LoadingState(modifier = stateModifier)
            is UiState.Error -> ErrorLayout(modifier = stateModifier, errorMessage = medias.uiText)
            is UiState.Empty -> EmptyState(
                modifier = stateModifier,
                message = stringResource(R.string.favorites_empty)
            )
            else -> Unit
        }
    }
}

@Composable
private fun PreviewContainer(uiState: FavoriteUiState) {
    PMovieTheme {
        GradientBackground {
            FavoriteScreen(uiState = uiState, onAction = {})
        }
    }
}

@Preview
@Composable
private fun LoadingPreview() {
    PreviewContainer(FavoriteUiState(medias = UiState.Loading))
}

@Preview
@Composable
private fun SuccessPreview() {
    PreviewContainer(
        FavoriteUiState(
            providers = listOf(WatchProvider(id = 8L, name = "Netflix"), WatchProvider(id = 119L, name = "Prime Video")),
            selectedProviderId = 8L,
            medias = UiState.Success(
                listOf(
                    Media(id = 1L, title = "Movie 1", type = MediaType.MOVIE),
                    Media(id = 2L, title = "Movie 2", type = MediaType.MOVIE),
                    Media(id = 3L, title = "Movie 3", type = MediaType.MOVIE),
                    Media(id = 4L, title = "Movie 4", type = MediaType.MOVIE)
                )
            )
        )
    )
}

@Preview
@Composable
private fun EmptyPreview() {
    PreviewContainer(FavoriteUiState(selectedCategory = FavoriteCategory.TV_SHOWS, medias = UiState.Empty))
}

@Preview
@Composable
private fun ErrorPreview() {
    PreviewContainer(FavoriteUiState(medias = UiState.Error(UiText.DynamicString("Error"))))
}
