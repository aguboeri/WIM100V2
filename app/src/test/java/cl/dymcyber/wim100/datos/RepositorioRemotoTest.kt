package cl.dymcyber.wim100.datos

import cl.dymcyber.wim100.datos.remoto.CuentaDto
import cl.dymcyber.wim100.datos.remoto.NombreDto
import cl.dymcyber.wim100.datos.remoto.PersonaDto
import cl.dymcyber.wim100.datos.remoto.PostulanteDto
import cl.dymcyber.wim100.datos.remoto.RepositorioRemoto
import cl.dymcyber.wim100.datos.remoto.RespuestaPersonas
import cl.dymcyber.wim100.datos.remoto.ServicioPersonas
import cl.dymcyber.wim100.datos.remoto.ServicioWim
import cl.dymcyber.wim100.datos.remoto.aEntidad
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/**
 * El repositorio remoto nunca debe propagar una excepcion: si el servicio no
 * responde, la app tiene que seguir mostrando lo que hay en Room.
 */
class RepositorioRemotoTest {

    private val servicio = mockk<ServicioWim>()
    private val personas = mockk<ServicioPersonas>()
    private val repositorio = RepositorioRemoto(servicio, personas)

    private val dto = PostulanteDto(
        id = 1,
        nombre = "Isidora Mella",
        correo = "isidora.mella@ejemplo.cl",
        etapa = "RECIBIDA"
    )

    @Test fun descargarDevuelveLasPostulantesTraducidas() = runTest {
        coEvery { servicio.listar() } returns listOf(dto, dto.copy(id = 2, correo = "otra@test.cl"))

        val lista = repositorio.descargarPostulantes()

        assertEquals(2, lista.size)
        assertEquals("Isidora Mella", lista.first().nombre)
    }

    @Test fun siElServicioSeCaeLaDescargaDevuelveListaVacia() = runTest {
        coEvery { servicio.listar() } throws IOException("sin conexión")

        assertTrue(repositorio.descargarPostulantes().isEmpty())
    }

    @Test fun publicarDevuelveNullCuandoElServicioRechazaElDato() = runTest {
        coEvery { servicio.crear(any()) } throws IOException("400")

        assertNull(repositorio.publicar(dto.aEntidad()))
    }

    @Test fun acreditarDevuelveLaCuentaCuandoLasCredencialesSonCorrectas() = runTest {
        coEvery { servicio.acceder(any()) } returns
            CuentaDto(id = 1, usuario = "evaluadora", nombre = "Paula Lagos", perfil = "EVALUADORA")

        val cuenta = repositorio.acreditar("evaluadora", "wim2026")

        assertEquals("Paula Lagos", cuenta?.nombre)
        assertEquals("EVALUADORA", cuenta?.perfil)
    }

    @Test fun acreditarDevuelveNullCuandoLaClaveEstaMala() = runTest {
        coEvery { servicio.acceder(any()) } throws IOException("401")

        assertNull(repositorio.acreditar("evaluadora", "mala"))
    }

    @Test fun sortearPersonaDevuelveLaPrimeraDeLaApiExterna() = runTest {
        coEvery { personas.sortear(any(), any(), any()) } returns RespuestaPersonas(
            listOf(PersonaDto(NombreDto("Lucía", "Ferrer"), "600-123-456"))
        )

        assertEquals("Lucía", repositorio.sortearPersona()?.name?.first)
    }

    @Test fun sortearPersonaDevuelveNullSiLaApiExternaNoResponde() = runTest {
        coEvery { personas.sortear(any(), any(), any()) } throws IOException("timeout")

        assertNull(repositorio.sortearPersona())
    }
}
