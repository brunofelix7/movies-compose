package dev.brunofelix.movies.presentation

import dev.brunofelix.movies.domain.model.Media

sealed interface FavoriteUiEvent {
    data class NavigateToDetails(val media: Media) : FavoriteUiEvent
}
