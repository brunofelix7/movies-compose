package dev.brunofelix.movies.data.remote.mapper

import dev.brunofelix.movies.core.data.BuildConfig
import dev.brunofelix.movies.data.remote.dto.WatchProviderCatalogDto
import dev.brunofelix.movies.data.remote.dto.WatchProviderDto
import dev.brunofelix.movies.data.remote.dto.WatchProviderRegionDto
import dev.brunofelix.movies.data.remote.dto.WatchProvidersRootDto
import dev.brunofelix.movies.data.test_util.DtoFactory
import dev.brunofelix.movies.domain.model.WatchProvider
import dev.brunofelix.movies.domain.model.WatchProviderOffers
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

class WatchProviderDtoMapperTest : DescribeSpec({

    describe("WatchProviderDto.toDomain") {
        it("should map the fields and build the logo URL") {
            DtoFactory.watchProviderDto(id = 8L).toDomain() shouldBe WatchProvider(
                id = 8L,
                name = "Provider 8",
                logoPath = "${BuildConfig.BASE_URL_IMAGE}/logo8.jpg"
            )
        }

        it("should fall back to defaults when the fields are missing") {
            WatchProviderDto().toDomain() shouldBe WatchProvider(id = -1L)
        }
    }

    describe("WatchProviderRegionDto.toWatchProviderList") {
        it("should merge the subscription, free and ads offers sorted by display priority") {
            WatchProviderRegionDto(
                flatrate = listOf(DtoFactory.watchProviderDto(id = 1L, priority = 3)),
                free = listOf(DtoFactory.watchProviderDto(id = 2L, priority = null)),
                ads = listOf(DtoFactory.watchProviderDto(id = 3L, priority = 1))
            ).toWatchProviderList().map { it.id } shouldBe listOf(3L, 1L, 2L)
        }

        it("should list a provider once when it is in more than one group") {
            val provider = DtoFactory.watchProviderDto(id = 8L)

            WatchProviderRegionDto(flatrate = listOf(provider), ads = listOf(provider))
                .toWatchProviderList().map { it.id } shouldBe listOf(8L)
        }

        it("should drop providers without an ID") {
            WatchProviderRegionDto(flatrate = listOf(WatchProviderDto(providerName = "?")))
                .toWatchProviderList().shouldBeEmpty()
        }

        it("should be empty when the region only has rent or buy offers") {
            WatchProviderRegionDto(link = "link").toWatchProviderList().shouldBeEmpty()
        }
    }

    describe("WatchProvidersRootDto.toWatchProviderOffers") {
        it("should split the user's region from the other ones") {
            val root = WatchProvidersRootDto(
                results = mapOf(
                    "BR" to WatchProviderRegionDto(flatrate = listOf(DtoFactory.watchProviderDto(id = 8L))),
                    "US" to WatchProviderRegionDto(flatrate = listOf(DtoFactory.watchProviderDto(id = 9L))),
                    "DE" to WatchProviderRegionDto(flatrate = listOf(DtoFactory.watchProviderDto(id = 10L)))
                )
            )

            val offers = root.toWatchProviderOffers("BR")

            offers.userRegion?.map { it.id } shouldBe listOf(8L)
            offers.otherRegions.map { region -> region.map { it.id } } shouldBe listOf(listOf(9L), listOf(10L))
        }

        it("should have no user's region when TMDB has no data for it") {
            val root = WatchProvidersRootDto(
                results = mapOf("US" to WatchProviderRegionDto(flatrate = listOf(DtoFactory.watchProviderDto(id = 9L))))
            )

            root.toWatchProviderOffers("BR").userRegion.shouldBeNull()
        }

        it("should leave out the other regions without streaming offers") {
            val root = WatchProvidersRootDto(results = mapOf("US" to WatchProviderRegionDto(link = "link")))

            root.toWatchProviderOffers("BR").otherRegions.shouldBeEmpty()
        }

        it("should be empty when there are no results") {
            WatchProvidersRootDto().toWatchProviderOffers("BR") shouldBe WatchProviderOffers()
            (null as WatchProvidersRootDto?).toWatchProviderOffers("BR") shouldBe WatchProviderOffers()
        }
    }

    describe("WatchProviderCatalogDto.toWatchProviderList") {
        it("should map the services sorted by display priority, without the ones lacking an ID") {
            WatchProviderCatalogDto(
                results = listOf(
                    DtoFactory.watchProviderDto(id = 1L, priority = 5),
                    WatchProviderDto(providerName = "?"),
                    DtoFactory.watchProviderDto(id = 2L, priority = 1)
                )
            ).toWatchProviderList().map { it.id } shouldBe listOf(2L, 1L)
        }

        it("should be empty when there are no results") {
            WatchProviderCatalogDto().toWatchProviderList().shouldBeEmpty()
            (null as WatchProviderCatalogDto?).toWatchProviderList().shouldBeEmpty()
        }
    }
})
