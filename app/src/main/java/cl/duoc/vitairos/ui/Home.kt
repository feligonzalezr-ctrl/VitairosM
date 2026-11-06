package cl.duoc.vitairos.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import cl.duoc.vitairos.data.Mocks
import cl.duoc.vitairos.viewmodel.AuthViewModel
import cl.duoc.vitairos.viewmodel.CheckInViewModel
import cl.duoc.vitairos.viewmodel.CitasViewModel

@Composable
fun HomeScreen(auth: AuthViewModel, ci: CheckInViewModel, cv: CitasViewModel, nav: NavController) {
    val lista by ci.checkins.collectAsState()
    val citas by cv.citas.collectAsState()
    val ahora = System.currentTimeMillis()
    val hoy = lista.firstOrNull { mismoDia(it.fecha, ahora) }
    val dias = lista.map { diaDe(it.fecha) }.distinct().size
    val proxima = citas.filter { it.estado in listOf("Solicitada", "Confirmada", "Reprogramada") && it.fechaMs > ahora }
        .minByOrNull { it.fechaMs }

    Scaffold(topBar = {
        BarraSuperior("Inicio", alAyuda = { nav.navigate("ayuda") }, acciones = {
            IconButton(onClick = { nav.navigate("ajustes") }) { Icon(Icons.Default.Settings, "Ajustes") }
        })
    }) { p ->
        Column(
            Modifier.padding(p).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Hola, ${auth.usuario?.alias ?: ""}", style = MaterialTheme.typography.headlineMedium)
            Text("Qué bueno verte por aquí. Puedes continuar desde donde lo dejaste.", color = Gris)

            Tarjeta {
                Text("Check-in de hoy", style = MaterialTheme.typography.titleSmall)
                Text(if (hoy != null) "Hoy registraste: ${Mocks.animos[hoy.animo - 1]}" else "Todavía no registras cómo te sientes hoy.")
            }

            if (hoy == null) PasoCard("Registrar cómo me siento", "Solo toma unos segundos y te ayuda a tener contexto.") {
                ci.nuevo(); nav.navigate("checkin")
            } else PasoCard("Hacer una pausa de respiración", "Si te sirve, una pausa breve puede ayudarte a continuar el día.") {
                nav.navigate("respiracion")
            }

            BotonPrincipal("Hablar con VITAIROS-M") { nav.navigate("chat") }

            Tarjeta {
                Text("Próxima cita", style = MaterialTheme.typography.titleSmall)
                if (proxima != null) {
                    Text("${Mocks.profesional(proxima.profesionalId)?.nombre ?: "Profesional (demo)"} · ${fechaHora(proxima.fechaMs)}")
                    Text("Estado: ${proxima.estado}", color = Gris)
                } else Text("No tienes citas próximas.", color = Gris)
                BotonSecundario("Ver mis citas") { nav.navigate("citas") }
            }

            Text(
                if (dias > 0) "Llevas $dias días con registros. Sin presión: cuando quieras, aquí estamos." else "Cuando quieras, tu primer registro empieza aquí.",
                color = Gris
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BotonSecundario("Historial", Modifier.weight(1f)) { nav.navigate("historial") }
                BotonSecundario("Profesionales", Modifier.weight(1f)) { cv.filtro = null; nav.navigate("profesionales") }
            }
            Text("Datos guardados en tu dispositivo · funciona sin conexión", style = MaterialTheme.typography.bodySmall, color = Gris)
        }
    }
}
