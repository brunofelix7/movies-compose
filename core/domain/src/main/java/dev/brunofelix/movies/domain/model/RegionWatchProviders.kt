package dev.brunofelix.movies.domain.model

/**
 * Streaming services offering a movie or TV show in the user's region.
 *
 * @property providers The services, empty when none offers it, or `null` when TMDB has no data
 * for the region and they could not be estimated either.
 * @property isEstimated Whether [providers] were estimated from other regions because TMDB has
 * no data for the user's one.
 */
data class RegionWatchProviders(
    val providers: List<WatchProvider>? = null,
    val isEstimated: Boolean = false
)
