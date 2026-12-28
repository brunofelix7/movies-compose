package dev.brunofelix.movies.domain.repository

import dev.brunofelix.movies.domain.model.Cast
import dev.brunofelix.movies.domain.model.Movie
import dev.brunofelix.movies.domain.model.ReleaseMonth
import dev.brunofelix.movies.domain.model.Video
import dev.brunofelix.movies.domain.model.WatchProvider
import dev.brunofelix.movies.domain.model.WatchProviderOffers
import dev.brunofelix.movies.domain.model.enums.ReleaseType
import dev.brunofelix.movies.domain.util.Resource

/**
 * Repository interface for managing Movie data from both remote and local sources.
 */
interface MovieRepository {

    /**
     * Fetches detailed information for a specific movie from the remote source.
     * @param id The unique identifier of the movie.
     * @return A [Resource] containing the [Movie] details or an error.
     */
    suspend fun getDetails(id: Long): Resource<Movie>

    /**
     * Fetches a list of popular movies for a specific page.
     * @param page The page number to fetch.
     * @return A [Resource] containing a list of [Movie]s.
     */
    suspend fun getPopularMovies(page: Int): Resource<List<Movie>>

    /**
     * Fetches a list of upcoming movies for a specific page.
     * @param page The page number to fetch.
     * @return A [Resource] containing a list of [Movie]s.
     */
    suspend fun getUpcomingMovies(page: Int): Resource<List<Movie>>

    /**
     * Fetches a list of top-rated movies for a specific page.
     * @param page The page number to fetch.
     * @return A [Resource] containing a list of [Movie]s.
     */
    suspend fun getTopRatedMovies(page: Int): Resource<List<Movie>>

    /**
     * Fetches videos for a specific movie from the remote source.
     * @param id The unique identifier of the movie.
     * @return A [Resource] containing a list of [Video]s or an error.
     */
    suspend fun getVideos(id: Long): Resource<List<Video>>

    /**
     * Fetches the cast of a specific movie from the remote source.
     * @param id The unique identifier of the movie.
     * @return A [Resource] containing a list of [Cast] members or an error.
     */
    suspend fun getCast(id: Long): Resource<List<Cast>>

    /**
     * Fetches the streaming services that offer a specific movie, in the user's region and in
     * the other regions.
     * @param id The unique identifier of the movie.
     * @return A [Resource] containing the [WatchProviderOffers].
     */
    suspend fun getWatchProviders(id: Long): Resource<WatchProviderOffers>

    /**
     * Fetches the streaming services that operate in the user's region for movies.
     * @return A [Resource] containing the [WatchProvider]s, most relevant first.
     */
    suspend fun getWatchProviderCatalog(): Resource<List<WatchProvider>>

    /**
     * Fetches the movies released in [month] through the given [type].
     * @return A [Resource] containing a list of [Movie]s.
     */
    suspend fun getReleases(
        month: ReleaseMonth,
        type: ReleaseType,
        page: Int
    ): Resource<List<Movie>>
}