package dev.brunofelix.movies.domain.use_case

import dev.brunofelix.movies.domain.model.RegionWatchProviders
import dev.brunofelix.movies.domain.model.enums.MediaType
import dev.brunofelix.movies.domain.util.Resource

fun interface GetWatchProvidersUseCase {
    suspend operator fun invoke(id: Long, type: MediaType): Resource<RegionWatchProviders>
}
