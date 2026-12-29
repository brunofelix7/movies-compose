package dev.brunofelix.movies.presentation.detail.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import coil.request.ImageRequest
import dev.brunofelix.movies.designsystem.components.SectionCard
import dev.brunofelix.movies.designsystem.components.SectionCardStyle
import dev.brunofelix.movies.designsystem.components.detailPosterHeight
import dev.brunofelix.movies.designsystem.components.detailPosterScrim
import dev.brunofelix.movies.designsystem.theme.PMovieTheme
import dev.brunofelix.movies.designsystem.theme.size200
import dev.brunofelix.movies.designsystem.theme.spacing100
import dev.brunofelix.movies.designsystem.theme.spacing16
import dev.brunofelix.movies.designsystem.theme.spacing32
import dev.brunofelix.movies.domain.model.MovieGenre
import dev.brunofelix.movies.domain.model.WatchAvailability
import dev.brunofelix.movies.domain.model.WatchProvider
import dev.brunofelix.movies.presentation.components.CastSection
import dev.brunofelix.movies.presentation.components.MovieOverview
import dev.brunofelix.movies.presentation.components.YouTubePlayer
import dev.brunofelix.movies.presentation.detail.SeasonsState
import dev.brunofelix.movies.presentation.model.CastUiModel
import dev.brunofelix.movies.presentation.model.SeasonUiModel
import dev.brunofelix.movies.presentation.model.TvShowUiModel
import dev.brunofelix.movies.core.presentation.R as PresentationR

private const val PARALLAX_FACTOR = 0.5f

/**
 * Scrolling body of the TV show details: a parallax poster with the summary drawn over its
 * bottom, as on Apple TV, followed by the seasons, overview, trailer and cast sections.
 */
@Composable
internal fun TvShowDetailContent(
    tvShow: TvShowUiModel,
    seasonsState: SeasonsState,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    onSeasonToggle: (Int) -> Unit = {},
    onSeasonRetry: (Int) -> Unit = {}
) {
    val posterHeight = detailPosterHeight()
    val background = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(background)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(tvShow.posterPath)
                .crossfade(true)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxWidth()
                .height(posterHeight)
                .graphicsLayer {
                    val collapseRange = posterHeight.toPx()
                    val collapseFraction = (scrollState.value / collapseRange).coerceIn(0f, 1f)
                    alpha = 1f - collapseFraction
                    translationY = -scrollState.value * PARALLAX_FACTOR
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(posterHeight)
                    .background(detailPosterScrim())
            ) {
                TvShowHeroInfo(
                    tvShow = tvShow,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = spacing16, end = spacing16, bottom = spacing16)
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(spacing32),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(background)
                    .padding(horizontal = spacing16)
            ) {
                SeasonsSection(
                    seasons = tvShow.seasons,
                    state = seasonsState,
                    onSeasonToggle = onSeasonToggle,
                    onSeasonRetry = onSeasonRetry
                )

                MovieOverview(overview = tvShow.overview)

                tvShow.trailerKey?.let { key ->
                    SectionCard(
                        title = stringResource(PresentationR.string.trailer),
                        style = SectionCardStyle.Plain
                    ) {
                        YouTubePlayer(
                            videoId = key,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(size200)
                        )
                    }
                }

                CastSection(cast = tvShow.cast)

                Spacer(modifier = Modifier.height(spacing100))
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    PMovieTheme {
        TvShowDetailContent(
            tvShow = TvShowUiModel(
                name = "The Last of Us",
                firstAirDate = "15/01/2023",
                voteAverage = "8.6",
                numberOfSeasons = 1,
                numberOfEpisodes = 9,
                overview = "Twenty years after modern civilization has been destroyed, Joel, a hardened survivor, " +
                    "is hired to smuggle Ellie, a 14-year-old girl, out of an oppressive quarantine zone.",
                genres = listOf(
                    MovieGenre(name = "Action"),
                    MovieGenre(name = "Adventure"),
                    MovieGenre(name = "Drama")
                ),
                seasons = listOf(
                    SeasonUiModel(id = 1L, name = "Season 1", seasonNumber = 1, episodeCount = 9, airYear = "2023")
                ),
                cast = listOf(
                    CastUiModel(id = 1L, name = "Pedro Pascal", character = "Joel Miller"),
                    CastUiModel(id = 2L, name = "Bella Ramsey", character = "Ellie Williams")
                ),
                watchAvailability = WatchAvailability.Streaming(listOf(WatchProvider(id = 1899L, name = "Max")))
            ),
            seasonsState = SeasonsState()
        )
    }
}
