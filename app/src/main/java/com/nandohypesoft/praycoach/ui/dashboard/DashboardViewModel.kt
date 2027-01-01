package com.nandohypesoft.praycoach.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nandohypesoft.praycoach.dados.modelo.PerfilUsuario
import com.nandohypesoft.praycoach.dados.modelo.SessaoOracao
import com.nandohypesoft.praycoach.dados.modelo.TemaOracao
import com.nandohypesoft.praycoach.dados.repositorio.RepositorioOracao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Estado da tela principal (Dashboard) do Pray Coach.
 */
data class EstadoDashboard(
    val perfil: PerfilUsuario? = null,
    val tempoTotalHojeMinutos: Int = 0,
    val qtdSessoesHoje: Int = 0,
    val temasAtivos: List<TemaOracao> = emptyList(),
    val sessoesRecentes: List<SessaoOracao> = emptyList(),
    val carregando: Boolean = true
) {
    val metaAlcancadaPorcentagem: Float
        get() {
            val meta = perfil?.objetivoMinutosDiarios ?: 30
            if (meta == 0) return 0f
            return (tempoTotalHojeMinutos.toFloat() / meta.toFloat()).coerceIn(0f, 1f)
        }
}

/**
 * ViewModel responsável por consolidar os dados do Dashboard.
 */
class DashboardViewModel(
    private val repositorioOracao: RepositorioOracao
) : ViewModel() {

    private val _estadoUi = MutableStateFlow(EstadoDashboard())
    val estadoUi: StateFlow<EstadoDashboard> = _estadoUi.asStateFlow()

    init {
        carregarDadosDashboard()
    }

    private fun carregarDadosDashboard() {
        viewModelScope.launch {
            combine(
                repositorioOracao.perfilUsuario,
                repositorioOracao.obterTempoTotalHojeSegundos(),
                repositorioOracao.obterQtdSessoesHoje(),
                repositorioOracao.temasAtivos,
                repositorioOracao.sessoesConcluidas
            ) { perfil, tempoSegundos, qtdSessoes, temas, sessoes ->
                val tempoMinutos = (tempoSegundos ?: 0) / 60
                EstadoDashboard(
                    perfil = perfil,
                    tempoTotalHojeMinutos = tempoMinutos,
                    qtdSessoesHoje = qtdSessoes,
                    temasAtivos = temas,
                    sessoesRecentes = sessoes.take(5),
                    carregando = false
                )
            }.collect { estado ->
                _estadoUi.value = estado
            }
        }
    }
}
