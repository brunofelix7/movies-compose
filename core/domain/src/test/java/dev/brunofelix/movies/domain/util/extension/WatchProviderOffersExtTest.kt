package dev.brunofelix.movies.domain.util.extension

import dev.brunofelix.movies.domain.model.RegionWatchProviders
import dev.brunofelix.movies.domain.model.WatchProvider
import dev.brunofelix.movies.domain.model.WatchProviderOffers
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe

class WatchProviderOffersExtTest : DescribeSpec({

    val disney = WatchProvider(id = 337L, name = "Disney Plus")
    val netflix = WatchProvider(id = 8L, name = "Netflix")
    val max = WatchProvider(id = 1899L, name = "HBO Max")
    val hulu = WatchProvider(id = 15L, name = "Hulu")
    val timvision = WatchProvider(id = 109L, name = "Timvision")
    val brazilCatalog = listOf(netflix, WatchProvider(id = 1796L, name = "Netflix Standard with Ads"), disney, max)

    describe("forUserRegion") {
        it("should use the services of the user's region when TMDB has data for it") {
            val offers = WatchProviderOffers(
                userRegion = listOf(netflix, WatchProvider(id = 1796L, name = "Netflix Standard with Ads")),
                otherRegions = listOf(listOf(disney))
            )

            offers.forUserRegion(brazilCatalog) shouldBe RegionWatchProviders(providers = listOf(netflix))
        }

        it("should keep a region that lists no streaming service as none, without estimating") {
            WatchProviderOffers(userRegion = emptyList(), otherRegions = listOf(listOf(disney)))
                .forUserRegion(brazilCatalog) shouldBe RegionWatchProviders(providers = emptyList())
        }

        it("should estimate from the other regions the services that operate in the user's region") {
            val ahsoka = WatchProviderOffers(
                userRegion = null,
                otherRegions = listOf(listOf(disney), listOf(timvision), listOf(disney, hulu))
            )

            ahsoka.forUserRegion(brazilCatalog) shouldBe
                RegionWatchProviders(providers = listOf(disney), isEstimated = true)
        }

        it("should order the estimate by the number of regions offering each service") {
            val offers = WatchProviderOffers(
                otherRegions = listOf(listOf(max), listOf(disney, max), listOf(WatchProvider(id = 1825L, name = "HBO Max Amazon Channel")))
            )

            offers.forUserRegion(brazilCatalog) shouldBe
                RegionWatchProviders(providers = listOf(max, disney), isEstimated = true)
        }

        it("should be unknown when no service of the other regions operates in the user's region") {
            WatchProviderOffers(otherRegions = listOf(listOf(hulu), listOf(timvision)))
                .forUserRegion(brazilCatalog) shouldBe RegionWatchProviders(providers = null)
        }

        it("should be unknown when the region catalog is not available") {
            WatchProviderOffers(otherRegions = listOf(listOf(disney)))
                .forUserRegion(regionCatalog = null) shouldBe RegionWatchProviders(providers = null)
        }

        it("should be unknown when TMDB has no data for any region") {
            WatchProviderOffers().forUserRegion(brazilCatalog) shouldBe RegionWatchProviders(providers = null)
        }
    }
})
