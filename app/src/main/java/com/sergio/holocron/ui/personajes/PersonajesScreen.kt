package com.sergio.holocron.ui.personajes


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sergio.holocron.data.model.Personaje
import com.sergio.holocron.ui.components.EmptyView
import com.sergio.holocron.ui.components.ErrorView
import com.sergio.holocron.ui.components.LoadingView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonajesScreen(
    onPersonajeClick: (Int) -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PersonajesViewModel = viewModel(factory = PersonajesViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var textoBusqueda by rememberSaveable { mutableStateOf("") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Personajes") },
                navigationIcon = {
                    TextButton(onClick = onVolver) {
                        Text("Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = textoBusqueda,
                    onValueChange = { nuevoTexto ->
                        textoBusqueda = nuevoTexto
                        if (nuevoTexto.isBlank()) {
                            viewModel.buscar("")
                        }
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    label = { Text("Buscar personaje") }
                )
                Button(onClick = { viewModel.buscar(textoBusqueda) }) {
                    Text("Buscar")
                }
            }

            when (val currentState = state) {
                is PersonajesUiState.Loading -> {
                    LoadingView()
                }

                is PersonajesUiState.Error -> {
                    ErrorView(
                        mensaje = currentState.mensaje,
                        onReintentar = viewModel::reintentar
                    )
                }

                is PersonajesUiState.Empty -> {
                    EmptyView(
                        mensaje = "Ningún registro del Holocrón coincide con «${currentState.consulta}»"
                    )
                }

                is PersonajesUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = currentState.personajes,
                            key = { it.id }
                        ) { personaje ->
                            PersonajeItem(
                                personaje = personaje,
                                onClick = { onPersonajeClick(personaje.id) }
                            )
                        }

                        if (currentState.errorPaginacion != null) {
                            item(key = "error_paginacion") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = currentState.errorPaginacion,
                                        color = MaterialTheme.colorScheme.error,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(onClick = viewModel::cargarMas) {
                                        Text("Cargar más")
                                    }
                                }
                            }
                        } else if (currentState.cargandoMas) {
                            item(key = "cargando_mas") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                                }
                            }
                        } else if (currentState.hayMas) {
                            item(key = "cargar_mas_btn") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Button(onClick = viewModel::cargarMas) {
                                        Text("Cargar más")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonajeItem(
    personaje: Personaje,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = personaje.nombre,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Género: ${formatearTextoDesconocido(personaje.genero)}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

internal fun formatearTextoDesconocido(valor: String): String =
    if (valor.isBlank() || valor.equals("unknown", ignoreCase = true) || valor.equals("n/a", ignoreCase = true)) {
        "Desconocido"
    } else {
        valor
    }