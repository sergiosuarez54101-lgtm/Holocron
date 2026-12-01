package com.sergio.holocron.data.repository

import android.util.Log
import com.sergio.holocron.data.mapper.idDesdeUrl
import com.sergio.holocron.data.mapper.toDetalle
import com.sergio.holocron.data.mapper.toPaginaPersonajes
import com.sergio.holocron.data.mapper.toPelicula
import com.sergio.holocron.data.mapper.toPersonaje
import com.sergio.holocron.data.model.DetallePersonaje
import com.sergio.holocron.data.model.PaginaPersonajes
import com.sergio.holocron.data.model.Pelicula
import com.sergio.holocron.data.model.Personaje
import com.sergio.holocron.data.remote.StarWarsApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class StarWarsRepository(private val api: StarWarsApiService) {

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Holocron", "Fallo de red: ${e::class.simpleName}", e)
            Result.failure(e)
        }

    suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes> = safeCall {
        Log.d("Holocron", "GET people/?page=$pagina")
        api.getPersonajes(pagina).toPaginaPersonajes()
    }

    suspend fun buscarPersonajes(texto: String): Result<List<Personaje>> = safeCall {
        Log.d("Holocron", "GET people/?search=$texto")
        api.buscarPersonajes(texto).results.map { it.toPersonaje() }
    }

    suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje> = safeCall {
        val inicio = System.currentTimeMillis()
        val dto = api.getPersonaje(id)
        coroutineScope {
            val planeta = async { api.getPlaneta(dto.homeworld.idDesdeUrl()) }
            val peliculas = dto.films.map { url -> async { api.getPelicula(url.idDesdeUrl()) } }
            val detalle = dto.toDetalle(
                planeta = planeta.await().name,
                peliculas = peliculas.awaitAll().map { it.title }
            )
            Log.d("Holocron", "Detalle $id en ${System.currentTimeMillis() - inicio} ms")
            detalle
        }
    }

    suspend fun obtenerDetalleSecuencial(id: Int): Result<DetallePersonaje> = safeCall {
        val inicio = System.currentTimeMillis()
        val dto = api.getPersonaje(id)
        val planeta = api.getPlaneta(dto.homeworld.idDesdeUrl())
        val titulosPeliculas = mutableListOf<String>()
        for (url in dto.films) {
            titulosPeliculas.add(api.getPelicula(url.idDesdeUrl()).title)
        }
        val detalle = dto.toDetalle(
            planeta = planeta.name,
            peliculas = titulosPeliculas
        )
        Log.d("Holocron", "Detalle secuencial $id en ${System.currentTimeMillis() - inicio} ms")
        detalle
    }

    suspend fun obtenerPeliculas(): Result<List<Pelicula>> = safeCall {
        Log.d("Holocron", "GET films/")
        api.getPeliculas().results
            .map { it.toPelicula() }
            .sortedBy { it.episodio }
    }
}
