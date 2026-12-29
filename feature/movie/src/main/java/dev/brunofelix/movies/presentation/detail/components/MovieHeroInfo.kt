package dev.brunofelix.movies.presentation.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.brunofelix.movies.designsystem.theme.PMovieTheme
import dev.brunofelix.movies.designsystem.theme.RatingStar
import dev.brunofelix.movies.designsystem.theme.size16
import dev.brunofelix.movies.designsystem.theme.spacing4
import dev.brunofelix.movies.designsystem.theme.spacing8
import dev.brunofelix.movies.domain.model.MovieGenre
import dev.brunofelix.movies.domain.model.WatchAvailability
import dev.brunofelix.movies.domain.model.WatchProvider
import dev.brunofelix.movies.presentation.components.WatchAvailabilityLabel
import dev.brunofelix.movies.presentation.components.WatchAvailabilityStyle
import dev.brunofelix.movies.presentation.model.MovieUiModel

private const val SEPARATOR = " · "
private const val GENRES_MAX_LINES = 2

/**
 * Summary drawn over the bottom of the poster, as on Apple TV: the rating, release date and
 * duration on one line, the genres below it and the watch availability last.
 */
@Composable
internal fun MovieHeroInfo(
    movie: MovieUiModel,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing8),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing4)
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = RatingStar,
                modifier = Modifier.size(size16)
            )
            Text(
                text = listOf(movie.voteAverage, movie.releaseDate, movie.duration)
                    .filter(String::isNotBlank)
                    .joinToString(SEPARATOR),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
        if (movie.genres.isNotEmpty()) {
            Text(
                text = movie.genres.joinToString(SEPARATOR) { it.name },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                maxLines = GENRES_MAX_LINES,
                overflow = TextOverflow.Ellipsis
            )
        }
        movie.watchAvailability?.let { availability ->
            WatchAvailabilityLabel(
                availability = availability,
                style = WatchAvailabilityStyle.Icons,
                modifier = Modifier.padding(top = spacing8)
            )
        }
    }
}

@Preview
@Composable
private fun StreamingPreview() {
    PMovieTheme {
        MovieHeroInfo(
            movie = MovieUiModel(
                releaseDate = "22/10/2021",
                voteAverage = "7.8",
                duration = "2h 35m",
                genres = listOf(MovieGenre(name = "Science Fiction"), MovieGenre(name = "Adventure")),
                watchAvailability = WatchAvailability.Streaming(
                    listOf(WatchProvider(id = 1899L, name = "Max"), WatchProvider(id = 8L, name = "Netflix"))
                )
            )
        )
    }
}

@Preview
@Composable
private fun InTheatersPreview() {
    PMovieTheme {
        MovieHeroInfo(
            movie = MovieUiModel(
                releaseDate = "01/04/2026",
                voteAverage = "7.3",
                duration = "1h 38m",
                genres = listOf(MovieGenre(name = "Animation"), MovieGenre(name = "Comedy")),
                watchAvailability = WatchAvailability.InTheaters
            )
        )
    }
}
