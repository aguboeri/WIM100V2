package cl.dymcyber.wim100.datos.remoto

import cl.dymcyber.wim100.datos.bd.entidades.Postulante

/**
 * Unico punto de la app que habla por red.
 *
 * Ninguna funcion lanza excepcion: si el servicio no responde devuelven null o
 * una lista vacia, para que la pantalla siga mostrando lo que hay en Room.
 */
class RepositorioRemoto(
    private val wim: ServicioWim = ClienteApi.wim,
    private val personas: ServicioPersonas = ClienteApi.personas
) {

    suspend fun descargarPostulantes(): List<Postulante> =
        sinFallar { wim.listar().map { it.aEntidad() } } ?: emptyList()

    suspend fun publicar(postulante: Postulante): Postulante? =
        sinFallar { wim.crear(postulante.aEnvio()).aEntidad() }

    suspend fun actualizarEtapa(id: Long, etapa: String): Postulante? =
        sinFallar { wim.cambiarEtapa(id, CambioEtapaEnvio(etapa)).aEntidad() }

    suspend fun borrar(id: Long): Boolean =
        sinFallar { wim.eliminar(id); true } ?: false

    suspend fun acreditar(usuario: String, clave: String): CuentaDto? =
        sinFallar { wim.acceder(CredencialesEnvio(usuario, clave)) }

    /** Trae un nombre y un telefono ficticios desde randomuser.me. */
    suspend fun sortearPersona(): PersonaDto? =
        sinFallar { personas.sortear().results.firstOrNull() }

    private inline fun <T> sinFallar(bloque: () -> T): T? =
        try {
            bloque()
        } catch (servicioCaido: Exception) {
            null
        }
}
