package com.mtfuji.sakura.core.network.di

import com.mtfuji.sakura.core.network.HttpClientFactory
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.dsl.module

val networkModule = module {
    single { HttpClientFactory.create(OkHttp.create()) }
}
