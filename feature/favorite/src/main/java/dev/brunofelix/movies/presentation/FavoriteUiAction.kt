package dev.brunofelix.movies.presentation

import dev.brunofelix.movies.domain.model.Media
import dev.brunofelix.movies.presentation.model.FavoriteCategory

sealed interface FavoriteUiAction {
    data class OnCategorySelected(val category: FavoriteCategory) : FavoriteUiAction

    /** [providerId] is `null` to show the favorites of every streaming service again. */
    data class OnProviderSelected(val providerId: Long?) : FavoriteUiAction
    data class OnMediaClick(val media: Media) : FavoriteUiAction
}
