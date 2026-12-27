package com.deividapps.hailgames.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.deividapps.hailgames.data.HailRepository
import com.deividapps.hailgames.data.RefreshResult
import com.deividapps.hailgames.data.Season
import com.deividapps.hailgames.data.SeasonPreference
import com.deividapps.hailgames.data.Seasons
import java.time.LocalDate
import com.deividapps.hailgames.data.SettingsRepository
import com.deividapps.hailgames.data.ThemeMode
import com.deividapps.hailgames.data.model.CatalogGame
import com.deividapps.hailgames.data.model.Post
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ContentState {
    data object Loading : ContentState
    data class Ready(val posts: List<Post>, val games: List<CatalogGame>) : ContentState
    data class Error(val message: String) : ContentState
}

class HailViewModel(
    private val repository: HailRepository,
    private val settings: SettingsRepository,
) : ViewModel() {

    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _loadError = MutableStateFlow<String?>(null)

    val content: StateFlow<ContentState> = combine(
        repository.posts,
        repository.games,
        _loadError,
    ) { posts, games, error ->
        when {
            error != null && posts.isEmpty() && games.isEmpty() ->
                ContentState.Error(error)
            posts.isEmpty() && games.isEmpty() -> ContentState.Loading
            else -> ContentState.Ready(posts, games)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ContentState.Loading)

    val themeMode: StateFlow<ThemeMode> = settings.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.SYSTEM)

    init {
        viewModelScope.launch {
            try {
                repository.ensureSeeded()
            } catch (e: Exception) {
                _loadError.value =
                    "Não consegui carregar o conteúdo embutido (${e.message ?: "erro"})."
            }
            // Atualizacao silenciosa na abertura: se falhar, o cache/seed
            // continua na tela e nada e anunciado (pull-to-refresh avisa).
            refresh(silent = true)
        }
    }

    /** Retry da tela de erro: tenta o seed embutido de novo E a rede,
     *  nao so a rede (se o seed falhou na abertura, refresh sozinho
     *  nunca sairia do erro). */
    fun retry() {
        viewModelScope.launch {
            try {
                repository.ensureSeeded()
                _loadError.value = null
            } catch (e: Exception) {
                _loadError.value =
                    "Não consegui carregar o conteúdo embutido (${e.message ?: "erro"})."
            }
            refresh()
        }
    }

    fun refresh(silent: Boolean = false) {
        if (_refreshing.value) return
        viewModelScope.launch {
            _refreshing.value = true
            try {
                when (val result = repository.refresh()) {
                    is RefreshResult.Updated ->
                        if (!silent) {
                            _message.value =
                                "Atualizado: ${result.posts} artigos e ${result.games} jogos."
                        }
                    RefreshResult.NotConfigured ->
                        if (!silent) {
                            _message.value =
                                "Servidor ainda não configurado; mostrando o conteúdo embutido."
                        }
                    is RefreshResult.Failed ->
                        if (!silent) _message.value = result.message
                }
            } finally {
                _refreshing.value = false
            }
        }
    }

    val seasonPreference: StateFlow<SeasonPreference> = settings.seasonPreference
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SeasonPreference.AUTO)

    /** Estacao a desenhar agora (null = desligado). Recalcula a cada
     *  mudanca de preferencia; a data e lida na hora da emissao. */
    val effectiveSeason: StateFlow<Season?> = seasonPreference
        .map { Seasons.resolve(it, LocalDate.now()) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            Seasons.resolve(SeasonPreference.AUTO, LocalDate.now()),
        )

    fun setSeasonPreference(preference: SeasonPreference) {
        viewModelScope.launch { settings.setSeasonPreference(preference) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settings.setThemeMode(mode) }
    }

    fun consumeMessage() {
        _message.value = null
    }

    companion object {
        fun factory(
            repository: HailRepository,
            settings: SettingsRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                HailViewModel(repository, settings) as T
        }
    }
}
