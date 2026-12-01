package com.sergio.holocron.ui.detalle


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sergio.holocron.ui.components.ErrorView
import com.sergio.holocron.ui.components.LoadingView
import com.sergio.holocron.ui.personajes.formatearTextoDesconocido

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleScreen(
    id: Int,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetalleViewModel = viewModel(factory = DetalleViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(id) {
        viewModel.cargar(id)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Detalle de personaje") },
                navigationIcon = {
                    TextButton(onClick = onVolver) {
                        Text("Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        when (val currentState = state) {
            is DetalleUiState.Loading -> {
                LoadingView(modifier = Modifier.padding(innerPadding))
            }

            is DetalleUiState.Error -> {
                ErrorView(
                    mensaje = currentState.mensaje,
                    onReintentar = viewModel::reintentar,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is DetalleUiState.Success -> {
                val detalle = currentState.detalle
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = detalle.nombre,
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Altura: ${detalle.alturaCm?.let { "$it cm" } ?: "Desconocido"}"
                            )
                            Text(
                                text = "Peso: ${detalle.masaKg?.let { "$it kg" } ?: "Desconocido"}"
                            )
                            Text(
                                text = "Año de nacimiento: ${formatearTextoDesconocido(detalle.anioNacimiento)}"
                            )
                            Text(
                                text = "Género: ${formatearTextoDesconocido(detalle.genero)}"
                            )
                            Text(
                                text = "Planeta natal: ${formatearTextoDesconocido(detalle.planetaNatal)}"
                            )
                        }
                    }

                    Text(
                        text = "Películas",
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (detalle.peliculas.isEmpty()) {
                        Text(
                            text = "Sin películas registradas",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        detalle.peliculas.forEach { tituloPelicula ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = tituloPelicula,
                                    modifier = Modifier.padding(14.dp),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}