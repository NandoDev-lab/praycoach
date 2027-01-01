package com.nandohypesoft.praycoach.dados.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nandohypesoft.praycoach.dados.modelo.TemaOracao
import kotlinx.coroutines.flow.Flow

/**
 * Interface DAO para gerenciar temas de oração.
 */
@Dao
interface TemaOracaoDao {

    @Query("SELECT * FROM temas_oracao ORDER BY id DESC")
    fun obterTodosOsTemas(): Flow<List<TemaOracao>>

    @Query("SELECT * FROM temas_oracao WHERE ativo = 1 ORDER BY id DESC")
    fun obterTemasAtivos(): Flow<List<TemaOracao>>

    @Query("SELECT * FROM temas_oracao WHERE id = :idTema LIMIT 1")
    suspend fun obterTemaPorId(idTema: Long): TemaOracao?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirTema(tema: TemaOracao): Long

    @Update
    suspend fun atualizarTema(tema: TemaOracao)

    @Delete
    suspend fun deletarTema(tema: TemaOracao)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserirTemasIniciais(temas: List<TemaOracao>)
}
