package com.nandohypesoft.praycoach.ui.sessao

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nandohypesoft.praycoach.dados.modelo.SegmentoTema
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
 * Cores pré-definidas para os segmentos de temas no cronômetro.
 */
val CORES_TEMAS_PADRAO = listOf(
    Color(0xFFFFB74D), // Dourado / Amber
    Color(0xFF4FC3F7), // Azul Claro
    Color(0xFF81C784), // Verde Menta
    Color(0xFFBA68C8), // Violeta
    Color(0xFFE57373), // Coral / Vermelho Suave
    Color(0xFF4DB6AC), // Ciano
    Color(0xFFFF8A65)  // Laranja
)

/**
 * Estado da tela de Sessão de Oração Focada com Temas Divididos por Cores.
 */
data class EstadoSessaoOracao(
    val duracaoMinutos: Int = 15,
    val tempoRestanteSegundos: Int = 900,
    val tempoTotalSegundos: Int = 900,
    val emAndamento: Boolean = false,
    val concluida: Boolean = false,
    val temasSelecionados: List<TemaOracao> = emptyList(),
    val segmentosTemas: List<SegmentoTema> = emptyList(),
    val temaAtualEmExecucao: SegmentoTema? = null,
    val listaTemasDisponiveis: List<TemaOracao> = emptyList(),
    val observacoes: String = ""
) {
    val segundsDecorridos: Int
        get() = (tempoTotalSegundos - tempoRestanteSegundos).coerceAtLeast(0)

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
 * ViewModel que controla o ciclo de vida, divisão de tempo por temas e cronômetro colorido.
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
                        val temasIniciais = if (estado.temasSelecionados.isNotEmpty()) estado.temasSelecionados else temas
                        val segmentos = recalcularSegmentos(minutosCalculados * 60, temasIniciais)
                        val temaAtual = encontrarSegmentoAtual(0, segmentos)

                        estado.copy(
                            duracaoMinutos = minutosCalculados,
                            tempoTotalSegundos = minutosCalculados * 60,
                            tempoRestanteSegundos = minutosCalculados * 60,
                            listaTemasDisponiveis = temas,
                            temasSelecionados = temasIniciais,
                            segmentosTemas = segmentos,
                            temaAtualEmExecucao = temaAtual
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
                    val tempoTotalSeg = minutos * 60
                    val segmentos = recalcularSegmentos(tempoTotalSeg, estado.temasSelecionados)
                    val temaAtual = encontrarSegmentoAtual(0, segmentos)
                    estado.copy(
                        duracaoMinutos = minutos,
                        tempoTotalSegundos = tempoTotalSeg,
                        tempoRestanteSegundos = tempoTotalSeg,
                        segmentosTemas = segmentos,
                        temaAtualEmExecucao = temaAtual
                    )
                } else estado
            }
        }
    }

    fun alternarSelecaoTema(tema: TemaOracao) {
        _estadoUi.update { estado ->
            if (estado.emAndamento) return@update estado

            val listaNova = estado.temasSelecionados.toMutableList()
            if (listaNova.any { it.id == tema.id }) {
                if (listaNova.size > 1) {
                    listaNova.removeAll { it.id == tema.id }
                }
            } else {
                listaNova.add(tema)
            }

            val segmentos = recalcularSegmentos(estado.tempoTotalSegundos, listaNova)
            val temaAtual = encontrarSegmentoAtual(estado.segundsDecorridos, segmentos)

            estado.copy(
                temasSelecionados = listaNova,
                segmentosTemas = segmentos,
                temaAtualEmExecucao = temaAtual
            )
        }
    }

    private fun recalcularSegmentos(tempoTotalSegundos: Int, temas: List<TemaOracao>): List<SegmentoTema> {
        if (temas.isEmpty() || tempoTotalSegundos <= 0) return emptyList()

        val qtd = temas.size
        val duracaoPorTemaSegundos = tempoTotalSegundos / qtd

        return temas.mapIndexed { idx, tema ->
            val inicio = idx * duracaoPorTemaSegundos
            val fim = if (idx == qtd - 1) tempoTotalSegundos else (idx + 1) * duracaoPorTemaSegundos
            val cor = CORES_TEMAS_PADRAO[idx % CORES_TEMAS_PADRAO.size]

            SegmentoTema(
                tema = tema,
                cor = cor,
                duracaoSegundos = fim - inicio,
                inicioSegundos = inicio,
                fimSegundos = fim
            )
        }
    }

    private fun encontrarSegmentoAtual(decorridoSegundos: Int, segmentos: List<SegmentoTema>): SegmentoTema? {
        if (segmentos.isEmpty()) return null
        return segmentos.find { decorridoSegundos >= it.inicioSegundos && decorridoSegundos < it.fimSegundos }
            ?: segmentos.lastOrNull()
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

                        val decorrido = (estado.tempoTotalSegundos - restante).coerceAtLeast(0)
                        val temaAtual = encontrarSegmentoAtual(decorrido, estado.segmentosTemas)

                        estado.copy(
                            tempoRestanteSegundos = restante,
                            concluida = finalizou || estado.concluida,
                            emAndamento = seModoFocoAtivoEProgredindo(restante),
                            temaAtualEmExecucao = temaAtual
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

    fun iniciarSessao(contexto: Context, minutosExplicit: Int? = null) {
        val estado = _estadoUi.value
        val duracaoFinalMinutos = minutosExplicit ?: estado.duracaoMinutos
        val tempoTotalSeg = duracaoFinalMinutos * 60
        val segmentos = recalcularSegmentos(tempoTotalSeg, estado.temasSelecionados)
        val temaAtual = encontrarSegmentoAtual(0, segmentos)

        val intentServico = Intent(contexto, ServicoModoFoco::class.java).apply {
            putExtra("EXTRA_DURACAO_MINUTOS", duracaoFinalMinutos)
            putExtra("EXTRA_ID_TEMA", estado.temaAtualEmExecucao?.tema?.id ?: -1L)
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
                tempoTotalSegundos = tempoTotalSeg,
                tempoRestanteSegundos = tempoTotalSeg,
                segmentosTemas = segmentos,
                temaAtualEmExecucao = temaAtual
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
                temaId = estado.temaAtualEmExecucao?.tema?.id,
                observacoes = estado.observacoes
            )
            repositorioOracao.registrarSessao(sessao)
        }
    }
}
