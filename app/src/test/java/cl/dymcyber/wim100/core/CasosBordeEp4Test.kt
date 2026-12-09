package cl.dymcyber.wim100.core

import cl.dymcyber.wim100.core.dominio.EtapaPostulacion
import cl.dymcyber.wim100.core.dominio.NivelDesempenio
import cl.dymcyber.wim100.core.dominio.PonderadorWim
import cl.dymcyber.wim100.core.dominio.Sesion
import cl.dymcyber.wim100.core.reglas.ReglasPostulante
import cl.dymcyber.wim100.core.reglas.ReglasValoracion
import cl.dymcyber.wim100.core.reglas.aprueba
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Casos de borde adicionales a las pruebas existentes en WIM100V2. */
class CasosBordeEp4Test {
    @Test fun nombreAceptaTildesYRechazaNombreDeUnaPalabra() {
        assertTrue(ReglasPostulante.nombre("María Pérez").aprueba)
        assertFalse(ReglasPostulante.nombre("María").aprueba)
    }

    @Test fun correoDePruebaAceptaMayusculasYRechazaDominioReal() {
        assertTrue(ReglasPostulante.correo("alumna+demo@EXAMPLE.COM").aprueba)
        assertFalse(ReglasPostulante.correo("alumna@outlook.com").aprueba)
    }

    @Test fun trayectoriaRespetaLosLimites() {
        assertTrue(ReglasPostulante.trayectoria("0").aprueba)
        assertTrue(ReglasPostulante.trayectoria("50").aprueba)
        assertFalse(ReglasPostulante.trayectoria("51").aprueba)
    }

    @Test fun resumenRespetaLosLimitesDeCaracteres() {
        assertTrue(ReglasPostulante.sintesis("a".repeat(30)).aprueba)
        assertTrue(ReglasPostulante.sintesis("a".repeat(500)).aprueba)
        assertFalse(ReglasPostulante.sintesis("a".repeat(29)).aprueba)
        assertFalse(ReglasPostulante.sintesis("a".repeat(501)).aprueba)
    }

    @Test fun curriculumAceptaTamanoExactamenteCincoMebibytes() {
        val limite = 5L * 1024 * 1024
        assertTrue(ReglasPostulante.curriculum("prueba.PDF", limite).aprueba)
        assertFalse(ReglasPostulante.curriculum("prueba.pdf", limite + 1).aprueba)
    }

    @Test fun perfilProfesionalDebeRespetarLaRutaEsperada() {
        assertTrue(ReglasPostulante.perfilWeb("https://linkedin.com/in/usuario-prueba").aprueba)
        assertFalse(ReglasPostulante.perfilWeb("https://linkedin.com/company/demostracion").aprueba)
    }

    @Test fun observacionDePuntajeBajoRespetaLongitudMinima() {
        assertFalse(ReglasValoracion.justificacion(2, "a".repeat(9)).aprueba)
        assertTrue(ReglasValoracion.justificacion(2, "a".repeat(10)).aprueba)
        assertTrue(ReglasValoracion.justificacion(null, "").aprueba)
    }

    @Test fun cierreRespetaLimitesExactos() {
        assertTrue(ReglasValoracion.cierre("a".repeat(20)).aprueba)
        assertTrue(ReglasValoracion.cierre("a".repeat(400)).aprueba)
        assertFalse(ReglasValoracion.cierre("a".repeat(19)).aprueba)
        assertFalse(ReglasValoracion.cierre("a".repeat(401)).aprueba)
    }

    @Test fun ponderadorRedondeaUnDecimalYNoDividePorCero() {
        val puntos = listOf(PonderadorWim.Aporte(2, 1), PonderadorWim.Aporte(1, 5))
        assertEquals(46.7, PonderadorWim.consolidar(puntos), 0.01)
        assertEquals(0.0, PonderadorWim.consolidar(listOf(PonderadorWim.Aporte(0, 5))), 0.01)
        assertEquals(0.0, PonderadorWim.promediar(emptyList()), 0.01)
    }

    @Test fun cambiosDeEtapaDependenDeCantidadDeEvaluaciones() {
        assertEquals(EtapaPostulacion.RECIBIDA, EtapaPostulacion.segunValoraciones(EtapaPostulacion.RECIBIDA, 0))
        assertEquals(EtapaPostulacion.EN_REVISION, EtapaPostulacion.segunValoraciones(EtapaPostulacion.RECIBIDA, 1))
        assertEquals(EtapaPostulacion.EVALUADA, EtapaPostulacion.segunValoraciones(EtapaPostulacion.RECIBIDA, 2))
        assertEquals(EtapaPostulacion.SELECCIONADA, EtapaPostulacion.segunValoraciones(EtapaPostulacion.SELECCIONADA, 5))
    }

    @Test fun nivelesDeRendimientoCambianEnCortesCorrectos() {
        assertEquals(NivelDesempenio.SOBRESALIENTE, PonderadorWim.nivelDe(85.0))
        assertEquals(NivelDesempenio.SOLIDA, PonderadorWim.nivelDe(70.0))
        assertEquals(NivelDesempenio.EN_DESARROLLO, PonderadorWim.nivelDe(50.0))
        assertEquals(NivelDesempenio.INSUFICIENTE, PonderadorWim.nivelDe(49.9))
    }

    @Test fun nombresDeEvaluadoresSeNormalizanParaPrevenirDuplicados() {
        assertEquals("ana pérez", Sesion.acreditar("   Ana   Pérez   "))
        assertEquals("ana pérez", Sesion.acreditar("ana pérez"))
    }
}
