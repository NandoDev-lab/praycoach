package com.nandohypesoft.praycoach.dados.repositorio

import com.nandohypesoft.praycoach.dados.dao.PerfilUsuarioDao
import com.nandohypesoft.praycoach.dados.dao.SessaoOracaoDao
import com.nandohypesoft.praycoach.dados.dao.TemaOracaoDao
import com.nandohypesoft.praycoach.dados.modelo.PerfilUsuario
import com.nandohypesoft.praycoach.dados.modelo.SessaoOracao
import com.nandohypesoft.praycoach.dados.modelo.TemaOracao
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

/**
 * Repositório central para gerenciar dados de oração, perfil e temas do aplicativo.
 */
class RepositorioOracao(
    private val perfilUsuarioDao: PerfilUsuarioDao,
    private val temaOracaoDao: TemaOracaoDao,
    private val sessaoOracaoDao: SessaoOracaoDao
) {
    val perfilUsuario: Flow<PerfilUsuario?> = perfilUsuarioDao.obtermPerfil()
    val todosOsTemas: Flow<List<TemaOracao>> = temaOracaoDao.obterTodosOsTemas()
    val temasAtivos: Flow<List<TemaOracao>> = temaOracaoDao.obterTemasAtivos()
    val sessoesConcluidas: Flow<List<SessaoOracao>> = sessaoOracaoDao.obterSessoesConcluidas()

    suspend fun obterPerfilDireto(): PerfilUsuario? {
        return perfilUsuarioDao.obterPerfilDireto()
    }

    suspend fun salvarPerfil(perfil: PerfilUsuario) {
        perfilUsuarioDao.salvarPerfil(perfil)
    }

    suspend fun obterTemaPorId(idTema: Long): TemaOracao? {
        return temaOracaoDao.obterTemaPorId(idTema)
    }

    suspend fun salvarTema(tema: TemaOracao): Long {
        return if (tema.id == 0L) {
            temaOracaoDao.inserirTema(tema)
        } else {
            temaOracaoDao.atualizarTema(tema)
            tema.id
        }
    }

    suspend fun deletarTema(tema: TemaOracao) {
        temaOracaoDao.deletarTema(tema)
    }

    suspend fun registrarSessao(sessao: SessaoOracao): Long {
        return sessaoOracaoDao.registrarSessao(sessao)
    }

    fun obterTempoTotalHojeSegundos(): Flow<Int?> {
        val inicioDoDia = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return sessaoOracaoDao.obterTempoTotalHojeSegundos(inicioDoDia)
    }

    fun obterQtdSessoesHoje(): Flow<Int> {
        val inicioDoDia = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return sessaoOracaoDao.obterQtdSessoesHoje(inicioDoDia)
    }
}
