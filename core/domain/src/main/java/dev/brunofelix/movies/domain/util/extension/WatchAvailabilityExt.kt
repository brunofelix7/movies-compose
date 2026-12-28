package dev.brunofelix.movies.domain.util.extension

import dev.brunofelix.movies.domain.model.Movie
import dev.brunofelix.movies.domain.model.RegionWatchProviders
import dev.brunofelix.movies.domain.model.WatchAvailability
import java.time.LocalDate

/**
 * Days after its premiere during which a movie that no streaming service offers yet is
 * considered to be in theaters. TMDB's own "now playing" list uses a similar window.
 */
private const val THEATRICAL_WINDOW_DAYS = 45L

/**
 * [WatchAvailability.Streaming] when there is at least one provider (estimated or not),
 * [WatchAvailability.Unavailable] when there is none, and [WatchAvailability.Unknown] when the
 * region has no streaming data and no estimate either.
 */
fun RegionWatchProviders.toWatchAvailability(): WatchAvailability = when {
    providers == null -> WatchAvailability.Unknown
    providers.isEmpty() -> WatchAvailability.Unavailable
    else -> WatchAvailability.Streaming(providers = providers, isEstimated = isEstimated)
}

/**
 * Same as [RegionWatchProviders.toWatchAvailability], except that a movie whose premiere is at
 * most [THEATRICAL_WINDOW_DAYS] old is [WatchAvailability.InTheaters] unless the user's region
 * actually lists a streaming service: an estimate from other regions doesn't count, since
 * movies often reach streaming abroad while they are still in theaters locally.
 *
 * @param today Reference date, exposed for tests.
 */
fun Movie.toWatchAvailability(
    regionProviders: RegionWatchProviders,
    today: LocalDate = LocalDate.now()
): WatchAvailability {
    val isStreamingInRegion = !regionProviders.isEstimated && !regionProviders.providers.isNullOrEmpty()
    if (isStreamingInRegion) return regionProviders.toWatchAvailability()

    val premiere = runCatching { LocalDate.parse(releaseDate) }.getOrNull()
    return if (premiere != null && premiere in today.minusDays(THEATRICAL_WINDOW_DAYS)..today) {
        WatchAvailability.InTheaters
    } else {
        regionProviders.toWatchAvailability()
    }
}
