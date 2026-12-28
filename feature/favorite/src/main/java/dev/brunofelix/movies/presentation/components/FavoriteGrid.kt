package dev.brunofelix.movies.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.brunofelix.movies.designsystem.theme.PMovieTheme
import dev.brunofelix.movies.designsystem.theme.spacing8
import dev.brunofelix.movies.domain.model.Media
import dev.brunofelix.movies.domain.model.enums.MediaType

private const val GRID_COLUMNS = 3
private const val PREVIEW_ITEMS = 7

/**
 * Poster grid of the favorites, laid out like the full lists opened from "View more".
 */
@Composable
internal fun FavoriteGrid(
    medias: List<Media>,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
    contentPadding: PaddingValues = PaddingValues(),
    onMediaClick: (Media) -> Unit = {}
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(GRID_COLUMNS),
        state = state,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(spacing8, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(spacing8),
        modifier = modifier.fillMaxSize()
    ) {
        items(items = medias, key = { media -> "${media.type}-${media.id}" }) { media ->
            MediaCard(media = media, onClick = { onMediaClick(media) })
        }
    }
}

@Preview
@Composable
private fun Preview() {
    PMovieTheme {
        FavoriteGrid(
            medias = (1..PREVIEW_ITEMS).map { Media(id = it.toLong(), title = "Movie $it", type = MediaType.MOVIE) }
        )
    }
}
