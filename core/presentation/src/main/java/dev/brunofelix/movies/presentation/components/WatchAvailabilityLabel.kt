package dev.brunofelix.movies.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Theaters
import androidx.compose.material.icons.outlined.TvOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import dev.brunofelix.movies.core.presentation.R
import dev.brunofelix.movies.designsystem.theme.OutlineMedium
import dev.brunofelix.movies.designsystem.theme.PMovieTheme
import dev.brunofelix.movies.designsystem.theme.ScrimMedium
import dev.brunofelix.movies.designsystem.theme.shapeRounded32
import dev.brunofelix.movies.designsystem.theme.shapeRounded8
import dev.brunofelix.movies.designsystem.theme.size1
import dev.brunofelix.movies.designsystem.theme.size16
import dev.brunofelix.movies.designsystem.theme.size20
import dev.brunofelix.movies.designsystem.theme.size28
import dev.brunofelix.movies.designsystem.theme.size32
import dev.brunofelix.movies.designsystem.theme.spacing12
import dev.brunofelix.movies.designsystem.theme.spacing4
import dev.brunofelix.movies.designsystem.theme.spacing8
import dev.brunofelix.movies.domain.model.WatchAvailability
import dev.brunofelix.movies.domain.model.WatchProvider

/**
 * How [WatchAvailabilityLabel] draws itself.
 */
enum class WatchAvailabilityStyle {
    /** Bordered pills with the service logo and name, introduced by a caption. */
    Pills,

    /** Bare service logos, compact enough to sit over the backdrop of a details screen. */
    Icons
}

/**
 * Tells where a movie or TV show can be watched: its streaming services, or that it is in
 * theaters, not on streaming, or that the user's region has no streaming data. Services
 * estimated from other regions come with a note saying so.
 *
 * The [WatchAvailabilityStyle.Pills] style also credits JustWatch, the source of the data.
 */
@Composable
fun WatchAvailabilityLabel(
    availability: WatchAvailability,
    modifier: Modifier = Modifier,
    style: WatchAvailabilityStyle = WatchAvailabilityStyle.Pills
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing8),
        modifier = modifier.fillMaxWidth()
    ) {
        when (availability) {
            is WatchAvailability.Streaming -> when (style) {
                WatchAvailabilityStyle.Pills -> StreamingPills(availability)
                WatchAvailabilityStyle.Icons -> StreamingIcons(availability)
            }
            WatchAvailability.InTheaters -> StatusLabel(
                text = stringResource(R.string.watch_in_theaters),
                icon = Icons.Outlined.Theaters,
                iconTint = MaterialTheme.colorScheme.primary,
                style = style
            )
            WatchAvailability.Unavailable -> StatusLabel(
                text = stringResource(R.string.watch_unavailable),
                icon = Icons.Outlined.TvOff,
                iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                style = style
            )
            WatchAvailability.Unknown -> StatusLabel(
                text = stringResource(R.string.watch_unknown),
                icon = Icons.AutoMirrored.Outlined.HelpOutline,
                iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                style = style
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StreamingPills(availability: WatchAvailability.Streaming) {
    Text(
        text = stringResource(
            if (availability.isEstimated) R.string.watch_likely_available_on else R.string.watch_available_on
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodySmall
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(spacing8, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(spacing8),
        modifier = Modifier.fillMaxWidth()
    ) {
        availability.providers.forEach { provider ->
            AvailabilityPill(text = provider.name) {
                WatchProviderLogo(logoUrl = provider.logoPath)
            }
        }
    }
    EstimateNote(isEstimated = availability.isEstimated)
    Text(
        text = stringResource(R.string.watch_providers_source),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelSmall
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StreamingIcons(availability: WatchAvailability.Streaming) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(spacing12, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(spacing8),
        modifier = Modifier.fillMaxWidth()
    ) {
        availability.providers.forEach { provider ->
            WatchProviderLogo(
                logoUrl = provider.logoPath,
                size = size28,
                shape = shapeRounded8,
                contentDescription = provider.name
            )
        }
    }
    EstimateNote(isEstimated = availability.isEstimated)
}

@Composable
private fun EstimateNote(isEstimated: Boolean) {
    if (!isEstimated) return
    Text(
        text = stringResource(R.string.watch_estimate_note),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelSmall
    )
}

@Composable
private fun StatusLabel(
    text: String,
    icon: ImageVector,
    iconTint: Color,
    style: WatchAvailabilityStyle
) {
    when (style) {
        WatchAvailabilityStyle.Pills -> AvailabilityPill(text = text) {
            StatusIcon(icon = icon, tint = iconTint, size = size20)
        }
        WatchAvailabilityStyle.Icons -> Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing4)
        ) {
            StatusIcon(icon = icon, tint = iconTint, size = size16)
            Text(
                text = text,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun AvailabilityPill(
    text: String,
    leading: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing8),
        modifier = Modifier
            .height(size32)
            .clip(shapeRounded32)
            .border(border = BorderStroke(width = size1, color = OutlineMedium), shape = shapeRounded32)
            .background(color = ScrimMedium)
            .padding(start = spacing8, end = spacing12)
    ) {
        leading()
        Text(
            text = text,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StatusIcon(
    icon: ImageVector,
    tint: Color,
    size: Dp
) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(size)
    )
}

private val previewProviders = listOf(
    WatchProvider(id = 8L, name = "Netflix"),
    WatchProvider(id = 119L, name = "Amazon Prime Video"),
    WatchProvider(id = 337L, name = "Disney Plus")
)

@Preview
@Composable
private fun StreamingPreview() {
    PMovieTheme {
        WatchAvailabilityLabel(availability = WatchAvailability.Streaming(previewProviders))
    }
}

@Preview
@Composable
private fun StreamingIconsPreview() {
    PMovieTheme {
        WatchAvailabilityLabel(
            availability = WatchAvailability.Streaming(previewProviders),
            style = WatchAvailabilityStyle.Icons
        )
    }
}

@Preview
@Composable
private fun EstimatedPreview() {
    PMovieTheme {
        WatchAvailabilityLabel(
            availability = WatchAvailability.Streaming(
                providers = listOf(WatchProvider(id = 337L, name = "Disney Plus")),
                isEstimated = true
            )
        )
    }
}

@Preview
@Composable
private fun EstimatedIconsPreview() {
    PMovieTheme {
        WatchAvailabilityLabel(
            availability = WatchAvailability.Streaming(
                providers = listOf(WatchProvider(id = 337L, name = "Disney Plus")),
                isEstimated = true
            ),
            style = WatchAvailabilityStyle.Icons
        )
    }
}

@Preview
@Composable
private fun InTheatersPreview() {
    PMovieTheme {
        WatchAvailabilityLabel(availability = WatchAvailability.InTheaters)
    }
}

@Preview
@Composable
private fun UnavailablePreview() {
    PMovieTheme {
        WatchAvailabilityLabel(availability = WatchAvailability.Unavailable)
    }
}

@Preview
@Composable
private fun UnavailableIconsPreview() {
    PMovieTheme {
        WatchAvailabilityLabel(availability = WatchAvailability.Unavailable, style = WatchAvailabilityStyle.Icons)
    }
}

@Preview
@Composable
private fun UnknownPreview() {
    PMovieTheme {
        WatchAvailabilityLabel(availability = WatchAvailability.Unknown)
    }
}
