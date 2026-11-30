package cl.dymcyber.wim100.datos.remoto

/** Lo que devuelve el microservicio por cada postulante. */
data class PostulanteDto(
    val id: Long? = null,
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val especialidad: String = "",
    val aniosTrayectoria: Int = 0,
    val sintesis: String = "",
    val perfilWeb: String = "",
    val cvNombre: String? = null,
    val etapa: String = "RECIBIDA",
    val registradaEn: Long? = null,
    val registradaPor: String = ""
)

/** Cuerpo que espera el microservicio al crear o editar. */
data class PostulanteEnvio(
    val nombre: String,
    val correo: String,
    val telefono: String,
    val especialidad: String,
    val aniosTrayectoria: Int,
    val sintesis: String,
    val perfilWeb: String,
    val cvNombre: String? = null,
    val registradaPor: String
)

data class CambioEtapaEnvio(val etapa: String)

data class CredencialesEnvio(val usuario: String, val clave: String)

/** Cuenta que responde el microservicio tras un login correcto. */
data class CuentaDto(
    val id: Long = 0,
    val usuario: String = "",
    val nombre: String = "",
    val perfil: String = ""
)
