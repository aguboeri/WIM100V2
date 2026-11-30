package cl.dymcyber.wim100

import android.content.Context
import cl.dymcyber.wim100.core.dominio.Sesion
import cl.dymcyber.wim100.datos.acceso.RepositorioBitacora
import cl.dymcyber.wim100.datos.acceso.RepositorioPostulantes
import cl.dymcyber.wim100.datos.acceso.RepositorioValoraciones
import cl.dymcyber.wim100.datos.bd.BaseWim
import cl.dymcyber.wim100.datos.bd.PrecargaDemo
import cl.dymcyber.wim100.datos.remoto.RepositorioRemoto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Contenedor de dependencias, armado a mano. */
class Dependencias(contexto: Context) {

    private val base: BaseWim = BaseWim.obtener(contexto)

    /** Acceso al microservicio propio y a la API externa. */
    val remoto = RepositorioRemoto()

    val postulantes = RepositorioPostulantes(
        postulanteDao = base.postulantes(),
        criterioDao = base.criterios(),
        bitacoraDao = base.bitacora(),
        remoto = remoto
    )

    val valoraciones = RepositorioValoraciones(base)

    val bitacora = RepositorioBitacora(base.bitacora())

    private val _sesion = MutableStateFlow<Sesion?>(null)

    /** Sesión activa. */
    val sesion: StateFlow<Sesion?> = _sesion.asStateFlow()

    fun abrirSesion(nueva: Sesion) { _sesion.value = nueva }

    fun cerrarSesion() { _sesion.value = null }

    /** Carga los datos de muestra la primera vez que se abre la app. */
    suspend fun prepararDatosDeMuestra() = PrecargaDemo.sembrar(base)
}
