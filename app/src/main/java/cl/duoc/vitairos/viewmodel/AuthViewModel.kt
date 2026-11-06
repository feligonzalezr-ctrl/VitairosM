package cl.duoc.vitairos.viewmodel

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vitairos.data.AppDatabase
import cl.duoc.vitairos.data.Repositorio
import cl.duoc.vitairos.data.Usuario
import cl.duoc.vitairos.util.Notificaciones
import cl.duoc.vitairos.util.Recursos
import cl.duoc.vitairos.util.Validador
import kotlinx.coroutines.launch

class AuthViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repositorio(AppDatabase.get(app))
    private val prefs = app.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    var alias by mutableStateOf("")
    var email by mutableStateOf("")
    var clave by mutableStateOf("")
    var contacto by mutableStateOf("")
    var rol by mutableStateOf("PERSONA")
    var intentado by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var acepto by mutableStateOf(false)
    var faltaAceptar by mutableStateOf(false)
    var usuario by mutableStateOf<Usuario?>(null)
    var pinDesbloqueado by mutableStateOf(true)
    var cargando by mutableStateOf(true)
    var errPin by mutableStateOf<String?>(null)
    var errAliasPerfil by mutableStateOf<String?>(null)
    var errContactoPerfil by mutableStateOf<String?>(null)

    val errAlias get() = if (intentado) Validador.alias(alias) else null
    val errEmail get() = if (intentado) Validador.email(email) else null
    val errClave get() = if (intentado) Validador.clave(clave) else null
    val errClaveLogin get() = if (intentado && clave.isBlank()) "Ingresa tu contraseña" else null
    val errContacto get() = if (intentado) Validador.telefono(contacto) else null

    init {
        viewModelScope.launch {
            prefs.getString("email", null)?.let { usuario = repo.usuario(it) }
            pinDesbloqueado = usuario?.pinHash == null
            cargando = false
        }
    }

    fun limpiar() {
        alias = ""; email = ""; clave = ""; contacto = ""; rol = "PERSONA"; intentado = false; error = null
    }

    private fun iniciar(u: Usuario) {
        usuario = u
        pinDesbloqueado = true
        prefs.edit().putString("email", u.email).apply()
        limpiar()
    }

    fun registrar(alExito: () -> Unit) {
        intentado = true
        if (errAlias != null || errEmail != null || errClave != null || errContacto != null) return
        viewModelScope.launch {
            val u = Usuario(email.trim().lowercase(), alias.trim(), Recursos.hash(clave), rol, contacto.trim())
            try {
                repo.registrar(u)
                iniciar(u)
                alExito()
            } catch (e: SQLiteConstraintException) {
                error = "Ese correo ya está registrado"
            }
        }
    }

    fun login(alExito: () -> Unit) {
        intentado = true
        if (errEmail != null || errClaveLogin != null) return
        viewModelScope.launch {
            val u = repo.usuario(email.trim().lowercase())
            if (u != null && u.claveHash == Recursos.hash(clave)) {
                iniciar(u)
                alExito()
            } else {
                error = "Correo o contraseña incorrectos"
            }
        }
    }

    fun demo(alExito: () -> Unit) {
        viewModelScope.launch {
            var u = repo.usuario("demo@vitairos.cl")
            if (u == null) {
                u = Usuario("demo@vitairos.cl", "Demo", Recursos.hash("demo123"), "PERSONA", "+56 9 1234 5678")
                repo.registrar(u)
            }
            iniciar(u)
            alExito()
        }
    }

    fun cerrarSesion() {
        usuario = null
        pinDesbloqueado = true
        prefs.edit().remove("email").apply()
        limpiar()
    }

    fun actualizar(u: Usuario) {
        usuario = u
        viewModelScope.launch { repo.guardarUsuario(u) }
    }

    fun guardarPerfil(nuevoAlias: String, nuevoContacto: String): Boolean {
        errAliasPerfil = Validador.alias(nuevoAlias)
        errContactoPerfil = Validador.telefono(nuevoContacto)
        if (errAliasPerfil != null || errContactoPerfil != null) return false
        usuario?.let { actualizar(it.copy(alias = nuevoAlias.trim(), contacto = nuevoContacto.trim())) }
        return true
    }

    fun activarPin(pin: String): Boolean {
        errPin = Validador.pin(pin)
        if (errPin != null) return false
        usuario?.let { actualizar(it.copy(pinHash = Recursos.hash(pin))) }
        return true
    }

    fun quitarPin() { usuario?.let { actualizar(it.copy(pinHash = null)) } }

    fun desbloquear(pin: String): Boolean {
        val ok = usuario?.pinHash == Recursos.hash(pin)
        if (ok) pinDesbloqueado = true
        return ok
    }

    fun reprogramar(ctx: Context) {
        val u = usuario ?: return
        if (u.recCheckinOn) {
            Notificaciones.programar(ctx, 1001, Notificaciones.proximaHora(u.recHora, u.recMinuto),
                "Check-in de bienestar", "¿Te gustaría registrar cómo estás hoy? Cuando quieras.", u.recHora, u.recMinuto)
        } else {
            Notificaciones.cancelar(ctx, 1001)
        }
    }
}
