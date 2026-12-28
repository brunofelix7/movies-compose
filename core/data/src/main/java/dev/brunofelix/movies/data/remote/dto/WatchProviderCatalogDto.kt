package dev.brunofelix.movies.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response of the `watch/providers/{movie|tv}` endpoints: the services operating in a region.
 */
@Serializable
data class WatchProviderCatalogDto(
    @SerialName("results")
    val results: List<WatchProviderDto>? = null
)
