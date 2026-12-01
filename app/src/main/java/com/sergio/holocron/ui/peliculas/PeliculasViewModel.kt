package com.sergio.holocron.ui.peliculas


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sergio.holocron.HolocronApp
import com.sergio.holocron.data.repository.StarWarsRepository
import com.sergio.holocron.ui.aMensajeUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PeliculasViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PeliculasUiState>(PeliculasUiState.Loading)
    val uiState: StateFlow<PeliculasUiState> = _uiState.asStateFlow()

    init {
        cargarPeliculas()
    }

    fun reintentar() {
        cargarPeliculas()
    }

    private fun cargarPeliculas() {
        viewModelScope.launch {
            _uiState.value = PeliculasUiState.Loading
            repository.obtenerPeliculas().fold(
                onSuccess = { lista ->
                    _uiState.value = PeliculasUiState.Success(lista)
                },
                onFailure = { throwable ->
                    _uiState.value = PeliculasUiState.Error(throwable.aMensajeUsuario())
                }
            )
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                PeliculasViewModel(app.container.repository)
            }
        }
    }
}