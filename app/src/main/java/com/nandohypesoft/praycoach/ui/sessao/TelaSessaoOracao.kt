package com.nandohypesoft.praycoach.ui.sessao

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nandohypesoft.praycoach.ui.sessao.componentes.CronometroMultiColorido
import com.nandohypesoft.praycoach.ui.sessao.componentes.DialogoMonetizacaoOpcional

/**
 * Tela da Sessão de Oração Focada com Cronômetro Multi-Colorido, Música Persistida e Validação de Horário Agendado.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaSessaoOracao(
    viewModel: SessaoOracaoViewModel,
    aoVoltar: () -> Unit,
    aoAtivarLockTask: () -> Unit = {},
    aoDesativarLockTask: () -> Unit = {}
) {
    val estadoUi by viewModel.estadoUi.collectAsState()
    val contexto = LocalContext.current
    val temaAtual = estadoUi.temaAtualEmExecucao?.tema
    var exibindoModalMonetizacao by remember { mutableStateOf(false) }

    val lancarSeletorAudio = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.definirMusicaDoArmazenamento(contexto, uri)
        }
    }

    BackHandler(enabled = estadoUi.emAndamento) {}

    LaunchedEffect(estadoUi.emAndamento, estadoUi.concluida) {
        if (estadoUi.emAndamento) {
            aoAtivarLockTask()
        } else if (estadoUi.concluida) {
            aoDesativarLockTask()
            exibindoModalMonetizacao = true
        }
    }

    val executarVoltarSeguro = {
        viewModel.encerrarSessaoELiberarAudio()
        aoDesativarLockTask()
        aoVoltar()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sessão de Oração", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (!estadoUi.emAndamento) {
                        IconButton(onClick = { executarVoltarSeguro() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                        }
                    }
                }
            )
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
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Banner Informativo da Fixação de Tela
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (estadoUi.emAndamento) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Tela Fixada",
                                tint = if (estadoUi.emAndamento) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (estadoUi.emAndamento)
                                    "🔒 TELA FIXADA: Permaneça focado. A tela será liberada assim que o tempo de oração expirar."
                                else
                                    "Sua sessão de ${estadoUi.duracaoMinutos} minutos está pronta. Clique abaixo para iniciar no horário cadastrado.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (estadoUi.emAndamento) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Cronômetro Circular Multi-Colorido Dividido por Temas
                    CronometroMultiColorido(
                        tempoFormatado = estadoUi.tempoFormatado,
                        duracaoTotalMinutos = estadoUi.duracaoMinutos,
                        tempoTotalSegundos = estadoUi.tempoTotalSegundos,
                        tempoRestanteSegundos = estadoUi.tempoRestanteSegundos,
                        segmentos = estadoUi.segmentosTemas,
                        segmentoAtual = estadoUi.temaAtualEmExecucao,
                        emAndamento = estadoUi.emAndamento
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Seção de Seleção e Controle de Música do Armazenamento Interno Persistida
                    if (!estadoUi.emAndamento && !estadoUi.concluida) {
                        OutlinedButton(
                            onClick = { lancarSeletorAudio.launch("audio/*") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = "Escolher Áudio")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (estadoUi.nomeMusicaSelecionada.isNotBlank())
                                    "🎵 Alterar Música: ${estadoUi.nomeMusicaSelecionada}"
                                else
                                    "📁 ESCOLHER MÚSICA DO DISPOSITIVO",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Botão para Ativar/Desativar Música de Fundo
                    if (estadoUi.nomeMusicaSelecionada.isNotBlank() || estadoUi.emAndamento) {
                        OutlinedButton(
                            onClick = { viewModel.alternarMusicaFundo(contexto) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = if (estadoUi.musicaFundoAtiva) Icons.Default.MusicNote else Icons.Default.MusicOff,
                                contentDescription = "Música de Fundo",
                                tint = if (estadoUi.musicaFundoAtiva) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (estadoUi.musicaFundoAtiva)
                                    "🎵 Música: ATIVA (${estadoUi.nomeMusicaSelecionada.ifBlank { "Áudio Selecionado" }})"
                                else
                                    "🔇 Música de Fundo: DESATIVADA",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Card do Tema Ativo no Momento
                    if (temaAtual != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = estadoUi.temaAtualEmExecucao?.cor?.copy(alpha = 0.25f) ?: MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = "Tema Atual",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Tema em Foco Agora: ${temaAtual.titulo}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = temaAtual.descricao,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (temaAtual.versiculosOuGuias.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "📖 Direcionamento Bíblico:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = temaAtual.versiculosOuGuias,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // Seleção de Temas para incluir na Sessão (antes de iniciar)
                    if (!estadoUi.emAndamento && !estadoUi.concluida) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Selecione os Temas para Esta Sessão:",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "O tempo total (${estadoUi.duracaoMinutos} min) será dividido igualmente pelas cores dos temas escolhidos.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                estadoUi.listaTemasDisponiveis.forEach { tema ->
                                    val selecionado = estadoUi.temasSelecionados.any { it.id == tema.id }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.alternarSelecaoTema(tema) }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = selecionado,
                                            onCheckedChange = { viewModel.alternarSelecaoTema(tema) }
                                        )
                                        Text(
                                            text = tema.titulo,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (selecionado) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Card de Conclusão da Sessão
                    if (estadoUi.concluida) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Concluído",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Parabéns! Sessão Concluída! 🎉",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Você dedicou ${estadoUi.duracaoMinutos} minutos com foco total na oração. A tela do seu celular foi liberada.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Botão de Ação (Iniciar ou Voltar ao Dashboard)
                if (!estadoUi.emAndamento && !estadoUi.concluida) {
                    Button(
                        onClick = {
                            val iniciou = viewModel.tentarIniciarSessao(contexto)
                            if (iniciou) {
                                aoAtivarLockTask()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Iniciar")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "INICIAR ORAÇÃO (FIXAR TELA)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else if (estadoUi.concluida) {
                    Button(
                        onClick = { executarVoltarSeguro() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "VOLTAR AO DASHBOARD",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Diálogo de Alerta quando tenta iniciar fora do horário cadastrado
    if (estadoUi.mensagemBloqueioForaHorario != null) {
        AlertDialog(
            onDismissRequest = { viewModel.fecharMensagemBloqueio() },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = "Horário Agendado", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Horário de Oração Agendado", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = estadoUi.mensagemBloqueioForaHorario!!,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(onClick = { viewModel.fecharMensagemBloqueio() }) {
                    Text("ENTENDIDO")
                }
            }
        )
    }

    // Modal de Monetização Opcional (Anúncio Recompensado AdMob Pré-Carregado)
    if (exibindoModalMonetizacao && contexto is Activity) {
        DialogoMonetizacaoOpcional(
            activity = contexto,
            horariosAgendadosStr = estadoUi.horariosAgendados,
            aoFechar = { exibindoModalMonetizacao = false }
        )
    }
}
