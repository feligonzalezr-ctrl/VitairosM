package cl.duoc.vitairos.data

data class Bloque(val id: Int, val label: String, val dias: Int, val hora: Int)
data class Profesional(val id: Int, val nombre: String, val rol: String, val areas: List<String>, val descripcion: String, val bloques: List<Bloque>)
data class Paso(val accion: String, val porque: String, val destino: String)
data class Nodo(val texto: String, val opciones: List<Pair<String, String>> = emptyList(), val paso: Paso? = null)

/** Datos ficticios de demostración. Reemplazables en el futuro por un servicio real sin tocar las pantallas. */
object Mocks {
    const val DISCLAIMER = "VITAIROS-M es una herramienta de orientación y acompañamiento general. No realiza diagnósticos, no prescribe tratamientos, no entrega terapia y no reemplaza la atención de profesionales de salud. Si existe riesgo inmediato o una emergencia, busca ayuda presencial y utiliza los canales oficiales de emergencia disponibles en Chile."

    val animos = listOf("Muy bajo", "Bajo", "Neutro", "Bien", "Muy bien")
    val categorias = listOf("Estudios", "Trabajo", "Relaciones", "Familia", "Sueño", "Bienestar", "Otro")
    val etiquetas = listOf("Ansiedad", "Frustración", "Cansancio", "Calma", "Gratitud")
    val areas = listOf("Estrés", "Sueño", "Relaciones", "Organización")

    private val bloques = listOf(
        Bloque(1, "Mañana 10:00", 1, 10), Bloque(2, "Tarde 16:00", 2, 16),
        Bloque(3, "Noche 19:00", 3, 19), Bloque(4, "Mañana 11:00", 4, 11)
    )

    val profesionales = listOf(
        Profesional(1, "Dra. Camila Fuentes (demo)", "Psicóloga", listOf("Estrés", "Sueño"),
            "Acompaña situaciones de estrés académico y laboral. Perfil ficticio de demostración.", bloques),
        Profesional(2, "Ps. Matías Soto (demo)", "Psicólogo", listOf("Relaciones", "Organización"),
            "Orientación sobre vínculos y organización ante la sobrecarga. Perfil ficticio de demostración.", bloques.take(3)),
        Profesional(3, "Tutora Valentina Rojas (demo)", "Tutora de bienestar", listOf("Organización", "Estrés"),
            "Apoyo en hábitos, rutinas y autocuidado general. Perfil ficticio de demostración.", bloques.drop(1)),
        Profesional(4, "Ps. Daniela Pino (demo)", "Psicóloga", listOf("Sueño", "Relaciones"),
            "Trabaja rutinas de descanso y comunicación. Perfil ficticio de demostración.", bloques)
    )

    fun profesional(id: Int) = profesionales.firstOrNull { it.id == id }

    val arbol = mapOf(
        "raiz" to Nodo(
            "Hola, soy VITAIROS-M. Oriento y acompaño de forma general; no hago diagnósticos ni reemplazo a un profesional. ¿Cómo te gustaría que te acompañe ahora?",
            listOf("Me siento sobrecargado/a" to "sobrecarga", "Me cuesta dormir" to "sueno",
                "Quiero ordenar mis ideas" to "ideas", "Quiero ver profesionales" to "prof")),
        "sobrecarga" to Nodo("Gracias por contarlo. Cuando todo se junta, una pausa pequeña puede ayudar. ¿Qué te gustaría probar?",
            listOf("Respiración guiada" to "resp", "Elegir una tarea pequeña" to "tarea")),
        "sueno" to Nodo("Si te sirve, puedes considerar una rutina corta para desconectar antes de dormir. ¿Qué prefieres?",
            listOf("Respiración guiada" to "resp", "Ver profesionales" to "prof")),
        "ideas" to Nodo("Escribir puede ayudar a ver las cosas con más claridad. ¿Te gustaría registrar cómo te sientes?",
            listOf("Sí, hacer un check-in" to "checkin")),
        "tarea" to Nodo("Puedes considerar elegir una sola tarea de cinco minutos y dejar el resto para después.",
            paso = Paso("Guardar para después", "Dividir la carga en pasos pequeños puede hacerla más manejable.", "guardar")),
        "resp" to Nodo("Probemos una respiración guiada de un minuto.",
            paso = Paso("Hacer actividad", "Una pausa breve puede ayudarte a bajar el ritmo.", "respiracion")),
        "checkin" to Nodo("Vamos a tu check-in.",
            paso = Paso("Registrar cómo me siento", "Ponerlo en palabras ayuda a tener contexto.", "checkin")),
        "prof" to Nodo("Puedes explorar profesionales ficticios de esta demo y pedir una cita.",
            paso = Paso("Explorar profesionales", "Un profesional puede acompañarte más allá de la orientación general.", "profesionales"))
    )
}
