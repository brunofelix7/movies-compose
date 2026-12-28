package dev.brunofelix.movies.data.remote.mapper

import dev.brunofelix.movies.data.remote.dto.WatchProviderCatalogDto
import dev.brunofelix.movies.data.remote.dto.WatchProviderDto
import dev.brunofelix.movies.data.remote.dto.WatchProviderRegionDto
import dev.brunofelix.movies.data.remote.dto.WatchProvidersRootDto
import dev.brunofelix.movies.data.util.extension.toLogoUrl
import dev.brunofelix.movies.domain.model.WatchProvider
import dev.brunofelix.movies.domain.model.WatchProviderOffers

/**
 * Maps the offers of every region, split between [region] and the others.
 *
 * @param region ISO 3166-1 code of the user's region, e.g. `BR`.
 * @return The offers, whose [WatchProviderOffers.userRegion] is `null` when TMDB has no data
 * for [region]. Regions without any subscription, free or ads offer are left out of
 * [WatchProviderOffers.otherRegions].
 */
fun WatchProvidersRootDto?.toWatchProviderOffers(region: String): WatchProviderOffers {
    val results = this?.results.orEmpty()
    return WatchProviderOffers(
        userRegion = results[region]?.toWatchProviderList(),
        otherRegions = results
            .filterKeys { it != region }
            .values
            .map { it.toWatchProviderList() }
            .filter { it.isNotEmpty() }
    )
}

/**
 * Maps the offers of a region to [WatchProvider] domain models, most relevant first. A service
 * listed in more than one monetization group (e.g. subscription and ads) shows up once.
 *
 * @return The providers, empty when the region has offers but none of them is a subscription,
 * free or ads one.
 */
fun WatchProviderRegionDto.toWatchProviderList(): List<WatchProvider> {
    return listOfNotNull(flatrate, free, ads)
        .flatten()
        .filter { it.providerId != null }
        .distinctBy { it.providerId }
        .sortedBy { it.displayPriority ?: Int.MAX_VALUE }
        .map { it.toDomain() }
}

/**
 * Maps the services operating in a region to [WatchProvider] domain models, most relevant first.
 */
fun WatchProviderCatalogDto?.toWatchProviderList(): List<WatchProvider> {
    return this?.results.orEmpty()
        .filter { it.providerId != null }
        .sortedBy { it.displayPriority ?: Int.MAX_VALUE }
        .map { it.toDomain() }
}

/**
 * Maps a [WatchProviderDto] (API data object) to a [WatchProvider] domain model.
 *
 * @return A [WatchProvider] domain model.
 */
fun WatchProviderDto.toDomain(): WatchProvider {
    return WatchProvider(
        id = providerId ?: -1L,
        name = providerName.orEmpty(),
        logoPath = logoPath?.toLogoUrl() ?: ""
    )
}
