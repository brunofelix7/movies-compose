package dev.brunofelix.movies.domain.model

/**
 * Where a movie or TV show can be watched right now.
 */
sealed interface WatchAvailability {

    /**
     * Offered by at least one streaming service, ordered by relevance.
     *
     * @property isEstimated Whether the services were estimated from other regions, because
     * TMDB has no data for the user's one.
     */
    data class Streaming(
        val providers: List<WatchProvider>,
        val isEstimated: Boolean = false
    ) : WatchAvailability

    /** A movie that premiered recently and is not on any streaming service yet. */
    data object InTheaters : WatchAvailability

    /** Not on any streaming service, either because it is unreleased or it left the catalogs. */
    data object Unavailable : WatchAvailability

    /** TMDB has no streaming data for the user's region, so it is unknown whether it streams there. */
    data object Unknown : WatchAvailability
}
