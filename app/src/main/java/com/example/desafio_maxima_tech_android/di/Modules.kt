package com.example.desafio_maxima_tech_android.di

import androidx.room.Room
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import org.koin.dsl.module
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.android.ext.koin.androidContext

import com.example.desafio_maxima_tech_android.data.local.AppDatabase
import com.example.desafio_maxima_tech_android.data.remote.api.ClientesApi
import com.example.desafio_maxima_tech_android.data.remote.api.PedidosApi
import com.example.desafio_maxima_tech_android.data.repository.ClientesRepositoryImpl
import com.example.desafio_maxima_tech_android.data.repository.PedidosRepositoryImpl
import com.example.desafio_maxima_tech_android.domain.repository.ClientesRepository
import com.example.desafio_maxima_tech_android.domain.repository.PedidosRepository
import com.example.desafio_maxima_tech_android.ui.home.HomeViewModel

val networkModule = module {
    single {
        OkHttpClient.Builder()
            // .addInterceptor(logging) // se quiser logging
            .build()
    }
    single {
        Retrofit.Builder()
            .baseUrl("https://SEU_ENDPOINT_AQUI/") // TODO: troque pelo endpoint real
            .client(get())
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
    }
    single<ClientesApi> { get<Retrofit>().create(ClientesApi::class.java) }
    single<PedidosApi>  { get<Retrofit>().create(PedidosApi::class.java) }
}

val dbModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),                 // << usa o contexto do Android provido pelo Koin
            AppDatabase::class.java,
            "desafio.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }
    single { get<AppDatabase>().clienteDao() }
    single { get<AppDatabase>().pedidoDao() }
}

val repoModule = module {
    single<ClientesRepository> { ClientesRepositoryImpl(get(), get()) }
    single<PedidosRepository>  { PedidosRepositoryImpl(get(), get()) }
}

val viewModelModule = module {
    viewModel { HomeViewModel(get()) }
}
