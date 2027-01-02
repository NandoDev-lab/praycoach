package com.nandohypesoft.praycoach.ui.sessao

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nandohypesoft.praycoach.dados.modelo.SessaoOracao
import com.nandohypesoft.praycoach.dados.modelo.TemaOracao
import com.nandohypesoft.praycoach.dados.repositorio.RepositorioOracao
import com.nandohypesoft.praycoach.servicos.ServicoModoFoco
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Estado da tela de Sessão de Oração Focada.
 */
data class EstadoSessaoOracao(
    val duracaoMinutos: Int = 15,
    val tempoRestanteSegundos: Int = 900,
    val tempoTotalSegundos: Int = 900,
    val emAndamento: Boolean = false,
    val concluida: Boolean = false,
    val temaSelecionado: TemaOracao? = null,
    val listaTemasDisponiveis: List<TemaOracao> = emptyList(),
    val observacoes: String = ""
) {
    val progresso: Float
        get() = if (tempoTotalSegundos > 0) {
            1f - (tempoRestanteSegundos.toFloat() / tempoTotalSegundos.toFloat())
        } else 0f

    val tempoFormatado: String
        get() {
            val min = tempoRestanteSegundos / 60
            val seg = tempoRestanteSegundos % 60
            return String.format("%02d:%02d", min, seg)
        }
}

/**
 * ViewModel que controla o ciclo de vida e salvamento da sessão de oração.
 */
class SessaoOracaoViewModel(
    private val repositorioOracao: RepositorioOracao
) : ViewModel() {

    private val _estadoUi = MutableStateFlow(EstadoSessaoOracao())
    val estadoUi: StateFlow<EstadoSessaoOracao> = _estadoUi.asStateFlow()

    init {
        carregarTemasEPerfil()
        observarTempoServico()
    }

    private fun carregarTemasEPerfil() {
        viewModelScope.launch {
            val perfil = repositorioOracao.obterPerfilDireto()
            val minutosCalculados = if (perfil != null && perfil.frequenciaDiaria > 0) {
                perfil.objetivoMinutosDiarios / perfil.frequenciaDiaria
            } else {
                perfil?.tempoPorSessaoMinutos ?: 15
            }

            repositorioOracao.temasAtivos.collect { temas ->
                _estadoUi.update { estado ->
                    if (!estado.emAndamento) {
                        estado.copy(
                            duracaoMinutos = minutosCalculados,
                            tempoTotalSegundos = minutosCalculados * 60,
                            tempoRestanteSegundos = minutosCalculados * 60,
                            listaTemasDisponiveis = temas,
                            temaSelecionado = estado.temaSelecionado ?: temas.firstOrNull()
                        )
                    } else {
                        estado.copy(listaTemasDisponiveis = temas)
                    }
                }
            }
        }
    }

    fun definirDuracaoMinutos(minutos: Int) {
        if (minutos > 0) {
            _estadoUi.update { estado ->
                if (!estado.emAndamento) {
                    estado.copy(
                        duracaoMinutos = minutos,
                        tempoTotalSegundos = minutos * 60,
                        tempoRestanteSegundos = minutos * 60
                    )
                } else estado
            }
        }
    }

    private fun observarTempoServico() {
        viewModelScope.launch {
            ServicoModoFoco.tempoRestanteSegundos.collect { restante ->
                _estadoUi.update { estado ->
                    if (estado.emAndamento) {
                        val finalizou = restante <= 0 && estado.tempoRestanteSegundos > 0
                        if (finalizou) {
                            salvarSessaoConclvida()
                        }
                        estado.copy(
                            tempoRestanteSegundos = restante,
                            concluida = finalizou || estado.concluida,
                            emAndamento = seModoFocoAtivoEProgredindo(restante)
                        )
                    } else {
                        estado
                    }
                }
            }
        }
    }

    private fun seModoFocoAtivoEProgredindo(restante: Int): Boolean {
        return ServicoModoFoco.modoFocoAtivo && restante > 0
    }

    fun selecionarTema(tema: TemaOracao) {
        _estadoUi.update { it.copy(temaSelecionado = tema) }
    }

    fun atualizarObservacoes(obs: String) {
        _estadoUi.update { it.copy(observacoes = obs) }
    }

    fun iniciarSessao(contexto: Context, minutosExplicit: Int? = null) {
        val estado = _estadoUi.value
        val duracaoFinalMinutos = minutosExplicit ?: estado.duracaoMinutos

        val intentServico = Intent(contexto, ServicoModoFoco::class.java).apply {
            putExtra("EXTRA_DURACAO_MINUTOS", duracaoFinalMinutos)
            putExtra("EXTRA_ID_TEMA", estado.temaSelecionado?.id ?: -1L)
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            contexto.startForegroundService(intentServico)
        } else {
            contexto.startService(intentServico)
        }

        _estadoUi.update {
            it.copy(
                duracaoMinutos = duracaoFinalMinutos,
                emAndamento = true,
                concluida = false,
                tempoTotalSegundos = duracaoFinalMinutos * 60,
                tempoRestanteSegundos = duracaoFinalMinutos * 60
            )
        }
    }

    private fun salvarSessaoConclvida() {
        viewModelScope.launch {
            val estado = _estadoUi.value
            val sessao = SessaoOracao(
                duracaoPlanejadaMinutos = estado.duracaoMinutos,
                duracaoRealizadaSegundos = estado.tempoTotalSegundos,
                concluida = true,
                temaId = estado.temaSelecionado?.id,
                observacoes = estado.observacoes
            )
            repositorioOracao.registrarSessao(sessao)
        }
    }
}
