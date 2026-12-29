package dev.brunofelix.movies.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.brunofelix.movies.designsystem.theme.PMovieTheme
import dev.brunofelix.movies.designsystem.theme.ScrimHeavy
import dev.brunofelix.movies.designsystem.theme.ScrimMedium
import dev.brunofelix.movies.designsystem.theme.spacing16

/** TMDB posters are 2:3, so a poster as wide as the screen is 1.5 times as tall. */
private const val POSTER_HEIGHT_TO_WIDTH = 1.5f

/** Where the scrim under the summary starts, ramps up and turns opaque, as fractions of the poster height. */
private const val SCRIM_START = 0.45f
private const val SCRIM_MIDDLE = 0.7f
private const val SCRIM_STRONG = 0.85f

/** Trimmed off the bottom of the poster, which fades into the content anyway, to show more of it. */
private val POSTER_TRIM = spacing16

/**
 * Height of the full-width poster at the top of the details screens and of their skeleton.
 */
@Composable
fun detailPosterHeight(): Dp {
    return LocalConfiguration.current.screenWidthDp.dp * POSTER_HEIGHT_TO_WIDTH - POSTER_TRIM
}

/**
 * Scrim that keeps the summary readable over the poster and blends it into the screen background.
 */
@Composable
fun detailPosterScrim(): Brush {
    return Brush.verticalGradient(
        SCRIM_START to Color.Transparent,
        SCRIM_MIDDLE to ScrimMedium,
        SCRIM_STRONG to ScrimHeavy,
        1f to MaterialTheme.colorScheme.background
    )
}

@Preview
@Composable
private fun Preview() {
    PMovieTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(detailPosterHeight())
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .background(detailPosterScrim())
        )
    }
}
