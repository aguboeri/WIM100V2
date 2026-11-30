package cl.dymcyber.wim100.datos

import cl.dymcyber.wim100.datos.acceso.RepositorioPostulantes
import cl.dymcyber.wim100.datos.bd.dao.BitacoraDao
import cl.dymcyber.wim100.datos.bd.dao.MatrizDao
import cl.dymcyber.wim100.datos.bd.dao.PostulanteDao
import cl.dymcyber.wim100.datos.bd.entidades.Postulante
import cl.dymcyber.wim100.datos.remoto.PostulanteDto
import cl.dymcyber.wim100.datos.remoto.RepositorioRemoto
import cl.dymcyber.wim100.datos.remoto.ServicioPersonas
import cl.dymcyber.wim100.datos.remoto.ServicioWim
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

/** Baja de postulantes desde el microservicio hacia Room. */
class SincronizacionTest {

    private val servicio = mockk<ServicioWim>()
    private val postulanteDao = mockk<PostulanteDao>()

    private fun repositorio() = RepositorioPostulantes(
        postulanteDao = postulanteDao,
        criterioDao = mockk<MatrizDao>(),
        bitacoraDao = mockk<BitacoraDao>(),
        remoto = RepositorioRemoto(servicio, mockk<ServicioPersonas>())
    )

    private val unaDelServicio = PostulanteDto(
        id = 1,
        nombre = "Isidora Mella",
        correo = "isidora.mella@ejemplo.cl",
        registradaPor = "Equipo WIM"
    )

    @Test fun guardaLasPostulantesQueTodaviaNoEstanEnLaBaseLocal() = runTest {
        coEvery { servicio.listar() } returns listOf(
            unaDelServicio,
            unaDelServicio.copy(id = 2, correo = "emilia.salinas@test.cl")
        )
        coEvery { postulanteDao.contarConCorreo(any()) } returns 0
        coEvery { postulanteDao.insertar(any()) } returns 10L

        assertEquals(2, repositorio().sincronizarConServicio())
        coVerify(exactly = 2) { postulanteDao.insertar(any()) }
    }

    @Test fun noDuplicaUnaPostulanteQueYaExistePorCorreo() = runTest {
        coEvery { servicio.listar() } returns listOf(unaDelServicio)
        coEvery { postulanteDao.contarConCorreo("isidora.mella@ejemplo.cl") } returns 1

        assertEquals(0, repositorio().sincronizarConServicio())
        coVerify(exactly = 0) { postulanteDao.insertar(any()) }
    }

    @Test fun siElMicroservicioEstaApagadoNoSeGuardaNadaYNoRevienta() = runTest {
        coEvery { servicio.listar() } throws IOException("connection refused")

        assertEquals(0, repositorio().sincronizarConServicio())
        coVerify(exactly = 0) { postulanteDao.insertar(any()) }
    }

    @Test fun elIdDelServicioNoSeCopiaParaQueRoomGenereElSuyo() = runTest {
        coEvery { servicio.listar() } returns listOf(unaDelServicio.copy(id = 99))
        coEvery { postulanteDao.contarConCorreo(any()) } returns 0

        val guardada = slot<Postulante>()
        coEvery { postulanteDao.insertar(capture(guardada)) } returns 1L

        repositorio().sincronizarConServicio()

        assertEquals(0L, guardada.captured.id)
        assertEquals("isidora.mella@ejemplo.cl", guardada.captured.correo)
    }

    @Test fun unaListaVaciaDelServicioNoGuardaNada() = runTest {
        coEvery { servicio.listar() } returns emptyList()

        assertEquals(0, repositorio().sincronizarConServicio())
        coVerify(exactly = 0) { postulanteDao.insertar(any()) }
    }
}
