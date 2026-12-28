package dev.brunofelix.movies.domain.use_case

import dev.brunofelix.movies.domain.model.RegionWatchProviders
import dev.brunofelix.movies.domain.model.enums.MediaType
import dev.brunofelix.movies.domain.repository.MovieRepository
import dev.brunofelix.movies.domain.repository.TvShowRepository
import dev.brunofelix.movies.domain.util.Resource
import dev.brunofelix.movies.domain.util.extension.forUserRegion
import javax.inject.Inject

/**
 * Streaming services of a movie or TV show in the user's region, estimated from the other
 * regions when TMDB has no data for it. The region catalog is only fetched for an estimate; if
 * it fails, the services are simply unknown.
 */
class GetWatchProvidersUseCaseImpl @Inject constructor(
    private val movieRepository: MovieRepository,
    private val tvShowRepository: TvShowRepository
) : GetWatchProvidersUseCase {

    override suspend operator fun invoke(id: Long, type: MediaType): Resource<RegionWatchProviders> {
        val offers = when (val result = fetchOffers(id, type)) {
            is Resource.Success -> result.data
            is Resource.Error -> return result
        }
        if (offers.userRegion != null) return Resource.Success(offers.forUserRegion(regionCatalog = null))

        val catalog = when (type) {
            MediaType.MOVIE -> movieRepository.getWatchProviderCatalog()
            MediaType.TV_SHOW -> tvShowRepository.getWatchProviderCatalog()
        }
        return Resource.Success(offers.forUserRegion((catalog as? Resource.Success)?.data))
    }

    private suspend fun fetchOffers(id: Long, type: MediaType) = when (type) {
        MediaType.MOVIE -> movieRepository.getWatchProviders(id)
        MediaType.TV_SHOW -> tvShowRepository.getWatchProviders(id)
    }
}
