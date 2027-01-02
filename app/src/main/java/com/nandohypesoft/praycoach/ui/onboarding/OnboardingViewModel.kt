package com.nandohypesoft.praycoach.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nandohypesoft.praycoach.dados.modelo.PerfilUsuario
import com.nandohypesoft.praycoach.dados.repositorio.RepositorioOracao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Estado da tela de Onboarding/Questionário e Relatório de Progressão.
 */
data class EstadoOnboarding(
    val etapaAtual: Int = 0,
    val nomeUsuario: String = "",
    val objetivosSelecionados: List<String> = emptyList(),
    val momentosSelecionados: List<String> = emptyList(),
    val areasSelecionadas: List<String> = emptyList(),
    val objetivoMinutosDiarios: Int = 30,
    val frequenciaDiaria: Int = 3,
    val horariosAgendados: List<String> = listOf("05:00", "12:30", "19:30"),
    val incrementoMinutosPorSessao: Int = 5,
    val diasPlanoProgressao: Int = 30,
    val onboardingConcluido: Boolean = false
) {
    // Minutos iniciais por sessão
    val tempoPorSessaoMinutos: Int
        get() = if (frequenciaDiaria > 0) objetivoMinutosDiarios / frequenciaDiaria else objetivoMinutosDiarios

    // Incremento diário total (incremento por sessão * frequência de sessões no dia)
    val incrementoDiarioTotal: Int
        get() = incrementoMinutosPorSessao * frequenciaDiaria

    // Total de minutos adicionais acumulados ao longo do plano
    val totalMinutosAdicionaisNoPlano: Int
        get() = incrementoDiarioTotal * diasPlanoProgressao

    // Formatação em Horas e Minutos do total acumulado (ex: 450 min -> 7h 30m)
    val totalHorasAdicionaisFormatado: String
        get() {
            val horas = totalMinutosAdicionaisNoPlano / 60
            val minutosRestantes = totalMinutosAdicionaisNoPlano % 60
            return if (minutosRestantes > 0) "${horas}h ${minutosRestantes}min" else "${horas}h"
        }

    // Tempo por sessão no último dia do plano
    val tempoFinalPorSessao: Int
        get() = tempoPorSessaoMinutos + (incrementoMinutosPorSessao * diasPlanoProgressao)

    // Tempo total diário de oração no último dia do plano
    val tempoFinalDiarioTotal: Int
        get() = tempoFinalPorSessao * frequenciaDiaria

    // Data de término do plano
    val dataFinalFormatada: String
        get() {
            val cal = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, diasPlanoProgressao)
            }
            return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.time)
        }
}

/**
 * ViewModel responsável pela lógica do questionário, plano de progressão e salvamento do perfil.
 */
class OnboardingViewModel(
    private val repositorioOracao: RepositorioOracao
) : ViewModel() {

    private val _estadoUi = MutableStateFlow(EstadoOnboarding())
    val estadoUi: StateFlow<EstadoOnboarding> = _estadoUi.asStateFlow()

    fun atualizarNome(novoNome: String) {
        _estadoUi.update { it.copy(nomeUsuario = novoNome) }
    }

    fun alternarObjetivo(objetivo: String) {
        _estadoUi.update { estado ->
            val listaAtual = estado.objetivosSelecionados.toMutableList()
            if (listaAtual.contains(objetivo)) {
                listaAtual.remove(objetivo)
            } else {
                listaAtual.add(objetivo)
            }
            estado.copy(objetivosSelecionados = listaAtual)
        }
    }

    fun alternarMomento(momento: String) {
        _estadoUi.update { estado ->
            val listaAtual = estado.momentosSelecionados.toMutableList()
            if (listaAtual.contains(momento)) {
                listaAtual.remove(momento)
            } else {
                listaAtual.add(momento)
            }
            estado.copy(momentosSelecionados = listaAtual)
        }
    }

    fun alternarArea(area: String) {
        _estadoUi.update { estado ->
            val listaAtual = estado.areasSelecionadas.toMutableList()
            if (listaAtual.contains(area)) {
                listaAtual.remove(area)
            } else {
                listaAtual.add(area)
            }
            estado.copy(areasSelecionadas = listaAtual)
        }
    }

    fun atualizarObjetivoMinutos(minutos: Int) {
        _estadoUi.update { it.copy(objetivoMinutosDiarios = minutos) }
    }

    fun atualizarFrequenciaDiaria(frequencia: Int) {
        _estadoUi.update { estado ->
            val novosHorarios = when (frequencia) {
                1 -> listOf("07:00")
                2 -> listOf("07:00", "19:00")
                3 -> listOf("05:00", "12:30", "19:30")
                4 -> listOf("06:00", "12:00", "18:00", "22:00")
                else -> List(frequencia) { idx -> "${8 + idx * 4}:00" }
            }
            estado.copy(
                frequenciaDiaria = frequencia,
                horariosAgendados = novosHorarios
            )
        }
    }

    fun atualizarIncrementoMinutosPorSessao(incremento: Int) {
        _estadoUi.update { it.copy(incrementoMinutosPorSessao = incremento) }
    }

    fun atualizarDiasPlanoProgressao(dias: Int) {
        _estadoUi.update { it.copy(diasPlanoProgressao = dias) }
    }

    fun atualizarHorarioItem(posicao: Int, novoHorario: String) {
        _estadoUi.update { estado ->
            val listaHorarios = estado.horariosAgendados.toMutableList()
            if (posicao in listaHorarios.indices) {
                listaHorarios[posicao] = novoHorario
            }
            estado.copy(horariosAgendados = listaHorarios)
        }
    }

    fun avancarEtapa() {
        _estadoUi.update { it.copy(etapaAtual = it.etapaAtual + 1) }
    }

    fun voltarEtapa() {
        _estadoUi.update { it.copy(etapaAtual = (it.etapaAtual - 1).coerceAtLeast(0)) }
    }

    fun concluirEIniciarPlano(aoConcluir: () -> Unit) {
        viewModelScope.launch {
            val estado = _estadoUi.value
            val stringRespostas = "Objetivos: ${estado.objetivosSelecionados.joinToString()}; Momentos: ${estado.momentosSelecionados.joinToString()}; Areas: ${estado.areasSelecionadas.joinToString()}"
            val perfil = PerfilUsuario(
                id = 1,
                nome = estado.nomeUsuario.ifBlank { "Praticante de Oração" },
                objetivoMinutosDiarios = estado.objetivoMinutosDiarios,
                frequenciaDiaria = estado.frequenciaDiaria,
                tempoPorSessaoMinutos = estado.tempoPorSessaoMinutos,
                horariosAgendados = estado.horariosAgendados.joinToString(","),
                respostasQuestionario = stringRespostas,
                onboardingConcluido = true,
                incrementoMinutosPorSessao = estado.incrementoMinutosPorSessao,
                diasPlanoProgressao = estado.diasPlanoProgressao,
                dataInicioPlano = System.currentTimeMillis()
            )
            repositorioOracao.salvarPerfil(perfil)
            _estadoUi.update { it.copy(onboardingConcluido = true) }
            aoConcluir()
        }
    }
}
