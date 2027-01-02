package com.nandohypesoft.praycoach.ui.sessao

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nandohypesoft.praycoach.dados.modelo.SegmentoTema
import com.nandohypesoft.praycoach.dados.modelo.SessaoOracao
import com.nandohypesoft.praycoach.dados.modelo.TemaOracao
import com.nandohypesoft.praycoach.dados.repositorio.RepositorioOracao
import com.nandohypesoft.praycoach.servicos.GerenciadorAnuncios
import com.nandohypesoft.praycoach.servicos.GerenciadorAudio
import com.nandohypesoft.praycoach.servicos.ServicoModoFoco
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

val CORES_TEMAS_PADRAO = listOf(
    Color(0xFFFFB74D), // Dourado / Amber
    Color(0xFF4FC3F7), // Azul Claro
    Color(0xFF81C784), // Verde Menta
    Color(0xFFBA68C8), // Violeta
    Color(0xFFE57373), // Coral
    Color(0xFF4DB6AC), // Ciano
    Color(0xFFFF8A65)  // Laranja
)

val TEMAS_PADRAO_FALLBACK = listOf(
    TemaOracao(id = 101, titulo = "Gratidão e Louvor", descricao = "Agradeça a Deus por suas bênçãos, saúde e vitórias diárias.", versiculosOuGuias = "Salmos 100:4", categoria = "Gratidão"),
    TemaOracao(id = 102, titulo = "Família e Lar", descricao = "Interceda pela proteção, paz e união da sua família.", versiculosOuGuias = "Josué 24:15", categoria = "Intercessão"),
    TemaOracao(id = 103, titulo = "Saúde e Restauração", descricao = "Peça por cura física, mental e renovo de forças.", versiculosOuGuias = "Jeremias 17:14", categoria = "Saúde"),
    TemaOracao(id = 104, titulo = "Proteção Espiritual", descricao = "Clame por blindagem espiritual contra distrações.", versiculosOuGuias = "Salmos 91:1-2", categoria = "Proteção"),
    TemaOracao(id = 105, titulo = "Sabedoria e Propósito", descricao = "Busque discernimento para tomada de decisões.", versiculosOuGuias = "Tiago 1:5", categoria = "Direcionamento")
)

/**
 * Estado da tela de Sessão de Oração Focada com Temas Divididos por Cores e Áudio do Dispositivo.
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
    val horariosAgendados: String = "05:00,12:30,19:30",
    val musicaFundoAtiva: Boolean = false,
    val nomeMusicaSelecionada: String = "",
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
 * ViewModel que controla o ciclo de vida, seleção de áudio interno e cronômetro colorido.
 */
class SessaoOracaoViewModel(
    private val repositorioOracao: RepositorioOracao
) : ViewModel() {

    private val _estadoUi = MutableStateFlow(EstadoSessaoOracao())
    val estadoUi: StateFlow<EstadoSessaoOracao> = _estadoUi.asStateFlow()

    private var idTemaExecutandoAnterior: Long? = null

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
            val horarios = perfil?.horariosAgendados ?: "05:00,12:30,19:30"

            repositorioOracao.temasAtivos.collect { temasDoBanco ->
                val temasValidos = if (temasDoBanco.isNotEmpty()) temasDoBanco else TEMAS_PADRAO_FALLBACK

                _estadoUi.update { estado ->
                    val temasIniciais = if (estado.temasSelecionados.isNotEmpty()) estado.temasSelecionados else temasValidos
                    val tempoTotalSeg = minutosCalculados * 60
                    val segmentos = recalcularSegmentos(tempoTotalSeg, temasIniciais)
                    val temaAtual = encontrarSegmentoAtual(estado.segundsDecorridos, segmentos)

                    estado.copy(
                        duracaoMinutos = minutosCalculados,
                        tempoTotalSegundos = tempoTotalSeg,
                        tempoRestanteSegundos = if (estado.emAndamento) estado.tempoRestanteSegundos else tempoTotalSeg,
                        listaTemasDisponiveis = temasValidos,
                        temasSelecionados = temasIniciais,
                        segmentosTemas = segmentos,
                        temaAtualEmExecucao = temaAtual,
                        horariosAgendados = horarios,
                        nomeMusicaSelecionada = GerenciadorAudio.nomeMusicaSelecionada
                    )
                }
            }
        }
    }

    fun definirDuracaoMinutos(minutos: Int) {
        if (minutos > 0) {
            _estadoUi.update { estado ->
                val tempoTotalSeg = minutos * 60
                val temasUso = if (estado.temasSelecionados.isNotEmpty()) estado.temasSelecionados else estado.listaTemasDisponiveis.ifEmpty { TEMAS_PADRAO_FALLBACK }
                val segmentos = recalcularSegmentos(tempoTotalSeg, temasUso)
                val temaAtual = encontrarSegmentoAtual(estado.segundsDecorridos, segmentos)

                if (!estado.emAndamento) {
                    estado.copy(
                        duracaoMinutos = minutos,
                        tempoTotalSegundos = tempoTotalSeg,
                        tempoRestanteSegundos = tempoTotalSeg,
                        temasSelecionados = temasUso,
                        segmentosTemas = segmentos,
                        temaAtualEmExecucao = temaAtual
                    )
                } else {
                    estado.copy(
                        duracaoMinutos = minutos,
                        tempoTotalSegundos = tempoTotalSeg,
                        segmentosTemas = segmentos,
                        temaAtualEmExecucao = temaAtual
                    )
                }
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

    fun definirMusicaDoArmazenamento(contexto: Context, uri: Uri) {
        GerenciadorAudio.definirMusicaCustomizada(contexto, uri)
        _estadoUi.update {
            it.copy(
                nomeMusicaSelecionada = GerenciadorAudio.nomeMusicaSelecionada,
                musicaFundoAtiva = false
            )
        }
    }

    fun alternarMusicaFundo(contexto: Context) {
        val ativa = GerenciadorAudio.alternarMusicaFundo(contexto)
        _estadoUi.update { it.copy(musicaFundoAtiva = ativa) }
    }

    private fun recalcularSegmentos(tempoTotalSegundos: Int, temas: List<TemaOracao>): List<SegmentoTema> {
        val listaValida = if (temas.isNotEmpty()) temas else TEMAS_PADRAO_FALLBACK
        if (tempoTotalSegundos <= 0) return emptyList()

        val qtd = listaValida.size
        val duracaoPorTemaSegundos = tempoTotalSegundos / qtd

        return listaValida.mapIndexed { idx, tema ->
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

                        val decorrido = (estado.tempoTotalSegundos - restante).coerceAtLeast(0)
                        val temaAtual = encontrarSegmentoAtual(decorrido, estado.segmentosTemas)

                        // Dispara 1 bip sonoro ao mudar de tema
                        if (temaAtual != null && temaAtual.tema.id != idTemaExecutandoAnterior && idTemaExecutandoAnterior != null) {
                            GerenciadorAudio.tocarBipTrocaTema()
                        }
                        if (temaAtual != null) {
                            idTemaExecutandoAnterior = temaAtual.tema.id
                        }

                        // Dispara 3 bips sonoros e encerra a música ao finalizar o cronômetro
                        if (finalizou) {
                            GerenciadorAudio.tocarBipsFinalizacao(viewModelScope)
                            GerenciadorAudio.pararMusicaFundo()
                            salvarSessaoConclvida()
                        }

                        estado.copy(
                            tempoRestanteSegundos = restante,
                            concluida = finalizou || estado.concluida,
                            emAndamento = seModoFocoAtivoEProgredindo(restante),
                            temaAtualEmExecucao = temaAtual,
                            musicaFundoAtiva = GerenciadorAudio.musicaFundoAtiva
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
        val temasUso = if (estado.temasSelecionados.isNotEmpty()) estado.temasSelecionados else TEMAS_PADRAO_FALLBACK
        val segmentos = recalcularSegmentos(tempoTotalSeg, temasUso)
        val temaAtual = encontrarSegmentoAtual(0, segmentos)
        idTemaExecutandoAnterior = temaAtual?.tema?.id

        // Pré-carrega o anúncio AdMob antecipadamente
        GerenciadorAnuncios.preCarregarAnuncio(contexto)

        // Se uma música de fundo tiver sido selecionada do armazenamento, inicia a reprodução
        if (GerenciadorAudio.uriMusicaSelecionada != null) {
            GerenciadorAudio.iniciarMusicaFundo(contexto)
        }

        val intentServico = Intent(contexto, ServicoModoFoco::class.java).apply {
            putExtra("EXTRA_DURACAO_MINUTOS", duracaoFinalMinutos)
            putExtra("EXTRA_ID_TEMA", temaAtual?.tema?.id ?: -1L)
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
                temasSelecionados = temasUso,
                segmentosTemas = segmentos,
                temaAtualEmExecucao = temaAtual,
                musicaFundoAtiva = GerenciadorAudio.musicaFundoAtiva
            )
        }
    }

    fun encerrarSessaoELiberarAudio() {
        GerenciadorAudio.pararMusicaFundo()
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
