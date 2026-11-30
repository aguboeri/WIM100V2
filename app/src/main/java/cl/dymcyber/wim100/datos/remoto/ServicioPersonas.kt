package cl.dymcyber.wim100.datos.remoto

import retrofit2.http.GET
import retrofit2.http.Query

/** API externa randomuser.me: entrega personas ficticias para el formulario. */
interface ServicioPersonas {

    @GET("api/")
    suspend fun sortear(
        @Query("nat") nacionalidad: String = "es",
        @Query("gender") genero: String = "female",
        @Query("inc") campos: String = "name,phone"
    ): RespuestaPersonas
}

data class RespuestaPersonas(val results: List<PersonaDto> = emptyList())

data class PersonaDto(val name: NombreDto = NombreDto(), val phone: String = "")

data class NombreDto(val first: String = "", val last: String = "")
