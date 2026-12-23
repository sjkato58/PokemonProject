package com.mtfuji.sakura.feature.home.ui.di

import com.mtfuji.sakura.feature.home.ui.HomeViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val homeUiModule = module {
    viewModelOf(::HomeViewModel)
}
