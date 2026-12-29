package dev.brunofelix.movies.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import dev.brunofelix.movies.designsystem.theme.PMovieTheme
import dev.brunofelix.movies.designsystem.theme.shapeCircle
import dev.brunofelix.movies.designsystem.theme.shapeRounded12
import dev.brunofelix.movies.designsystem.theme.shapeRounded4
import dev.brunofelix.movies.designsystem.theme.shapeRounded8
import dev.brunofelix.movies.designsystem.theme.size120
import dev.brunofelix.movies.designsystem.theme.size16
import dev.brunofelix.movies.designsystem.theme.size160
import dev.brunofelix.movies.designsystem.theme.size20
import dev.brunofelix.movies.designsystem.theme.size200
import dev.brunofelix.movies.designsystem.theme.size28
import dev.brunofelix.movies.designsystem.theme.size30
import dev.brunofelix.movies.designsystem.theme.size5
import dev.brunofelix.movies.designsystem.theme.size72
import dev.brunofelix.movies.designsystem.theme.size88
import dev.brunofelix.movies.designsystem.theme.spacing12
import dev.brunofelix.movies.designsystem.theme.spacing16
import dev.brunofelix.movies.designsystem.theme.spacing32
import dev.brunofelix.movies.designsystem.theme.spacing4
import dev.brunofelix.movies.designsystem.theme.spacing8

const val DETAIL_SKELETON_TEST_TAG = "detail_skeleton"
const val DETAIL_SKELETON_SEASONS_TEST_TAG = "detail_skeleton_seasons"

private const val SUMMARY_WIDTH_FRACTION = 0.6f
private const val SUMMARY_WITH_SEASONS_WIDTH_FRACTION = 0.8f
private const val GENRES_WIDTH_FRACTION = 0.5f
private const val OVERVIEW_LAST_LINE_WIDTH_FRACTION = 0.7f
private const val EPISODE_COUNT = 3
private const val CAST_COUNT = 4

/**
 * Loading placeholder of the details screens, laid out like the content that replaces it: the
 * poster with the summary over its bottom, then the overview, trailer and cast sections.
 *
 * @param hasSeasons Whether to include the seasons section, which comes first on TV shows.
 */
@Composable
fun DetailSkeleton(
    modifier: Modifier = Modifier,
    hasSeasons: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag(DETAIL_SKELETON_TEST_TAG)
            // Not scrollable: it only lets the sections run past the bottom of the screen.
            .verticalScroll(rememberScrollState(), enabled = false)
    ) {
        PosterSkeleton(
            summaryWidthFraction = if (hasSeasons) SUMMARY_WITH_SEASONS_WIDTH_FRACTION else SUMMARY_WIDTH_FRACTION
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(spacing32),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing16)
        ) {
            if (hasSeasons) SeasonsSkeleton()
            OverviewSkeleton()
            TrailerSkeleton()
            CastSkeleton()
        }
    }
}

@Composable
private fun PosterSkeleton(summaryWidthFraction: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(detailPosterHeight())
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shimmerEffect()
                .background(detailPosterScrim())
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing8),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(spacing16)
        ) {
            TextLineSkeleton(modifier = Modifier.fillMaxWidth(summaryWidthFraction))
            TextLineSkeleton(modifier = Modifier.fillMaxWidth(GENRES_WIDTH_FRACTION))
            Box(
                modifier = Modifier
                    .padding(top = spacing8)
                    .size(size28)
                    .clip(shapeRounded8)
                    .shimmerEffect()
            )
        }
    }
}

@Composable
private fun SeasonsSkeleton() {
    SectionSkeleton(modifier = Modifier.testTag(DETAIL_SKELETON_SEASONS_TEST_TAG)) {
        Column {
            Column(
                verticalArrangement = Arrangement.spacedBy(spacing4),
                modifier = Modifier.padding(vertical = spacing8)
            ) {
                TextLineSkeleton(modifier = Modifier.width(size88))
                TextLineSkeleton(modifier = Modifier.width(size120))
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing12),
                modifier = Modifier.horizontalScroll(rememberScrollState(), enabled = false)
            ) {
                repeat(EPISODE_COUNT) {
                    Box(
                        modifier = Modifier
                            .size(size160)
                            .clip(shapeRounded12)
                            .shimmerEffect()
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewSkeleton() {
    SectionSkeleton {
        Column(verticalArrangement = Arrangement.spacedBy(spacing4)) {
            TextLineSkeleton(modifier = Modifier.fillMaxWidth())
            TextLineSkeleton(modifier = Modifier.fillMaxWidth())
            TextLineSkeleton(modifier = Modifier.fillMaxWidth(OVERVIEW_LAST_LINE_WIDTH_FRACTION))
        }
    }
}

@Composable
private fun TrailerSkeleton() {
    SectionSkeleton {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(size200)
                .clip(shapeRounded8)
                .shimmerEffect()
        )
    }
}

@Composable
private fun CastSkeleton() {
    SectionSkeleton {
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing16),
            modifier = Modifier.horizontalScroll(rememberScrollState(), enabled = false)
        ) {
            repeat(CAST_COUNT) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(spacing8)
                ) {
                    Box(
                        modifier = Modifier
                            .size(size88)
                            .clip(shapeCircle)
                            .shimmerEffect()
                    )
                    TextLineSkeleton(modifier = Modifier.width(size72))
                }
            }
        }
    }
}

/** Mirrors the plain [SectionCard]: the title with its accent bar, and the content below. */
@Composable
private fun SectionSkeleton(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(spacing16),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing8)
        ) {
            Box(
                modifier = Modifier
                    .size(size5, size30)
                    .clip(shapeCircle)
                    .shimmerEffect()
            )
            Box(
                modifier = Modifier
                    .size(size120, size20)
                    .clip(shapeRounded4)
                    .shimmerEffect()
            )
        }
        content()
    }
}

@Composable
private fun TextLineSkeleton(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(size16)
            .clip(shapeRounded4)
            .shimmerEffect()
    )
}

@Preview
@Composable
private fun MoviePreview() {
    PMovieTheme {
        DetailSkeleton()
    }
}

@Preview
@Composable
private fun TvShowPreview() {
    PMovieTheme {
        DetailSkeleton(hasSeasons = true)
    }
}
