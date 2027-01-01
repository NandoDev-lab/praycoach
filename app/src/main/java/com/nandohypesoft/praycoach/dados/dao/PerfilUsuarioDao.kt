package com.nandohypesoft.praycoach.dados.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nandohypesoft.praycoach.dados.modelo.PerfilUsuario
import kotlinx.coroutines.flow.Flow

/**
 * Interface DAO para operações com o Perfil do Usuário no banco de dados.
 */
@Dao
interface PerfilUsuarioDao {

    @Query("SELECT * FROM perfil_usuario WHERE id = 1 LIMIT 1")
    fun obtermPerfil(): Flow<PerfilUsuario?>

    @Query("SELECT * FROM perfil_usuario WHERE id = 1 LIMIT 1")
    suspend fun obterPerfilDireto(): PerfilUsuario?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salvarPerfil(perfil: PerfilUsuario)
}
