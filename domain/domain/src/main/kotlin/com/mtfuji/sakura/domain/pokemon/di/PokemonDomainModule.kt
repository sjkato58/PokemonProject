package com.mtfuji.sakura.domain.pokemon.di

import com.mtfuji.sakura.domain.pokemon.usecases.GetPokemonPageUseCase
import com.mtfuji.sakura.domain.pokemon.usecases.GetPokemonPageUseCaseImpl
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val pokemonDomainModule = module {
    singleOf(::GetPokemonPageUseCaseImpl) { bind<GetPokemonPageUseCase>() }
}
