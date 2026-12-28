package dev.brunofelix.movies.presentation

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.brunofelix.movies.designsystem.components.LOADING_STATE_TEST_TAG
import dev.brunofelix.movies.designsystem.theme.PMovieTheme
import dev.brunofelix.movies.domain.model.Media
import dev.brunofelix.movies.domain.model.WatchProvider
import dev.brunofelix.movies.domain.model.enums.MediaType
import dev.brunofelix.movies.feature.favorite.R
import dev.brunofelix.movies.presentation.components.FavoriteGrid
import dev.brunofelix.movies.presentation.components.WatchProviderSelector
import dev.brunofelix.movies.presentation.model.FavoriteCategory
import dev.brunofelix.movies.presentation.util.UiState
import dev.brunofelix.movies.presentation.util.UiText
import io.kotest.matchers.shouldBe
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import dev.brunofelix.movies.core.presentation.R as PresentationR

private val dune = Media(id = 1L, title = "Dune", type = MediaType.MOVIE)
private val alien = Media(id = 2L, title = "Alien", type = MediaType.MOVIE)

private val netflix = WatchProvider(id = 8L, name = "Netflix")
private val prime = WatchProvider(id = 119L, name = "Prime Video")

@RunWith(AndroidJUnit4::class)
class FavoriteScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun shouldRenderTheSpinnerWhenStateIsLoading() {
        composeTestRule.setContent {
            PMovieTheme { FavoriteScreen(uiState = FavoriteUiState(medias = UiState.Loading), onAction = {}) }
        }

        composeTestRule.onNodeWithTag(LOADING_STATE_TEST_TAG).assertIsDisplayed()
    }

    @Test
    fun shouldRenderTheFavoritesAsPostersWhenStateIsSuccess() {
        composeTestRule.setContent {
            PMovieTheme {
                FavoriteScreen(uiState = FavoriteUiState(medias = UiState.Success(listOf(dune, alien))), onAction = {})
            }
        }

        composeTestRule.onNodeWithText(context.getString(PresentationR.string.movies)).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Dune").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Alien").assertIsDisplayed()
    }

    @Test
    fun shouldRenderTheEmptyMessageWhenStateIsEmpty() {
        composeTestRule.setContent {
            PMovieTheme { FavoriteScreen(uiState = FavoriteUiState(medias = UiState.Empty), onAction = {}) }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.favorites_empty)).assertIsDisplayed()
    }

    @Test
    fun shouldRenderTheErrorWhenStateIsError() {
        composeTestRule.setContent {
            PMovieTheme {
                FavoriteScreen(
                    uiState = FavoriteUiState(medias = UiState.Error(UiText.DynamicString("Could not read"))),
                    onAction = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Could not read").assertIsDisplayed()
    }

    @Test
    fun shouldTriggerCategoryAndMediaClickActions() {
        val actions = mutableListOf<FavoriteUiAction>()
        composeTestRule.setContent {
            PMovieTheme {
                FavoriteScreen(
                    uiState = FavoriteUiState(medias = UiState.Success(listOf(dune))),
                    onAction = { actions += it }
                )
            }
        }

        composeTestRule.onNodeWithText(context.getString(PresentationR.string.tv_shows)).performClick()
        composeTestRule.onNodeWithContentDescription("Dune").performClick()

        actions shouldBe listOf(
            FavoriteUiAction.OnCategorySelected(FavoriteCategory.TV_SHOWS),
            FavoriteUiAction.OnMediaClick(dune)
        )
    }

    @Test
    fun shouldNotRemoveAFavoriteBySwiping() {
        val actions = mutableListOf<FavoriteUiAction>()
        composeTestRule.setContent {
            PMovieTheme {
                FavoriteScreen(
                    uiState = FavoriteUiState(medias = UiState.Success(listOf(dune))),
                    onAction = { actions += it }
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Dune").performTouchInput { swipeLeft() }
        composeTestRule.waitForIdle()

        actions shouldBe emptyList()
    }

    @Test
    fun shouldHideTheStreamingFilterWithoutProviders() {
        composeTestRule.setContent {
            PMovieTheme {
                FavoriteScreen(uiState = FavoriteUiState(medias = UiState.Success(listOf(dune))), onAction = {})
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.favorites_all_providers)).assertDoesNotExist()
    }

    @Test
    fun shouldTriggerProviderActionsFromTheStreamingFilter() {
        val actions = mutableListOf<FavoriteUiAction>()
        composeTestRule.setContent {
            PMovieTheme {
                FavoriteScreen(
                    uiState = FavoriteUiState(
                        providers = listOf(netflix, prime),
                        selectedProviderId = netflix.id,
                        medias = UiState.Success(listOf(dune))
                    ),
                    onAction = { actions += it }
                )
            }
        }

        composeTestRule.onNodeWithText("Prime Video").performClick()
        composeTestRule.onNodeWithText("Netflix").performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.favorites_all_providers)).performClick()

        actions shouldBe listOf(
            FavoriteUiAction.OnProviderSelected(prime.id),
            FavoriteUiAction.OnProviderSelected(null),
            FavoriteUiAction.OnProviderSelected(null)
        )
    }
}

@RunWith(AndroidJUnit4::class)
class FavoriteGridTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun shouldRenderEveryPosterAndReportTheClickedMedia() {
        val clicked = mutableListOf<Media>()
        composeTestRule.setContent {
            PMovieTheme { FavoriteGrid(medias = listOf(dune, alien), onMediaClick = { clicked += it }) }
        }

        composeTestRule.onNodeWithContentDescription("Dune").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Alien").performClick()

        clicked shouldBe listOf(alien)
    }
}

@RunWith(AndroidJUnit4::class)
class WatchProviderSelectorTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun shouldRenderTheAllChipAndEveryProvider() {
        composeTestRule.setContent {
            PMovieTheme { WatchProviderSelector(providers = listOf(netflix, prime), selectedProviderId = null) }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.favorites_all_providers)).assertIsDisplayed()
        composeTestRule.onNodeWithText("Netflix").assertIsDisplayed()
        composeTestRule.onNodeWithText("Prime Video").assertIsDisplayed()
    }

    @Test
    fun shouldSelectAProviderAndClearItWhenTappedAgain() {
        val selections = mutableListOf<Long?>()
        composeTestRule.setContent {
            PMovieTheme {
                WatchProviderSelector(
                    providers = listOf(netflix, prime),
                    selectedProviderId = prime.id,
                    onProviderSelected = { selections += it }
                )
            }
        }

        composeTestRule.onNodeWithText("Netflix").performClick()
        composeTestRule.onNodeWithText("Prime Video").performClick()

        selections shouldBe listOf(netflix.id, null)
    }
}
