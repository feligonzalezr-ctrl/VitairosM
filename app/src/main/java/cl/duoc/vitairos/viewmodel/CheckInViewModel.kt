package cl.duoc.vitairos.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vitairos.data.AppDatabase
import cl.duoc.vitairos.data.CheckIn
import cl.duoc.vitairos.data.Repositorio
import cl.duoc.vitairos.util.Seguridad
import cl.duoc.vitairos.util.Validador
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CheckInViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repositorio(AppDatabase.get(app))
    private val correo = MutableStateFlow("")

    val checkins = correo.flatMapLatest { repo.checkins(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var editando by mutableStateOf<CheckIn?>(null)
    var animo by mutableStateOf<Int?>(null)
    var categoria by mutableStateOf<String?>(null)
    var etiquetas by mutableStateOf(setOf<String>())
    var energia by mutableStateOf<Int?>(null)
    var nota by mutableStateOf("")
    var intentado by mutableStateOf(false)

    val errAnimo get() = if (intentado) Validador.animo(animo) else null
    val errNota get() = if (intentado) Validador.nota(nota) else null

    fun setUsuario(email: String) { correo.value = email }

    fun nuevo() {
        editando = null; animo = null; categoria = null; etiquetas = emptySet(); energia = null; nota = ""; intentado = false
    }

    fun editar(c: CheckIn) {
        editando = c; animo = c.animo; categoria = c.categoria
        etiquetas = c.etiquetas.split(",").filter { it.isNotBlank() }.toSet()
        energia = c.energia; nota = c.nota ?: ""; intentado = false
    }

    fun guardar(alExito: (Boolean) -> Unit) {
        intentado = true
        if (errAnimo != null || errNota != null) return
        val ahora = System.currentTimeMillis()
        val c = CheckIn(
            id = editando?.id ?: 0, usuarioEmail = correo.value, animo = animo!!, categoria = categoria,
            etiquetas = etiquetas.joinToString(","), energia = energia, nota = nota.trim().ifBlank { null },
            fecha = editando?.fecha ?: ahora, actualizadoEn = if (editando != null) ahora else null
        )
        val critico = Seguridad.esCritico(nota)
        viewModelScope.launch { repo.guardarCheckIn(c); alExito(critico) }
    }

    fun borrar(c: CheckIn) { viewModelScope.launch { repo.borrarCheckIn(c) } }
}
