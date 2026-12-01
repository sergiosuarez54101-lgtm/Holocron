package com.sergio.holocron


import android.app.Application
import com.sergio.holocron.di.AppContainer

class HolocronApp : Application() {
    val container = AppContainer()
}