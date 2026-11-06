package cl.duoc.vitairos.util

import java.text.Normalizer

/** Detección simple (demo) de expresiones críticas para activar el protocolo de ayuda urgente. */
object Seguridad {
    private val CLAVES = listOf(
        "suicid", "quitarme la vida", "no quiero vivir", "quiero morir", "matarme",
        "acabar con todo", "hacerme dano", "autolesion", "no vale la pena vivir"
    )

    private fun normalizar(t: String): String =
        Normalizer.normalize(t.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")

    fun esCritico(texto: String?): Boolean {
        if (texto.isNullOrBlank()) return false
        val n = normalizar(texto)
        return CLAVES.any { n.contains(it) }
    }
}
