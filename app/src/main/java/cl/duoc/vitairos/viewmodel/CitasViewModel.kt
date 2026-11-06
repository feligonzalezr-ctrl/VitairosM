package cl.duoc.vitairos.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vitairos.data.AppDatabase
import cl.duoc.vitairos.data.Bloque
import cl.duoc.vitairos.data.Cita
import cl.duoc.vitairos.data.Profesional
import cl.duoc.vitairos.data.Repositorio
import cl.duoc.vitairos.util.Notificaciones
import cl.duoc.vitairos.util.Validador
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class CitasViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repositorio(AppDatabase.get(app))
    private val correo = MutableStateFlow("")

    val citas = correo.flatMapLatest { repo.citas(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val citasProfesional = repo.citasProfesional(System.currentTimeMillis() - 7L * 24 * 3600 * 1000)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var filtro by mutableStateOf<String?>(null)
    var profesional by mutableStateOf<Profesional?>(null)
    var bloque by mutableStateOf<Bloque?>(null)
    var motivo by mutableStateOf("")
    var autoriza by mutableStateOf(false)
    var intentado by mutableStateOf(false)
    var reprogramando by mutableStateOf<Cita?>(null)

    val errBloque get() = if (intentado && bloque == null) "Elige un horario" else null
    val errMotivo get() = if (intentado && reprogramando == null) Validador.motivo(motivo) else null

    fun setUsuario(email: String) { correo.value = email }

    fun elegir(p: Profesional) {
        profesional = p; bloque = null; motivo = ""; autoriza = false; intentado = false; reprogramando = null
    }

    fun reprogramar(c: Cita) {
        elegir(cl.duoc.vitairos.data.Mocks.profesional(c.profesionalId) ?: return)
        reprogramando = c
    }

    private fun fechaBloque(b: Bloque): Long = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, b.dias); set(Calendar.HOUR_OF_DAY, b.hora); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun avisoPrevio(ctx: Context, ms: Long, recordar: Boolean) {
        val en = ms - 2L * 3600 * 1000
        if (recordar && en > System.currentTimeMillis()) {
            Notificaciones.programar(ctx, 2000 + ((ms / 60000) % 1000).toInt(), en,
                "Tu cita se acerca", "Tienes una cita de demostración en dos horas.")
        }
    }

    fun confirmar(ctx: Context, recordar: Boolean, alExito: () -> Unit) {
        intentado = true
        val b = bloque; val p = profesional
        if (errBloque != null || errMotivo != null || b == null || p == null) return
        val ms = fechaBloque(b)
        val c = Cita(usuarioEmail = correo.value, profesionalId = p.id, bloque = b.label, fechaMs = ms,
            motivo = motivo.trim(), autorizaGuia = autoriza, estado = "Solicitada")
        viewModelScope.launch { repo.guardarCita(c); avisoPrevio(ctx, ms, recordar); alExito() }
    }

    fun confirmarReprogramacion(ctx: Context, recordar: Boolean, alExito: () -> Unit) {
        intentado = true
        val b = bloque; val c = reprogramando
        if (errBloque != null || b == null || c == null) return
        val ms = fechaBloque(b)
        viewModelScope.launch {
            repo.guardarCita(c.copy(bloque = b.label, fechaMs = ms, estado = "Reprogramada"))
            avisoPrevio(ctx, ms, recordar); alExito()
        }
    }

    fun cambiarEstado(c: Cita, estado: String) { viewModelScope.launch { repo.guardarCita(c.copy(estado = estado)) } }
}
