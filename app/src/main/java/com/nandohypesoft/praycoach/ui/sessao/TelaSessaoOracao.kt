package com.nandohypesoft.praycoach.ui.sessao

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nandohypesoft.praycoach.dados.modelo.TemaOracao
import com.nandohypesoft.praycoach.servicos.ServicoAcessibilidadeBloqueio

/**
 * Tela da Sessão de Oração Focada com Cronômetro e Bloqueio Estrito de Aplicativos e Internet.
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
    var menuTemasAberto by remember { mutableStateOf(false) }

    // Intercepta o botão Voltar durante o Modo Foco para impedir a saída do aplicativo
    BackHandler(enabled = estadoUi.emAndamento) {
        // Bloqueia a ação de voltar enquanto a oração estiver em andamento
    }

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
                    // Alerta de Bloqueio Estrito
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
                                    "🔒 MODO FOCO ESTRITO ATIVO: O dispositivo está bloqueado. É impossível sair do aplicativo até o término."
                                else
                                    "Pronto para iniciar sua sessão de ${estadoUi.duracaoMinutos} minutos com foco total.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (estadoUi.emAndamento) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Cronômetro circular
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(220.dp)
                            .padding(8.dp)
                    ) {
                        CircularProgressIndicator(
                            progress = { if (estadoUi.emAndamento) estadoUi.progresso else 1f },
                            modifier = Modifier.fillMaxSize(),
                            strokeWidth = 12.dp,
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = estadoUi.tempoFormatado,
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (estadoUi.emAndamento) "Tempo de Oração" else "${estadoUi.duracaoMinutos} min total",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Seletor de Tema
                    Text(
                        text = "Tema de Oração Selecionado:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !estadoUi.emAndamento) { menuTemasAberto = true },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = estadoUi.temaSelecionado?.titulo ?: "Selecione um tema",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (estadoUi.temaSelecionado != null) {
                                        Text(
                                            text = estadoUi.temaSelecionado!!.descricao,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }

                        DropdownMenu(
                            expanded = menuTemasAberto,
                            onDismissRequest = { menuTemasAberto = false }
                        ) {
                            estadoUi.listaTemasDisponiveis.forEach { tema ->
                                DropdownMenuItem(
                                    text = { Text(tema.titulo) },
                                    onClick = {
                                        viewModel.selecionarTema(tema)
                                        menuTemasAberto = false
                                    }
                                )
                            }
                        }
                    }

                    // Card com versículos e direcionamentos do tema
                    if (estadoUi.temaSelecionado != null && estadoUi.temaSelecionado!!.versiculosOuGuias.isNotBlank()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "📖 Direcionamento Bíblico:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = estadoUi.temaSelecionado!!.versiculosOuGuias,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }

                    // Atalhos para ativar Bloqueio de Acessibilidade e Modo Aviação
                    if (!estadoUi.emAndamento && !estadoUi.concluida) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "⚙️ Recursos de Bloqueio Estrito:",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                val acessibilidadeAtiva = ServicoAcessibilidadeBloqueio.verificarServicoAtivo(contexto)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (acessibilidadeAtiva) "✅ Bloqueio de Acessibilidade: Ativo" else "⚠️ Bloqueio de Acessibilidade: Desativado",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    if (!acessibilidadeAtiva) {
                                        OutlinedButton(
                                            onClick = {
                                                contexto.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                                            }
                                        ) {
                                            Text("Ativar", fontSize = 12.sp)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                OutlinedButton(
                                    onClick = {
                                        contexto.startActivity(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.AirplanemodeActive, contentDescription = "Modo Aviação", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Abrir Configurações de Modo Aviação / Internet", fontSize = 12.sp)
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
                                    text = "Você dedicou ${estadoUi.duracaoMinutos} minutos com foco total na oração. Seu uso normal do celular foi totalmente liberado.",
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
