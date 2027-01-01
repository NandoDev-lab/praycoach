package com.nandohypesoft.praycoach.dados.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nandohypesoft.praycoach.dados.modelo.SessaoOracao
import kotlinx.coroutines.flow.Flow

/**
 * Interface DAO para gerenciar o registro de sessões de oração.
 */
@Dao
interface SessaoOracaoDao {

    @Query("SELECT * FROM sessoes_oracao ORDER BY dataHoraInicio DESC")
    fun obterTodasAsSessoes(): Flow<List<SessaoOracao>>

    @Query("SELECT * FROM sessoes_oracao WHERE concluida = 1 ORDER BY dataHoraInicio DESC")
    fun obterSessoesConcluidas(): Flow<List<SessaoOracao>>

    @Query("SELECT SUM(duracaoRealizadaSegundos) FROM sessoes_oracao WHERE dataHoraInicio >= :inicioDoDiaMillis AND concluida = 1")
    fun obterTempoTotalHojeSegundos(inicioDoDiaMillis: Long): Flow<Int?>

    @Query("SELECT COUNT(*) FROM sessoes_oracao WHERE dataHoraInicio >= :inicioDoDiaMillis AND concluida = 1")
    fun obterQtdSessoesHoje(inicioDoDiaMillis: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun registrarSessao(sessao: SessaoOracao): Long
}
