package dev.brunofelix.movies.domain.util.extension

import dev.brunofelix.movies.domain.model.RegionWatchProviders
import dev.brunofelix.movies.domain.model.WatchProvider
import dev.brunofelix.movies.domain.model.WatchProviderOffers

/**
 * The streaming services of the user's region, each service once.
 *
 * When TMDB has no data for that region, they are estimated: the services of [regionCatalog]
 * (the ones operating in the user's region) that offer the title in other regions, the ones
 * offering it in the most regions first. The estimate can be wrong when the title is licensed
 * to different services in each country, which is why it is flagged.
 *
 * @param regionCatalog Services operating in the user's region, `null` when unknown. Only
 * needed when [WatchProviderOffers.userRegion] is `null`.
 */
fun WatchProviderOffers.forUserRegion(regionCatalog: List<WatchProvider>?): RegionWatchProviders {
    userRegion?.let { return RegionWatchProviders(providers = it.mergeVariants()) }

    val estimated = regionCatalog.orEmpty()
        .mergeVariants()
        .map { service -> service to otherRegions.count { offers -> offers.any { it.isSameServiceAs(service) } } }
        .filter { (_, regionCount) -> regionCount > 0 }
        .sortedByDescending { (_, regionCount) -> regionCount }
        .map { (service, _) -> service }

    return if (estimated.isEmpty()) {
        RegionWatchProviders(providers = null)
    } else {
        RegionWatchProviders(providers = estimated, isEstimated = true)
    }
}
