package cl.dymcyber.wim100.datos.remoto

import cl.dymcyber.wim100.core.dominio.EtapaPostulacion
import cl.dymcyber.wim100.datos.bd.entidades.Postulante

/** Traduce lo que llega del microservicio a la entidad que guarda Room. */
fun PostulanteDto.aEntidad(): Postulante = Postulante(
    id = id ?: 0,
    nombre = nombre,
    correo = correo,
    telefono = telefono,
    especialidad = especialidad,
    aniosTrayectoria = aniosTrayectoria,
    sintesis = sintesis,
    perfilWeb = perfilWeb,
    cvNombre = cvNombre,
    etapa = etapaSegura(etapa),
    registradaEn = registradaEn ?: System.currentTimeMillis(),
    registradaPor = registradaPor
)

/** Arma el cuerpo que espera el microservicio al crear o editar. */
fun Postulante.aEnvio(): PostulanteEnvio = PostulanteEnvio(
    nombre = nombre,
    correo = correo,
    telefono = telefono,
    especialidad = especialidad,
    aniosTrayectoria = aniosTrayectoria,
    sintesis = sintesis,
    perfilWeb = perfilWeb,
    cvNombre = cvNombre,
    registradaPor = registradaPor
)

/** Una etapa desconocida no debe botar la app. */
fun etapaSegura(valor: String?): EtapaPostulacion =
    EtapaPostulacion.entries.firstOrNull { it.name == valor } ?: EtapaPostulacion.RECIBIDA
