package com.sergio.holocron.data.mapper


import com.sergio.holocron.data.model.DetallePersonaje
import com.sergio.holocron.data.model.PaginaPersonajes
import com.sergio.holocron.data.model.Pelicula
import com.sergio.holocron.data.model.Personaje
import com.sergio.holocron.data.remote.dto.PageDto
import com.sergio.holocron.data.remote.dto.PeliculaDto
import com.sergio.holocron.data.remote.dto.PersonajeDto

fun String.idDesdeUrl(): Int = trimEnd('/').substringAfterLast('/').toInt()

fun String.aDoubleONull(): Double? = replace(",", "").toDoubleOrNull()

fun PersonajeDto.toPersonaje(): Personaje = Personaje(
    id = url.idDesdeUrl(),
    nombre = name,
    genero = gender
)

fun PageDto<PersonajeDto>.toPaginaPersonajes(): PaginaPersonajes = PaginaPersonajes(
    personajes = results.map { it.toPersonaje() },
    hayMas = next != null
)

fun PersonajeDto.toDetalle(planeta: String, peliculas: List<String>): DetallePersonaje = DetallePersonaje(
    id = url.idDesdeUrl(),
    nombre = name,
    alturaCm = height.toIntOrNull(),
    masaKg = mass.aDoubleONull(),
    anioNacimiento = birthYear,
    genero = gender,
    planetaNatal = planeta,
    peliculas = peliculas
)

fun PeliculaDto.toPelicula(): Pelicula = Pelicula(
    id = url.idDesdeUrl(),
    episodio = episodeId,
    titulo = title,
    director = director,
    fechaEstreno = releaseDate
)