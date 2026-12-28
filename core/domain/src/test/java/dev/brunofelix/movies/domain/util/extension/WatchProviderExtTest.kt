package dev.brunofelix.movies.domain.util.extension

import dev.brunofelix.movies.domain.model.WatchProvider
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe

class WatchProviderExtTest : DescribeSpec({

    fun provider(name: String, id: Long = name.hashCode().toLong()) =
        WatchProvider(id = id, name = name, logoPath = "logo-$name")

    describe("serviceName") {
        it("should drop the store a service is resold through") {
            provider("Apple TV Amazon Channel").serviceName() shouldBe "Apple TV"
            provider("Paramount Plus Apple TV Channel").serviceName() shouldBe "Paramount Plus"
            provider("AMC+ Roku Premium Channel").serviceName() shouldBe "AMC+"
            provider("Crunchyroll Amazon Channel").serviceName() shouldBe "Crunchyroll"
        }

        it("should drop the plan of a service") {
            provider("Netflix Standard with Ads").serviceName() shouldBe "Netflix"
            provider("Netflix basic with Ads").serviceName() shouldBe "Netflix"
            provider("Amazon Prime Video with Ads").serviceName() shouldBe "Amazon Prime Video"
            provider("Paramount+ with Showtime").serviceName() shouldBe "Paramount+"
            provider("Peacock Premium Plus").serviceName() shouldBe "Peacock"
            provider("Paramount Plus Essential").serviceName() shouldBe "Paramount Plus"
            provider("Netflix Kids").serviceName() shouldBe "Netflix"
            provider("Hulu (No Ads)").serviceName() shouldBe "Hulu"
        }

        it("should drop a store and a plan together") {
            provider("Paramount+ with Showtime Amazon Channel").serviceName() shouldBe "Paramount+"
        }

        it("should keep the name of a plain service") {
            provider("Netflix").serviceName() shouldBe "Netflix"
            provider("HBO Max").serviceName() shouldBe "HBO Max"
            provider("Apple TV").serviceName() shouldBe "Apple TV"
        }
    }

    describe("isSameServiceAs") {
        it("should match the variants of a service") {
            provider("Apple TV").isSameServiceAs(provider("Apple TV Amazon Channel")) shouldBe true
            provider("Netflix").isSameServiceAs(provider("Netflix Standard with Ads")) shouldBe true
        }

        it("should ignore case, spacing and Plus written as +") {
            provider("Paramount Plus").isSameServiceAs(provider("Paramount+ Amazon Channel")) shouldBe true
            provider("Disney Plus").isSameServiceAs(provider("Disney+")) shouldBe true
            provider("Apple TV Plus").isSameServiceAs(provider("Apple TV")) shouldBe true
        }

        it("should not match different services") {
            provider("Max").isSameServiceAs(provider("HBO Max")) shouldBe false
            provider("Netflix").isSameServiceAs(provider("Amazon Prime Video")) shouldBe false
        }
    }

    describe("mergeVariants") {
        it("should keep the main provider of a service listed with its variants") {
            val appleTv = provider("Apple TV", id = 350L)
            val netflix = provider("Netflix", id = 8L)

            listOf(
                provider("Apple TV Amazon Channel", id = 2243L),
                netflix,
                appleTv,
                provider("Netflix Standard with Ads", id = 1796L)
            ).mergeVariants() shouldBe listOf(appleTv, netflix)
        }

        it("should rename a variant listed without its main provider") {
            val channel = provider("Apple TV Amazon Channel", id = 2243L)

            listOf(channel).mergeVariants() shouldBe listOf(channel.copy(name = "Apple TV"))
        }

        it("should keep different services apart and in order") {
            val providers = listOf(provider("Max"), provider("Netflix"), provider("Amazon Prime Video"))

            providers.mergeVariants() shouldBe providers
        }

        it("should keep an empty list empty") {
            emptyList<WatchProvider>().mergeVariants() shouldBe emptyList()
        }
    }
})
