package com.sergio.holocron.ui.detalle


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

class DetalleViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Loading)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    private var ultimoIdCargado: Int? = null
    private var cargandoId: Int? = null

    fun cargar(id: Int) {
        if (cargandoId == id) return
        if (ultimoIdCargado == id && _uiState.value is DetalleUiState.Success) return
        ejecutarCarga(id)
    }

    fun reintentar() {
        val id = ultimoIdCargado ?: cargandoId ?: return
        ejecutarCarga(id)
    }

    private fun ejecutarCarga(id: Int) {
        cargandoId = id
        _uiState.value = DetalleUiState.Loading

        viewModelScope.launch {
            repository.obtenerDetalle(id).fold(
                onSuccess = { detalle ->
                    ultimoIdCargado = id
                    cargandoId = null
                    _uiState.value = DetalleUiState.Success(detalle)
                },
                onFailure = { throwable ->
                    ultimoIdCargado = id
                    cargandoId = null
                    _uiState.value = DetalleUiState.Error(throwable.aMensajeUsuario())
                }
            )
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                DetalleViewModel(app.container.repository)
            }
        }
    }
}