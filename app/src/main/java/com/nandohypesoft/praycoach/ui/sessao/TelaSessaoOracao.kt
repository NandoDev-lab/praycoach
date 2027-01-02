package com.nandohypesoft.praycoach.ui.sessao

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nandohypesoft.praycoach.servicos.ServicoAcessibilidadeBloqueio
import com.nandohypesoft.praycoach.ui.sessao.componentes.CronometroMultiColorido

/**
 * Tela da Sessão de Oração Focada com Cronômetro Multi-Colorido Dividido por Temas.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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

    // Intercepta o botão Voltar durante a oração ativa
    BackHandler(enabled = estadoUi.emAndamento) {}

    LaunchedEffect(estadoUi.emAndamento, estadoUi.concluida) {
        if (estadoUi.emAndamento) {
            aoAtivarLockTask()
        } else if (estadoUi.concluida) {
            aoDesativarLockTask()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sessão de Oração", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (!estadoUi.emAndamento) {
                        IconButton(onClick = aoVoltar) {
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
                    // Banner do Modo Foco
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
                                contentDescription = "Foco Estrito",
                                tint = if (estadoUi.emAndamento) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (estadoUi.emAndamento)
                                    "🔒 MODO FOCO ESTRITO ATIVO: Dispositivo e apps bloqueados!"
                                else
                                    "Pronto para iniciar sua sessão de ${estadoUi.duracaoMinutos} minutos dividida por temas.",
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

                        Spacer(modifier = Modifier.height(14.dp))
                        // Atalho para Acessibilidade / Aviação
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                val acessibilidadeAtiva = ServicoAcessibilidadeBloqueio.verificarServicoAtivo(contexto)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (acessibilidadeAtiva) "✅ Bloqueio Acessibilidade: Ativo" else "⚠️ Bloqueio Acessibilidade: Desativado",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    if (!acessibilidadeAtiva) {
                                        OutlinedButton(
                                            onClick = { contexto.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                                        ) {
                                            Text("Ativar", fontSize = 12.sp)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedButton(
                                    onClick = { contexto.startActivity(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.AirplanemodeActive, contentDescription = "Modo Aviação", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Configurações de Modo Aviação / Internet", fontSize = 12.sp)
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
                                    text = "Você orou por ${estadoUi.temasSelecionados.size} temas com foco total durante ${estadoUi.duracaoMinutos} minutos. Seu celular foi liberado.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Botão de ação (Iniciar ou Concluir)
                if (!estadoUi.emAndamento && !estadoUi.concluida) {
                    Button(
                        onClick = {
                            aoAtivarLockTask()
                            viewModel.iniciarSessao(contexto)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Iniciar")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "INICIAR ORAÇÃO E MODO FOCO ESTRITO",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else if (estadoUi.concluida) {
                    Button(
                        onClick = {
                            aoDesativarLockTask()
                            aoVoltar()
                        },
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
}
