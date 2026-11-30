package cl.dymcyber.wim100.datos

import cl.dymcyber.wim100.core.dominio.EtapaPostulacion
import cl.dymcyber.wim100.datos.bd.entidades.Postulante
import cl.dymcyber.wim100.datos.remoto.PostulanteDto
import cl.dymcyber.wim100.datos.remoto.aEntidad
import cl.dymcyber.wim100.datos.remoto.aEnvio
import cl.dymcyber.wim100.datos.remoto.etapaSegura
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Traduccion entre lo que viaja por la red y lo que guarda Room. */
class MapeadoresTest {

    private val dto = PostulanteDto(
        id = 7,
        nombre = "Isidora Mella",
        correo = "isidora.mella@ejemplo.cl",
        telefono = "+56 9 1357 2468",
        especialidad = "Análisis forense",
        aniosTrayectoria = 5,
        sintesis = "Profesional ficticia para pruebas del programa WIM 100.",
        perfilWeb = "https://www.linkedin.com/in/isidora-mella-ficticia",
        cvNombre = "cv.pdf",
        etapa = "EN_REVISION",
        registradaEn = 1_700_000_000_000,
        registradaPor = "Paula Lagos"
    )

    @Test fun elDtoSeConvierteEnEntidadConservandoLosCampos() {
        val entidad = dto.aEntidad()

        assertEquals(7L, entidad.id)
        assertEquals("Isidora Mella", entidad.nombre)
        assertEquals("isidora.mella@ejemplo.cl", entidad.correo)
        assertEquals(5, entidad.aniosTrayectoria)
        assertEquals(EtapaPostulacion.EN_REVISION, entidad.etapa)
        assertEquals(1_700_000_000_000, entidad.registradaEn)
        assertEquals("Paula Lagos", entidad.registradaPor)
    }

    @Test fun elServicioNoEnviaElCvAsiQueLaEntidadQuedaSinRuta() {
        assertNull(dto.aEntidad().cvUri)
    }

    @Test fun laEntidadSeConvierteEnElCuerpoQueEsperaElServicio() {
        val envio = dto.aEntidad().aEnvio()

        assertEquals("Isidora Mella", envio.nombre)
        assertEquals("isidora.mella@ejemplo.cl", envio.correo)
        assertEquals("cv.pdf", envio.cvNombre)
        assertEquals("Paula Lagos", envio.registradaPor)
    }

    @Test fun unaEtapaDesconocidaNoBotaLaApp() {
        assertEquals(EtapaPostulacion.RECIBIDA, etapaSegura("INVENTADA"))
        assertEquals(EtapaPostulacion.RECIBIDA, etapaSegura(null))
        assertEquals(EtapaPostulacion.SELECCIONADA, etapaSegura("SELECCIONADA"))
    }

    @Test fun elIdAusenteQuedaEnCeroParaQueRoomLoGenere() {
        assertEquals(0L, dto.copy(id = null).aEntidad().id)
    }

    @Test fun laEntidadLocalViajaCompletaAunSinCv() {
        val local = Postulante(
            nombre = "Emilia Salinas",
            correo = "emilia.salinas@test.cl",
            telefono = "+56 9 8642 1357",
            especialidad = "Seguridad en la nube",
            aniosTrayectoria = 8,
            sintesis = "Profesional ficticia que trabaja controles de acceso en la nube.",
            perfilWeb = "https://www.linkedin.com/in/emilia-salinas-ficticia",
            registradaPor = "Paula Lagos"
        )

        val envio = local.aEnvio()

        assertEquals("Emilia Salinas", envio.nombre)
        assertEquals(8, envio.aniosTrayectoria)
        assertNull(envio.cvNombre)
    }
}
