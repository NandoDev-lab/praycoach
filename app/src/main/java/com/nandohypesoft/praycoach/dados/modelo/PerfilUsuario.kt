package com.nandohypesoft.praycoach.dados.modelo

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidade que armazena o perfil, preferências, metas de progressão e trava estrita de horários agendados.
 */
@Entity(tableName = "perfil_usuario")
data class PerfilUsuario(
    @PrimaryKey
    val id: Int = 1,
    val nome: String = "",
    val objetivoMinutosDiarios: Int = 30,
    val frequenciaDiaria: Int = 3,
    val tempoPorSessaoMinutos: Int = 10,
    val horariosAgendados: String = "05:00,12:30,19:30",
    val respostasQuestionario: String = "",
    val onboardingConcluido: Boolean = false,
    val incrementoMinutosPorSessao: Int = 5,
    val diasPlanoProgressao: Int = 30,
    val dataInicioPlano: Long = System.currentTimeMillis(),
    val uriMusicaCustomizada: String = "",
    val nomeMusicaCustomizada: String = "",
    val modoTesteLiberado: Boolean = false
)
