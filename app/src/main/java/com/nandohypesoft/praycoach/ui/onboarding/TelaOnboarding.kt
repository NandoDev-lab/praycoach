package com.nandohypesoft.praycoach.ui.onboarding

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nandohypesoft.praycoach.R
import com.nandohypesoft.praycoach.servicos.GerenciadorIdioma

/**
 * Tela principal do Onboarding / Questionário e Relatório de Progressão com insets e seletor de idioma.
 */
@Composable
fun TelaOnboarding(
    viewModel: OnboardingViewModel,
    aoConcluirOnboarding: () -> Unit
) {
    val estadoUi by viewModel.estadoUi.collectAsState()
    val contexto = LocalContext.current
    val idiomaAtual = GerenciadorIdioma.obterIdiomaAtual(contexto)
    val totalEtapas = 6
    val progresso = (estadoUi.etapaAtual + 1) / totalEtapas.toFloat()

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (estadoUi.etapaAtual > 0) {
                            IconButton(onClick = { viewModel.voltarEtapa() }) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                            }
                        }
                        Text(
                            text = "Configuração do Pray Coach",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }

                    // Botão Ativador / Seletor de Idioma (🌐 PT / EN)
                    TextButton(
                        onClick = {
                            val novoIdioma = if (idiomaAtual == "en") "pt-BR" else "en"
                            GerenciadorIdioma.alterarIdioma(contexto, novoIdioma)
                        }
                    ) {
                        Text(
                            text = if (idiomaAtual == "en") "🌐 EN" else "🌐 PT",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progresso },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }
        }
    ) { preenchimento ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(preenchimento)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    when (estadoUi.etapaAtual) {
                        0 -> EtapaBoasVindasENome(
                            nome = estadoUi.nomeUsuario,
                            aoMudarNome = { viewModel.atualizarNome(it) }
                        )
                        1 -> EtapaQuestionarioObjetivos(
                            objetivosSelecionados = estadoUi.objetivosSelecionados,
                            aoAlternarObjetivo = { viewModel.alternarObjetivo(it) }
                        )
                        2 -> EtapaQuestionarioMomentosEAreas(
                            momentosSelecionados = estadoUi.momentosSelecionados,
                            areasSelecionadas = estadoUi.areasSelecionadas,
                            aoAlternarMomento = { viewModel.alternarMomento(it) },
                            aoAlternarArea = { viewModel.alternarArea(it) }
                        )
                        3 -> EtapaProgressaoETempo(
                            objetivoMinutosDiarios = estadoUi.objetivoMinutosDiarios,
                            frequenciaDiaria = estadoUi.frequenciaDiaria,
                            incrementoMinutos = estadoUi.incrementoMinutosPorSessao,
                            diasPlano = estadoUi.diasPlanoProgressao,
                            aoMudarMinutos = { viewModel.atualizarObjetivoMinutos(it) },
                            aoMudarFrequencia = { viewModel.atualizarFrequenciaDiaria(it) },
                            aoMudarIncremento = { viewModel.atualizarIncrementoMinutosPorSessao(it) },
                            aoMudarDiasPlano = { viewModel.atualizarDiasPlanoProgressao(it) }
                        )
                        4 -> EtapaHorariosEPermissoes(
                            horarios = estadoUi.horariosAgendados,
                            tempoPorSessao = estadoUi.tempoPorSessaoMinutos,
                            aoMudarHorario = { pos, hr -> viewModel.atualizarHorarioItem(pos, hr) }
                        )
                        5 -> EtapaRelatorioEConfirmacao(
                            estado = estadoUi,
                            aoConfirmar = { viewModel.concluirEIniciarPlano(aoConcluirOnboarding) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Botão de Navegação Inferior
                if (estadoUi.etapaAtual < totalEtapas - 1) {
                    Button(
                        onClick = { viewModel.avancarEtapa() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.avancar),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EtapaBoasVindasENome(
    nome: String,
    aoMudarNome: (String) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.boas_vindas),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.subtitulo_boas_vindas),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(
            value = nome,
            onValueChange = aoMudarNome,
            label = { Text(stringResource(R.string.qual_seu_nome)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
private fun EtapaQuestionarioObjetivos(
    objetivosSelecionados: List<String>,
    aoAlternarObjetivo: (String) -> Unit
) {
    val opcoesObjetivos = listOf(
        "Aumentar minha intimidade com Deus",
        "Desenvolver constância e disciplina diária de oração",
        "Eliminar distrações digitais durante meu momento com Deus",
        "Orar pela minha família e entes queridos",
        "Superar a ansiedade através da espiritualidade",
        "Aprender a orar com direcionamento e temas específicos"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.objetivos_titulo),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.objetivos_subtitulo),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        opcoesObjetivos.forEach { opcao ->
            val selecionado = objetivosSelecionados.contains(opcao)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { aoAlternarObjetivo(opcao) },
                colors = CardDefaults.cardColors(
                    containerColor = if (selecionado) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = selecionado,
                        onCheckedChange = { aoAlternarObjetivo(opcao) }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = opcao, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun EtapaQuestionarioMomentosEAreas(
    momentosSelecionados: List<String>,
    areasSelecionadas: List<String>,
    aoAlternarMomento: (String) -> Unit,
    aoAlternarArea: (String) -> Unit
) {
    val opcoesMomentos = listOf(
        "Ao acordar / Início da manhã (ex: 05:00 - 07:00)",
        "Meio-dia / Pausa do almoço (ex: 12:00 - 13:00)",
        "Fim da tarde / Pôr do sol (ex: 18:00 - 19:30)",
        "Antes de dormir / Noite (ex: 21:00 - 23:00)"
    )

    val opcoesAreas = listOf(
        "Gratidão e Louvor",
        "Família e Relacionamentos",
        "Saúde e Restauração Emocional",
        "Proteção Espiritual",
        "Sabedoria no Trabalho e Estudos"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.momentos_titulo),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.momentos_subtitulo),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        opcoesMomentos.forEach { momento ->
            val selecionado = momentosSelecionados.contains(momento)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { aoAlternarMomento(momento) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = selecionado,
                    onCheckedChange = { aoAlternarMomento(momento) }
                )
                Text(text = momento, style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.areas_foco_titulo),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.areas_foco_subtitulo),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        opcoesAreas.forEach { area ->
            val selecionado = areasSelecionadas.contains(area)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { aoAlternarArea(area) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = selecionado,
                    onCheckedChange = { aoAlternarArea(area) }
                )
                Text(text = area, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun EtapaProgressaoETempo(
    objetivoMinutosDiarios: Int,
    frequenciaDiaria: Int,
    incrementoMinutos: Int,
    diasPlano: Int,
    aoMudarMinutos: (Int) -> Unit,
    aoMudarFrequencia: (Int) -> Unit,
    aoMudarIncremento: (Int) -> Unit,
    aoMudarDiasPlano: (Int) -> Unit
) {
    val opcoesTempoMinutos = listOf(15, 30, 45, 60, 90)
    val opcoesFrequencia = listOf(1, 2, 3, 4)
    val opcoesIncremento = listOf(1, 2, 5, 10)
    val opcoesDias = listOf(7, 14, 30, 60)

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.meta_diaria_titulo),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Configure quanto tempo deseja orar inicialmente e o ritmo de aumento diário:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Text(
            text = "Tempo Total Diário Inicial:",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            opcoesTempoMinutos.forEach { min ->
                val selecionado = objetivoMinutosDiarios == min
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                        .clickable { aoMudarMinutos(min) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selecionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${min}m",
                            fontWeight = FontWeight.Bold,
                            color = if (selecionado) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Frequência Diária (Vezes ao Dia):",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            opcoesFrequencia.forEach { freq ->
                val selecionado = frequenciaDiaria == freq
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                        .clickable { aoMudarFrequencia(freq) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selecionado) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${freq}x / dia",
                            fontWeight = FontWeight.Bold,
                            color = if (selecionado) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Quanto tempo adicionar a CADA período por dia?",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            opcoesIncremento.forEach { inc ->
                val selecionado = incrementoMinutos == inc
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                        .clickable { aoMudarIncremento(inc) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selecionado) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+${inc}m / período",
                            fontWeight = FontWeight.Bold,
                            color = if (selecionado) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Duração Total do Plano de Progressão:",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            opcoesDias.forEach { d ->
                val selecionado = diasPlano == d
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                        .clickable { aoMudarDiasPlano(d) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selecionado) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${d} Dias",
                            fontWeight = FontWeight.Bold,
                            color = if (selecionado) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EtapaHorariosEPermissoes(
    horarios: List<String>,
    tempoPorSessao: Int,
    aoMudarHorario: (Int, String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.horarios_notificacao_titulo),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "O Pray Coach enviará lembretes nestes horários e ativará o modo foco durante os $tempoPorSessao minutos de oração:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        horarios.forEachIndexed { index, horario ->
            OutlinedTextField(
                value = horario,
                onValueChange = { novoValor -> aoMudarHorario(index, novoValor) },
                label = { Text("Horário da ${index + 1}ª Oração do Dia (HH:mm)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                leadingIcon = {
                    Icon(Icons.Default.Schedule, contentDescription = "Horário")
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

@Composable
private fun EtapaRelatorioEConfirmacao(
    estado: EstadoOnboarding,
    aoConfirmar: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.relatorio_titulo),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = stringResource(R.string.relatorio_subtitulo),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Card de Escolhas Gerais
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.suas_escolhas),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "• Nome: ${estado.nomeUsuario.ifBlank { "Praticante" }}")
                Text(text = "• Frequência: ${estado.frequenciaDiaria}x vezes ao dia (${estado.horariosAgendados.joinToString(", ")})")
                Text(text = "• Tempo Inicial por Sessão: ${estado.tempoPorSessaoMinutos} minutos (${estado.objetivoMinutosDiarios} min/dia)")
                if (estado.areasSelecionadas.isNotEmpty()) {
                    Text(text = "• Áreas de Foco: ${estado.areasSelecionadas.joinToString(", ")}")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card de Projeção de Progresso Detalhado
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = "Projeção de Progresso",
                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.perspectiva_progresso),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Você selecionou uma progressão de +${estado.incrementoMinutosPorSessao} minutos por período de oração, sendo ${estado.frequenciaDiaria} períodos diários.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "• Aumento diário acumulado: +${estado.incrementoDiarioTotal} minutos por dia.",
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = "• Progresso total em ${estado.diasPlanoProgressao} dias (até ${estado.dataFinalFormatada}): +${estado.totalMinutosAdicionaisNoPlano} minutos de oração (${estado.totalHorasAdicionaisFormatado} adicionais!).",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "No final do plano, você estará dedicando ${estado.tempoFinalPorSessao} minutos por sessão (${estado.tempoFinalDiarioTotal} minutos totais diários) com foco total em Deus!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Botão Final de Confirmação
        Button(
            onClick = aoConfirmar,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(16.dp),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = "Iniciar")
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.comecar_plano),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
