package dev.brunofelix.movies.presentation.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.brunofelix.movies.designsystem.components.SectionCard
import dev.brunofelix.movies.designsystem.components.SectionCardStyle
import dev.brunofelix.movies.designsystem.theme.PMovieTheme
import dev.brunofelix.movies.designsystem.theme.size20
import dev.brunofelix.movies.designsystem.theme.spacing8
import dev.brunofelix.movies.core.presentation.R

private const val COLLAPSED_LINES = 3

/** Where the fade of the collapsed overview starts and turns fully transparent, as fractions of its height. */
private const val FADE_START = 0.3f
private const val FADE_END = 0.85f

/**
 * Empty space the Material arrow icons leave under the chevron. The section reports itself this
 * much shorter, so the gap below it looks the same as under the other sections.
 */
private val ARROW_GLYPH_INSET = spacing8

/**
 * Overview collapsed to three lines. When the text doesn't fit, it fades out at the bottom under
 * an arrow, and tapping anywhere on the text or the arrow expands or collapses it.
 */
@Composable
fun MovieOverview(
    overview: String,
    modifier: Modifier = Modifier
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    var isTruncated by remember { mutableStateOf(false) }

    SectionCard(
        title = stringResource(R.string.overview),
        style = SectionCardStyle.Plain,
        modifier = modifier.layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            val bottomTrim = if (isTruncated) ARROW_GLYPH_INSET.roundToPx() else 0
            layout(placeable.width, placeable.height - bottomTrim) {
                placeable.place(0, 0)
            }
        }
    ) {
        Box(
            modifier = Modifier.clickable(
                enabled = isTruncated,
                interactionSource = null,
                indication = null,
                onClick = { isExpanded = !isExpanded }
            )
        ) {
            Text(
                text = overview,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = if (isExpanded) Int.MAX_VALUE else COLLAPSED_LINES,
                overflow = TextOverflow.Clip,
                onTextLayout = { result ->
                    if (!isExpanded) isTruncated = result.hasVisualOverflow
                },
                modifier = Modifier
                    .animateContentSize()
                    .then(
                        when {
                            !isTruncated -> Modifier
                            isExpanded -> Modifier.padding(bottom = size20)
                            else -> Modifier.fadeOutBottom()
                        }
                    )
            )
            if (isTruncated) {
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    contentDescription = stringResource(
                        if (isExpanded) R.string.overview_collapse else R.string.overview_expand
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .clickable(
                            interactionSource = null,
                            indication = ripple(bounded = false, radius = size20),
                            onClick = { isExpanded = !isExpanded }
                        )
                )
            }
        }
    }
}

/** Fades the content out towards its bottom edge, whatever is drawn behind it. */
private fun Modifier.fadeOutBottom(): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        drawRect(
            brush = Brush.verticalGradient(FADE_START to Color.Black, FADE_END to Color.Transparent),
            blendMode = BlendMode.DstIn
        )
    }

@Preview
@Composable
private fun Preview() {
    PMovieTheme {
        MovieOverview(
            overview = "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod " +
                "tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, " +
                "quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo."
        )
    }
}

@Preview
@Composable
private fun ShortPreview() {
    PMovieTheme {
        MovieOverview(overview = "Lorem ipsum dolor sit amet.")
    }
}
