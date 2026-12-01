package com.sergio.holocron.ui.personajes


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

class PersonajesViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)
    val uiState: StateFlow<PersonajesUiState> = _uiState.asStateFlow()

    private var paginaActual = 1
    private var ultimaConsulta = ""
    private var falloEnBusqueda = false

    init {
        cargarPrimeraPagina()
    }

    private fun cargarPrimeraPagina() {
        viewModelScope.launch {
            _uiState.value = PersonajesUiState.Loading
            paginaActual = 1
            ultimaConsulta = ""
            falloEnBusqueda = false

            repository.obtenerPersonajes(paginaActual).fold(
                onSuccess = { pagina ->
                    _uiState.value = PersonajesUiState.Success(
                        personajes = pagina.personajes,
                        hayMas = pagina.hayMas
                    )
                },
                onFailure = { throwable ->
                    _uiState.value = PersonajesUiState.Error(throwable.aMensajeUsuario())
                }
            )
        }
    }

    fun cargarMas() {
        val estadoActual = _uiState.value as? PersonajesUiState.Success ?: return
        if (!estadoActual.hayMas || estadoActual.cargandoMas || ultimaConsulta.isNotBlank()) return

        val siguientePagina = paginaActual + 1
        _uiState.value = estadoActual.copy(cargandoMas = true, errorPaginacion = null)

        viewModelScope.launch {
            repository.obtenerPersonajes(siguientePagina).fold(
                onSuccess = { pagina ->
                    paginaActual = siguientePagina
                    val actual = _uiState.value as? PersonajesUiState.Success ?: return@fold
                    _uiState.value = actual.copy(
                        personajes = actual.personajes + pagina.personajes,
                        hayMas = pagina.hayMas,
                        cargandoMas = false,
                        errorPaginacion = null
                    )
                },
                onFailure = { throwable ->
                    val actual = _uiState.value as? PersonajesUiState.Success ?: return@fold
                    _uiState.value = actual.copy(
                        cargandoMas = false,
                        errorPaginacion = throwable.aMensajeUsuario()
                    )
                }
            )
        }
    }

    fun buscar(texto: String) {
        val consultaLimpia = texto.trim()
        ultimaConsulta = consultaLimpia

        if (consultaLimpia.isBlank()) {
            cargarPrimeraPagina()
            return
        }

        falloEnBusqueda = true
        _uiState.value = PersonajesUiState.Loading

        viewModelScope.launch {
            repository.buscarPersonajes(consultaLimpia).fold(
                onSuccess = { lista ->
                    _uiState.value = if (lista.isEmpty()) {
                        PersonajesUiState.Empty(consulta = consultaLimpia)
                    } else {
                        PersonajesUiState.Success(
                            personajes = lista,
                            hayMas = false,
                            cargandoMas = false,
                            errorPaginacion = null
                        )
                    }
                },
                onFailure = { throwable ->
                    _uiState.value = PersonajesUiState.Error(throwable.aMensajeUsuario())
                }
            )
        }
    }

    fun reintentar() {
        if (falloEnBusqueda && ultimaConsulta.isNotBlank()) {
            buscar(ultimaConsulta)
        } else {
            cargarPrimeraPagina()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                PersonajesViewModel(app.container.repository)
            }
        }
    }
}