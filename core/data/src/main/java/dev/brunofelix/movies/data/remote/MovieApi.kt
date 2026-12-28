package dev.brunofelix.movies.data.remote

import dev.brunofelix.movies.data.remote.dto.CreditsRootDto
import dev.brunofelix.movies.data.remote.dto.VideoRootDto
import dev.brunofelix.movies.data.remote.dto.WatchProviderCatalogDto
import dev.brunofelix.movies.data.remote.dto.WatchProvidersRootDto
import dev.brunofelix.movies.data.remote.dto.movie.MovieDto
import dev.brunofelix.movies.data.remote.dto.movie.MovieRootDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit service interface for TMDB Movie API endpoints.
 */
interface MovieApi {

    /**
     * Fetches a paginated list of popular movies.
     * @param page The page number to fetch.
     * @return A [Response] containing a [MovieRootDto].
     */
    @GET("movie/popular")
    suspend fun getPopulars(
        @Query("page") page: Int
    ): Response<MovieRootDto>

    /**
     * Fetches a paginated list of upcoming movies.
     * @param page The page number to fetch.
     * @return A [Response] containing a [MovieRootDto].
     */
    @GET("movie/upcoming")
    suspend fun getUpcoming(
        @Query("page") page: Int
    ): Response<MovieRootDto>

    /**
     * Fetches a paginated list of top-rated movies.
     * @param page The page number to fetch.
     * @return A [Response] containing a [MovieRootDto].
     */
    @GET("movie/top_rated")
    suspend fun getTopRated(
        @Query("page") page: Int
    ): Response<MovieRootDto>

    /**
     * Fetches detailed information for a specific movie.
     * @param id The unique identifier of the movie.
     * @return A [Response] containing a [MovieDto].
     */
    @GET("movie/{id}")
    suspend fun getDetails(
        @Path("id") id: Long
    ): Response<MovieDto>

    /**
     * Searches for movies by a query string.
     * @param query The search query.
     * @param page The page number to fetch.
     * @return A [Response] containing a [MovieRootDto].
     */
    @GET("search/movie")
    suspend fun search(
        @Query("query") query: String,
        @Query("page") page: Int
    ): Response<MovieRootDto>

    /**
     * Fetches videos (trailers, teasers, etc.) for a specific movie.
     * @param id The unique identifier of the movie.
     * @return A [Response] containing a [VideoRootDto].
     */
    @GET("movie/{id}/videos")
    suspend fun getVideos(
        @Path("id") id: Long
    ): Response<VideoRootDto>

    /**
     * Fetches the cast and crew credited in a specific movie.
     * @param id The unique identifier of the movie.
     * @return A [Response] containing a [CreditsRootDto].
     */
    @GET("movie/{id}/credits")
    suspend fun getCredits(
        @Path("id") id: Long
    ): Response<CreditsRootDto>

    /**
     * Fetches the streaming offers of a specific movie in every region (data from JustWatch).
     * @param id The unique identifier of the movie.
     * @return A [Response] containing a [WatchProvidersRootDto].
     */
    @GET("movie/{id}/watch/providers")
    suspend fun getWatchProviders(
        @Path("id") id: Long
    ): Response<WatchProvidersRootDto>

    /**
     * Fetches the streaming services that operate in a region for movies.
     * @param region ISO 3166-1 code of the region, e.g. `BR`.
     * @return A [Response] containing a [WatchProviderCatalogDto].
     */
    @GET("watch/providers/movie")
    suspend fun getWatchProviderCatalog(
        @Query("watch_region") region: String
    ): Response<WatchProviderCatalogDto>

    /**
     * Fetches movies released within a date range.
     * @param startDate Inclusive lower bound, as `yyyy-MM-dd`.
     * @param endDate Inclusive upper bound, as `yyyy-MM-dd`.
     * @param releaseType TMDB release types to keep, pipe separated (e.g. `2|3` for theatrical).
     * @param sortBy TMDB sort expression.
     * @param page The page number to fetch.
     * @return A [Response] containing a [MovieRootDto].
     */
    @GET("discover/movie")
    suspend fun discover(
        @Query("release_date.gte") startDate: String,
        @Query("release_date.lte") endDate: String,
        @Query("with_release_type") releaseType: String,
        @Query("sort_by") sortBy: String,
        @Query("page") page: Int
    ): Response<MovieRootDto>
}
