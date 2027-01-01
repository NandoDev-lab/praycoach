package com.nandohypesoft.praycoach.dados.modelo

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidade que registra o histórico de sessões de oração realizadas pelo usuário.
 */
@Entity(tableName = "sessoes_oracao")
data class SessaoOracao(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dataHoraInicio: Long = System.currentTimeMillis(),
    val duracaoPlanejadaMinutos: Int,
    val duracaoRealizadaSegundos: Int,
    val concluida: Boolean = false,
    val temaId: Long? = null,
    val observacoes: String = ""
)
