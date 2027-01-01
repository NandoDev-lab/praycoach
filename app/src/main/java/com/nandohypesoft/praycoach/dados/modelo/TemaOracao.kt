package com.nandohypesoft.praycoach.dados.modelo

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidade que representa um tema ou direcionamento de oração.
 */
@Entity(tableName = "temas_oracao")
data class TemaOracao(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val titulo: String,
    val descricao: String,
    val versiculosOuGuias: String = "",
    val categoria: String = "Geral",
    val ativo: Boolean = true
)
