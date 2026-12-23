package com.mtfuji.sakura.di

import android.app.Application
import com.mtfuji.sakura.core.network.di.networkModule
import com.mtfuji.sakura.data.pokemon.di.pokemonDataModule
import com.mtfuji.sakura.domain.pokemon.di.pokemonDomainModule
import com.mtfuji.sakura.feature.home.ui.di.homeUiModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin

interface KoinInitializer {
    fun boot(app: Application): KoinApplication
}

object DefaultKoinInitializer : KoinInitializer {
    override fun boot(app: Application): KoinApplication = startKoin {
        androidLogger()
        androidContext(app)
        modules(
            networkModule,
            pokemonDataModule,
            pokemonDomainModule,
            homeUiModule,
        )
    }
}
