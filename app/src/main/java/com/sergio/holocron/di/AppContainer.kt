package com.sergio.holocron.di


import com.sergio.holocron.data.remote.RetrofitClient
import com.sergio.holocron.data.repository.StarWarsRepository

class AppContainer {
    val repository: StarWarsRepository by lazy {
        StarWarsRepository(RetrofitClient.api)
    }
}