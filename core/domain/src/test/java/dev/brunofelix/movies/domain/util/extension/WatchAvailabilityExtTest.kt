package dev.brunofelix.movies.domain.util.extension

import dev.brunofelix.movies.domain.model.Movie
import dev.brunofelix.movies.domain.model.RegionWatchProviders
import dev.brunofelix.movies.domain.model.WatchAvailability
import dev.brunofelix.movies.domain.model.WatchProvider
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import java.time.LocalDate

class WatchAvailabilityExtTest : DescribeSpec({

    val today = LocalDate.of(2026, 10, 9)
    val providers = listOf(WatchProvider(id = 8L, name = "Netflix"))
    val streaming = RegionWatchProviders(providers = providers)
    val estimated = RegionWatchProviders(providers = providers, isEstimated = true)
    val none = RegionWatchProviders(providers = emptyList())
    val unknown = RegionWatchProviders(providers = null)

    describe("RegionWatchProviders.toWatchAvailability") {
        it("should be Streaming when there are providers") {
            streaming.toWatchAvailability() shouldBe WatchAvailability.Streaming(providers)
        }

        it("should be an estimated Streaming when the providers were estimated") {
            estimated.toWatchAvailability() shouldBe WatchAvailability.Streaming(providers, isEstimated = true)
        }

        it("should be Unavailable when there are no providers") {
            none.toWatchAvailability() shouldBe WatchAvailability.Unavailable
        }

        it("should be Unknown when the region has no streaming data and no estimate") {
            unknown.toWatchAvailability() shouldBe WatchAvailability.Unknown
        }
    }

    describe("Movie.toWatchAvailability") {
        it("should be Streaming when the region lists providers, even for a recent premiere") {
            Movie(releaseDate = "2026-10-01").toWatchAvailability(streaming, today) shouldBe
                WatchAvailability.Streaming(providers)
        }

        it("should be InTheaters when it premiered today") {
            Movie(releaseDate = "2026-10-09").toWatchAvailability(none, today) shouldBe WatchAvailability.InTheaters
        }

        it("should be InTheaters on the last day of the theatrical window") {
            Movie(releaseDate = "2026-08-25").toWatchAvailability(none, today) shouldBe WatchAvailability.InTheaters
        }

        it("should prefer InTheaters over an estimate from other regions after a recent premiere") {
            Movie(releaseDate = "2026-10-01").toWatchAvailability(estimated, today) shouldBe
                WatchAvailability.InTheaters
        }

        it("should be InTheaters after a recent premiere even when the region has no streaming data") {
            Movie(releaseDate = "2026-10-01").toWatchAvailability(unknown, today) shouldBe WatchAvailability.InTheaters
        }

        it("should keep the estimate once the theatrical window is over") {
            Movie(releaseDate = "2020-01-01").toWatchAvailability(estimated, today) shouldBe
                WatchAvailability.Streaming(providers, isEstimated = true)
        }

        it("should be Unavailable once the theatrical window is over") {
            Movie(releaseDate = "2026-08-24").toWatchAvailability(none, today) shouldBe WatchAvailability.Unavailable
        }

        it("should be Unavailable before the premiere") {
            Movie(releaseDate = "2026-10-10").toWatchAvailability(none, today) shouldBe WatchAvailability.Unavailable
        }

        it("should be Unknown when the region has no streaming data and it is not in theaters") {
            Movie(releaseDate = "2020-01-01").toWatchAvailability(unknown, today) shouldBe WatchAvailability.Unknown
            Movie(releaseDate = "").toWatchAvailability(unknown, today) shouldBe WatchAvailability.Unknown
        }

        it("should be Unavailable when the release date is missing or malformed") {
            Movie(releaseDate = "").toWatchAvailability(none, today) shouldBe WatchAvailability.Unavailable
            Movie(releaseDate = "10/09/2026").toWatchAvailability(none, today) shouldBe WatchAvailability.Unavailable
        }
    }
})
