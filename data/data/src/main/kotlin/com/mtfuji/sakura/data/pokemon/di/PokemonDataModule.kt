package com.mtfuji.sakura.data.pokemon.di

import com.mtfuji.sakura.data.pokemon.repositories.PokemonRepositoryImpl
import com.mtfuji.sakura.data.pokemon.sources.remote.PokemonRemoteDataSource
import com.mtfuji.sakura.data.pokemon.sources.remote.PokemonRemoteDataSourceImpl
import com.mtfuji.sakura.domain.pokemon.repositories.PokemonRepository
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val pokemonDataModule = module {
    singleOf(::PokemonRemoteDataSourceImpl) { bind<PokemonRemoteDataSource>() }
    singleOf(::PokemonRepositoryImpl) { bind<PokemonRepository>() }
}
