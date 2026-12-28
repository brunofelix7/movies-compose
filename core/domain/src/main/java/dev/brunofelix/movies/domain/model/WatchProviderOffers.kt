package dev.brunofelix.movies.domain.model

/**
 * Streaming services offering a movie or TV show, as TMDB lists them per region.
 *
 * @property userRegion Services of the user's region, `null` when TMDB has no data for it.
 * @property otherRegions Services of each of the other regions TMDB has data for.
 */
data class WatchProviderOffers(
    val userRegion: List<WatchProvider>? = null,
    val otherRegions: List<List<WatchProvider>> = emptyList()
)
