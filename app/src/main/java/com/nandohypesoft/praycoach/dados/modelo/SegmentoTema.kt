package com.nandohypesoft.praycoach.dados.modelo

import androidx.compose.ui.graphics.Color

/**
 * Representa um segmento de tempo e cor atribuído a um tema específico dentro da sessão de oração.
 */
data class SegmentoTema(
    val tema: TemaOracao,
    val cor: Color,
    val duracaoSegundos: Int,
    val inicioSegundos: Int,
    val fimSegundos: Int
) {
    val duracaoMinutosFormatada: String
        get() {
            val min = duracaoSegundos / 60
            val seg = duracaoSegundos % 60
            return if (seg > 0) "${min}m ${seg}s" else "${min}m"
        }
}
