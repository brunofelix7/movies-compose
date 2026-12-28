package dev.brunofelix.movies.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.brunofelix.movies.domain.model.Media
import dev.brunofelix.movies.domain.model.WatchProvider
import dev.brunofelix.movies.domain.use_case.GetFavoriteMediasUseCase
import dev.brunofelix.movies.domain.use_case.SyncFavoriteWatchProvidersUseCase
import dev.brunofelix.movies.domain.util.extension.isSameServiceAs
import dev.brunofelix.movies.domain.util.extension.mergeVariants
import dev.brunofelix.movies.presentation.model.FavoriteCategory
import dev.brunofelix.movies.presentation.util.UiState
import dev.brunofelix.movies.presentation.util.extension.toUiText
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val STOP_TIMEOUT_MILLIS = 5_000L

@HiltViewModel
class FavoriteViewModel @Inject constructor(
    getFavoriteMediasUseCase: GetFavoriteMediasUseCase,
    syncFavoriteWatchProvidersUseCase: SyncFavoriteWatchProvidersUseCase
) : ViewModel() {

    private val selectedCategory = MutableStateFlow(FavoriteCategory.MOVIES)
    private val selectedProviderId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<FavoriteUiState> = combine(
        getFavoriteMediasUseCase(),
        selectedCategory,
        selectedProviderId
    ) { medias, category, providerId ->
        val inCategory = medias.filter { it.type == category.mediaType }
        val providers = inCategory.watchProvidersByPopularity()
        // A service that no longer offers any favorite of this category can't stay selected.
        val selected = providers.find { it.id == providerId }
        val filtered = if (selected == null) inCategory else inCategory.filter { it.isOfferedBy(selected) }
        FavoriteUiState(
            selectedCategory = category,
            providers = providers,
            selectedProviderId = selected?.id,
            medias = if (filtered.isEmpty()) UiState.Empty else UiState.Success(filtered)
        )
    }
        .onStart { emit(FavoriteUiState(selectedCategory = selectedCategory.value, medias = UiState.Loading)) }
        .catch { emit(FavoriteUiState(selectedCategory = selectedCategory.value, medias = UiState.Error(it.toUiText()))) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = FavoriteUiState()
        )

    private val _uiEvent = Channel<FavoriteUiEvent>()
    val uiEvent: Flow<FavoriteUiEvent> = _uiEvent.receiveAsFlow()

    init {
        viewModelScope.launch { syncFavoriteWatchProvidersUseCase() }
    }

    fun onAction(action: FavoriteUiAction) {
        when (action) {
            is FavoriteUiAction.OnCategorySelected -> selectedCategory.value = action.category
            is FavoriteUiAction.OnProviderSelected -> selectedProviderId.value = action.providerId
            is FavoriteUiAction.OnMediaClick -> viewModelScope.launch {
                _uiEvent.send(FavoriteUiEvent.NavigateToDetails(action.media))
            }
        }
    }
}

/**
 * Every streaming service offering at least one of these medias, once per service even when
 * the medias list it through different stores or plans, the ones offering the most first and
 * then by name.
 */
private fun List<Media>.watchProvidersByPopularity(): List<WatchProvider> {
    return flatMap { it.watchProviders.orEmpty() }
        .mergeVariants()
        .sortedWith(
            compareByDescending<WatchProvider> { service -> count { it.isOfferedBy(service) } }
                .thenBy { it.name }
        )
}

private fun Media.isOfferedBy(service: WatchProvider): Boolean {
    return watchProviders.orEmpty().any { it.isSameServiceAs(service) }
}
