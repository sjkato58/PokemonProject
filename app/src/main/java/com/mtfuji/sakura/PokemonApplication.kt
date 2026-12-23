package com.mtfuji.sakura

import android.app.Application
import com.mtfuji.sakura.di.DefaultKoinInitializer

class PokemonApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        DefaultKoinInitializer.boot(this)
    }
}
