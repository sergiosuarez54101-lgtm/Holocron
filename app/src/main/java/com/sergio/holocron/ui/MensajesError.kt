package com.sergio.holocron.ui


import retrofit2.HttpException
import java.io.IOException

fun Throwable.aMensajeUsuario(): String = when (this) {
    is IOException -> "Sin conexión. Revisa tu internet e inténtalo de nuevo."
    is HttpException -> if (code() == 404) {
        "No encontramos ese registro en el Holocrón."
    } else {
        "El servidor tuvo un problema (${code()})."
    }
    else -> "Ocurrió un error inesperado."
}