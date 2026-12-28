package dev.brunofelix.movies.data.remote.source

import dev.brunofelix.movies.domain.model.Cast
import dev.brunofelix.movies.domain.model.Movie
import dev.brunofelix.movies.domain.model.Video
import dev.brunofelix.movies.domain.model.WatchProvider
import dev.brunofelix.movies.domain.model.WatchProviderOffers
import dev.brunofelix.movies.domain.model.enums.ReleaseType

/**
 * Remote data source for Movie-related operations.
 */
interface MovieRemoteDataSource {
    /**
     * Fetches a list of popular movies for a specific page.
     */
    suspend fun getPopulars(page: Int): Result<List<Movie>>

    /**
     * Fetches a list of upcoming movies for a specific page.
     */
    suspend fun getUpcoming(page: Int): Result<List<Movie>>

    /**
     * Fetches a list of top-rated movies for a specific page.
     */
    suspend fun getTopRated(page: Int): Result<List<Movie>>

    /**
     * Searches for movies by a query string.
     * @param query The search query.
     * @param page The page number to fetch.
     * @return A [Result] containing a list of [Movie]s.
     */
    suspend fun search(query: String, page: Int): Result<List<Movie>>

    /**
     * Fetches movie details by ID.
     * @param id The unique movie identifier.
     * @return A [Result] containing the [Movie] domain model.
     */
    suspend fun getDetails(id: Long): Result<Movie>

    /**
     * Fetches movie videos by ID.
     * @param id The unique movie identifier.
     * @return A [Result] containing a list of [Video] domain models.
     */
    suspend fun getVideos(id: Long): Result<List<Video>>

    /**
     * Fetches the movie cast by ID.
     * @param id The unique movie identifier.
     * @return A [Result] containing a list of [Cast] domain models.
     */
    suspend fun getCast(id: Long): Result<List<Cast>>

    /**
     * Fetches the streaming services that offer a movie, split between [region] and the others.
     * @param id The unique movie identifier.
     * @param region ISO 3166-1 code of the user's region, e.g. `BR`.
     * @return A [Result] containing the [WatchProviderOffers].
     */
    suspend fun getWatchProviders(id: Long, region: String): Result<WatchProviderOffers>

    /**
     * Fetches the streaming services that operate in [region] for movies.
     * @return A [Result] containing a list of [WatchProvider] domain models.
     */
    suspend fun getWatchProviderCatalog(region: String): Result<List<WatchProvider>>

    /**
     * Fetches movies released between [startDate] and [endDate] through the given [type].
     * @param startDate Inclusive lower bound, as `yyyy-MM-dd`.
     * @param endDate Inclusive upper bound, as `yyyy-MM-dd`.
     * @return A [Result] containing a list of [Movie]s.
     */
    suspend fun getReleases(
        startDate: String,
        endDate: String,
        type: ReleaseType,
        page: Int
    ): Result<List<Movie>>
}
