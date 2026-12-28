package dev.brunofelix.movies.domain.use_case

import dev.brunofelix.movies.domain.model.RegionWatchProviders
import dev.brunofelix.movies.domain.model.WatchProvider
import dev.brunofelix.movies.domain.model.WatchProviderOffers
import dev.brunofelix.movies.domain.model.enums.MediaType
import dev.brunofelix.movies.domain.repository.MovieRepository
import dev.brunofelix.movies.domain.repository.TvShowRepository
import dev.brunofelix.movies.domain.util.Resource
import dev.brunofelix.movies.domain.util.exception.RemoteException
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest

class GetWatchProvidersUseCaseImplTest : DescribeSpec({

    val movieRepository = mockk<MovieRepository>()
    val tvShowRepository = mockk<TvShowRepository>()
    val useCase = GetWatchProvidersUseCaseImpl(movieRepository, tvShowRepository)

    val netflix = WatchProvider(id = 8L, name = "Netflix")
    val disney = WatchProvider(id = 337L, name = "Disney Plus")
    val catalog = listOf(netflix, disney)

    beforeTest { clearAllMocks() }

    describe("invoke") {
        it("should return the movie services of the user's region, each service once") {
            runTest {
                coEvery { movieRepository.getWatchProviders(7L) } returns Resource.Success(
                    WatchProviderOffers(userRegion = listOf(netflix, WatchProvider(id = 1796L, name = "Netflix Standard with Ads")))
                )

                useCase(7L, MediaType.MOVIE) shouldBe Resource.Success(RegionWatchProviders(providers = listOf(netflix)))
                coVerify(exactly = 0) { movieRepository.getWatchProviderCatalog() }
            }
        }

        it("should estimate the TV show services from the other regions when the user's one has no data") {
            runTest {
                coEvery { tvShowRepository.getWatchProviders(3L) } returns Resource.Success(
                    WatchProviderOffers(userRegion = null, otherRegions = listOf(listOf(disney)))
                )
                coEvery { tvShowRepository.getWatchProviderCatalog() } returns Resource.Success(catalog)

                useCase(3L, MediaType.TV_SHOW) shouldBe
                    Resource.Success(RegionWatchProviders(providers = listOf(disney), isEstimated = true))
            }
        }

        it("should be unknown when the region catalog fails") {
            runTest {
                coEvery { movieRepository.getWatchProviders(7L) } returns Resource.Success(
                    WatchProviderOffers(userRegion = null, otherRegions = listOf(listOf(disney)))
                )
                coEvery { movieRepository.getWatchProviderCatalog() } returns Resource.Error(RemoteException.NoInternet())

                useCase(7L, MediaType.MOVIE) shouldBe Resource.Success(RegionWatchProviders(providers = null))
            }
        }

        it("should return the error when the offers fail") {
            runTest {
                val error = RemoteException.ServerError()
                coEvery { tvShowRepository.getWatchProviders(3L) } returns Resource.Error(error)

                useCase(3L, MediaType.TV_SHOW) shouldBe Resource.Error(error)
            }
        }
    }
})
