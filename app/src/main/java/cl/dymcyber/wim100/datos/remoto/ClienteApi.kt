package cl.dymcyber.wim100.datos.remoto

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Arma los dos clientes de red de la app.
 *
 * 10.0.2.2 es la direccion con la que el emulador alcanza el localhost del PC.
 * En un telefono real hay que cambiarla por la IP de la maquina.
 */
object ClienteApi {

    const val URL_MICROSERVICIO = "http://10.0.2.2:8090/"
    const val URL_PERSONAS = "https://randomuser.me/"

    private val http: OkHttpClient by lazy {
        val registro = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .addInterceptor(registro)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private fun armar(url: String): Retrofit = Retrofit.Builder()
        .baseUrl(url)
        .client(http)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val wim: ServicioWim by lazy { armar(URL_MICROSERVICIO).create(ServicioWim::class.java) }

    val personas: ServicioPersonas by lazy { armar(URL_PERSONAS).create(ServicioPersonas::class.java) }
}
