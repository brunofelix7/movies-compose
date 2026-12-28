package dev.brunofelix.movies.domain.use_case

import dev.brunofelix.movies.domain.model.Media
import dev.brunofelix.movies.domain.model.RegionWatchProviders
import dev.brunofelix.movies.domain.model.WatchProvider
import dev.brunofelix.movies.domain.model.enums.MediaType
import dev.brunofelix.movies.domain.repository.MediaRepository
import dev.brunofelix.movies.domain.util.Resource
import dev.brunofelix.movies.domain.util.exception.LocalException
import dev.brunofelix.movies.domain.util.exception.RemoteException
import io.kotest.core.spec.style.DescribeSpec
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest

class SyncFavoriteWatchProvidersUseCaseImplTest : DescribeSpec({

    val mediaRepository = mockk<MediaRepository>()
    val getWatchProvidersUseCase = mockk<GetWatchProvidersUseCase>()
    val useCase = SyncFavoriteWatchProvidersUseCaseImpl(mediaRepository, getWatchProvidersUseCase)

    val netflix = listOf(WatchProvider(id = 8L, name = "Netflix"))
    val disney = listOf(WatchProvider(id = 337L, name = "Disney Plus"))
    val pendingMovie = Media(id = 1L, type = MediaType.MOVIE)
    val pendingTvShow = Media(id = 2L, type = MediaType.TV_SHOW)
    val syncedMovie = Media(id = 3L, type = MediaType.MOVIE, watchProviders = emptyList())

    beforeTest {
        clearAllMocks()
        coEvery { mediaRepository.updateWatchProviders(any(), any()) } returns Resource.Success(Unit)
    }

    describe("invoke") {
        it("should store the streaming services of every favorite that has none yet") {
            runTest {
                every { mediaRepository.getFavoriteMedias() } returns flowOf(listOf(pendingMovie, pendingTvShow))
                coEvery { getWatchProvidersUseCase(1L, MediaType.MOVIE) } returns
                    Resource.Success(RegionWatchProviders(netflix))
                coEvery { getWatchProvidersUseCase(2L, MediaType.TV_SHOW) } returns
                    Resource.Success(RegionWatchProviders(disney, isEstimated = true))

                useCase()

                coVerify(exactly = 1) { mediaRepository.updateWatchProviders(1L, netflix) }
                coVerify(exactly = 1) { mediaRepository.updateWatchProviders(2L, disney) }
            }
        }

        it("should store no providers when they are unknown, so they are not fetched again") {
            runTest {
                every { mediaRepository.getFavoriteMedias() } returns flowOf(listOf(pendingTvShow))
                coEvery { getWatchProvidersUseCase(2L, MediaType.TV_SHOW) } returns
                    Resource.Success(RegionWatchProviders(providers = null))

                useCase()

                coVerify(exactly = 1) { mediaRepository.updateWatchProviders(2L, emptyList()) }
            }
        }

        it("should skip the favorites whose streaming services were already fetched") {
            runTest {
                every { mediaRepository.getFavoriteMedias() } returns flowOf(listOf(syncedMovie))

                useCase()

                coVerify(exactly = 0) { getWatchProvidersUseCase(any(), any()) }
                coVerify(exactly = 0) { mediaRepository.updateWatchProviders(any(), any()) }
            }
        }

        it("should leave a favorite pending when its request fails") {
            runTest {
                every { mediaRepository.getFavoriteMedias() } returns flowOf(listOf(pendingMovie, pendingTvShow))
                coEvery { getWatchProvidersUseCase(1L, MediaType.MOVIE) } returns
                    Resource.Error(RemoteException.NoInternet())
                coEvery { getWatchProvidersUseCase(2L, MediaType.TV_SHOW) } returns
                    Resource.Success(RegionWatchProviders(disney))

                useCase()

                coVerify(exactly = 0) { mediaRepository.updateWatchProviders(1L, any()) }
                coVerify(exactly = 1) { mediaRepository.updateWatchProviders(2L, disney) }
            }
        }

        it("should do nothing when the favorites cannot be read") {
            runTest {
                every { mediaRepository.getFavoriteMedias() } returns flow { throw LocalException.DatabaseError() }

                useCase()

                coVerify(exactly = 0) { mediaRepository.updateWatchProviders(any(), any()) }
            }
        }
    }
})
