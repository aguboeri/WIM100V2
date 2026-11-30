package cl.dymcyber.wim100.datos.remoto

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpoints del microservicio propio escrito en Spring Boot. */
interface ServicioWim {

    @GET("api/postulantes")
    suspend fun listar(): List<PostulanteDto>

    @GET("api/postulantes/etapa/{etapa}")
    suspend fun listarPorEtapa(@Path("etapa") etapa: String): List<PostulanteDto>

    @GET("api/postulantes/{id}")
    suspend fun ver(@Path("id") id: Long): PostulanteDto

    @POST("api/postulantes")
    suspend fun crear(@Body datos: PostulanteEnvio): PostulanteDto

    @PUT("api/postulantes/{id}")
    suspend fun editar(@Path("id") id: Long, @Body datos: PostulanteEnvio): PostulanteDto

    @PATCH("api/postulantes/{id}/etapa")
    suspend fun cambiarEtapa(@Path("id") id: Long, @Body datos: CambioEtapaEnvio): PostulanteDto

    @DELETE("api/postulantes/{id}")
    suspend fun eliminar(@Path("id") id: Long)

    @POST("api/auth/login")
    suspend fun acceder(@Body datos: CredencialesEnvio): CuentaDto
}
