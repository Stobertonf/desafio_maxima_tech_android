// di/Modules.kt
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import org.koin.dsl.module
import org.koin.androidx.viewmodel.dsl.viewModel
import androidx.room.Room

val networkModule = module {
    single {
        OkHttpClient.Builder()
            // .addInterceptor(logging) se quiser
            .build()
    }
    single {
        Retrofit.Builder()
            .baseUrl("https://SEU_ENDPOINT_AQUI/") // TODO trocar
            .client(get())
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
    }
    single<ClientesApi> { get<Retrofit>().create(ClientesApi::class.java) }
    single<PedidosApi> { get<Retrofit>().create(PedidosApi::class.java) }
}

val dbModule = module {
    single {
        Room.databaseBuilder(get(), AppDatabase::class.java, "desafio.db")
            .fallbackToDestructiveMigration() // trocar por migrations quando necessário
            .build()
    }
    single { get<AppDatabase>().clienteDao() }
    single { get<AppDatabase>().pedidoDao() }
}

val repoModule = module {
    single<ClientesRepository> { ClientesRepositoryImpl(get(), get()) }
    single<PedidosRepository> { PedidosRepositoryImpl(get(), get()) }
}

val viewModelModule = module {
    viewModel { HomeViewModel(get()) }
}
