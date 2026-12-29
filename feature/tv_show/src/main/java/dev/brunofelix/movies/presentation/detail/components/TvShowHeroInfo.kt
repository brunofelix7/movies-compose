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
import androidx.compose.ui.res.stringResource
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
import dev.brunofelix.movies.feature.tv_show.R
import dev.brunofelix.movies.presentation.components.WatchAvailabilityLabel
import dev.brunofelix.movies.presentation.components.WatchAvailabilityStyle
import dev.brunofelix.movies.presentation.model.TvShowUiModel

private const val SEPARATOR = " · "
private const val GENRES_MAX_LINES = 2

/**
 * Summary drawn over the bottom of the backdrop, as on Apple TV: the rating, first air date and
 * season and episode counts on one line, the genres below it and the streaming services last.
 */
@Composable
internal fun TvShowHeroInfo(
    tvShow: TvShowUiModel,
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
                text = listOf(
                    tvShow.voteAverage,
                    tvShow.firstAirDate,
                    stringResource(R.string.seasons, tvShow.numberOfSeasons),
                    stringResource(R.string.episodes, tvShow.numberOfEpisodes)
                ).joinToString(SEPARATOR),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
        if (tvShow.genres.isNotEmpty()) {
            Text(
                text = tvShow.genres.joinToString(SEPARATOR) { it.name },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                maxLines = GENRES_MAX_LINES,
                overflow = TextOverflow.Ellipsis
            )
        }
        tvShow.watchAvailability?.let { availability ->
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
private fun Preview() {
    PMovieTheme {
        TvShowHeroInfo(
            tvShow = TvShowUiModel(
                firstAirDate = "01/11/2019",
                voteAverage = "8.1",
                numberOfSeasons = 3,
                numberOfEpisodes = 24,
                genres = listOf(
                    MovieGenre(name = "Drama"),
                    MovieGenre(name = "Sci-Fi & Fantasy"),
                    MovieGenre(name = "Action & Adventure")
                ),
                watchAvailability = WatchAvailability.Streaming(
                    listOf(WatchProvider(id = 119L, name = "Amazon Prime Video"), WatchProvider(id = 350L, name = "Apple TV"))
                )
            )
        )
    }
}
