package com.nandohypesoft.praycoach.ui.sessao.componentes

import android.app.Activity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nandohypesoft.praycoach.servicos.GerenciadorAnuncios
import java.util.Calendar

/**
 * Modal de Monetização Opcional com Anúncio Recompensado exibido ao término de cada período de oração.
 */
@Composable
fun DialogoMonetizacaoOpcional(
    activity: Activity,
    horariosAgendadosStr: String,
    aoFechar: () -> Unit
) {
    var exibindoAgradecimento by remember { mutableStateOf(false) }
    var mensagemAgradecimento by remember { mutableStateOf("") }
    var carregandoAnuncio by remember { mutableStateOf(false) }

    val (proximoHorarioStr, tempoRestanteStr) = calcularProximoHorario(horariosAgendadosStr)

    if (exibindoAgradecimento) {
        AlertDialog(
            onDismissRequest = aoFechar,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Agradecimento",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Muito Obrigado! 🙏", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = mensagemAgradecimento,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(onClick = aoFechar) {
                    Text("OK, CONTINUAR")
                }
            }
        )
    } else {
        AlertDialog(
            onDismissRequest = aoFechar,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.VolunteerActivism,
                        contentDescription = "Abençoar App",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Abençoe o Pray Coach 🙏", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        text = "Você terminou este período de oração com a ajuda do app. Seu próximo período de oração será às $proximoHorarioStr horas daqui $tempoRestanteStr.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Poderia abençoar nosso app assistindo um anúncio?",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        carregandoAnuncio = true
                        GerenciadorAnuncios.carregarEExibirAnuncioRecompensado(activity) { recompensado ->
                            carregandoAnuncio = false
                            mensagemAgradecimento = if (recompensado) {
                                "Deus abençoe sua generosidade! Seu apoio mantém o Pray Coach ativo para abençoar mais vidas."
                            } else {
                                "Obrigado pela tentativa! Que Deus abençoe seu dia."
                            }
                            exibindoAgradecimento = true
                        }
                    },
                    enabled = !carregandoAnuncio,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (carregandoAnuncio) "Carregando..." else "SIM, ASSISTIR ANÚNCIO",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mensagemAgradecimento = "Obrigado por usar o Pray Coach! Que Deus abençoe imensamente seu dia."
                        exibindoAgradecimento = true
                    }
                ) {
                    Text("NÃO, AGORA NÃO")
                }
            }
        )
    }
}

private fun calcularProximoHorario(horariosString: String): Pair<String, String> {
    val listaHorarios = horariosString.split(",").map { it.trim() }.filter { it.isNotBlank() }
    if (listaHorarios.isEmpty()) return Pair("00:00", "00h 00min")

    val agora = Calendar.getInstance()
    val horaAtual = agora.get(Calendar.HOUR_OF_DAY)
    val minutoAtual = agora.get(Calendar.MINUTE)
    val minutosAtuaisTotais = horaAtual * 60 + minutoAtual

    var proximoHorarioEmMinutos = Int.MAX_VALUE
    var proximoHorarioStr = listaHorarios.first()

    for (horarioStr in listaHorarios) {
        val partes = horarioStr.split(":")
        if (partes.size == 2) {
            val h = partes[0].toIntOrNull() ?: 0
            val m = partes[1].toIntOrNull() ?: 0
            val minutosNoDia = h * 60 + m

            if (minutosNoDia > minutosAtuaisTotais && minutosNoDia < proximoHorarioEmMinutos) {
                proximoHorarioEmMinutos = minutosNoDia
                proximoHorarioStr = horarioStr
            }
        }
    }

    val diferencaMinutos = if (proximoHorarioEmMinutos != Int.MAX_VALUE) {
        proximoHorarioEmMinutos - minutosAtuaisTotais
    } else {
        val partesPrimeiro = proximoHorarioStr.split(":")
        val h = partesPrimeiro.getOrNull(0)?.toIntOrNull() ?: 0
        val m = partesPrimeiro.getOrNull(1)?.toIntOrNull() ?: 0
        (24 * 60 - minutosAtuaisTotais) + (h * 60 + m)
    }

    val diffHoras = diferencaMinutos / 60
    val diffMin = diferencaMinutos % 60
    val tempoRestanteFormatado = String.format("%02dh %02dmin", diffHoras, diffMin)

    return Pair(proximoHorarioStr, tempoRestanteFormatado)
}
