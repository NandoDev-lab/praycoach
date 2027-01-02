package com.nandohypesoft.praycoach.ui.sessao.componentes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nandohypesoft.praycoach.dados.modelo.SegmentoTema

/**
 * Componente Visual do Cronômetro Circular Multi-Colorido Dividido por Temas.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CronometroMultiColorido(
    tempoFormatado: String,
    duracaoTotalMinutos: Int,
    tempoTotalSegundos: Int,
    tempoRestanteSegundos: Int,
    segmentos: List<SegmentoTema>,
    segmentoAtual: SegmentoTema?,
    emAndamento: Boolean,
    modifier: Modifier = Modifier
) {
    val decorrido = (tempoTotalSegundos - tempoRestanteSegundos).coerceAtLeast(0)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        // Anel Circular Multi-Colorido
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(240.dp)
                .padding(8.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 16.dp.toPx()
                val diameter = size.minDimension - strokeWidth
                val topLeftX = (size.width - diameter) / 2f
                val topLeftY = (size.height - diameter) / 2f

                if (segmentos.isNotEmpty() && tempoTotalSegundos > 0) {
                    val gapAngle = if (segmentos.size > 1) 4f else 0f
                    val totalGapAngle = gapAngle * segmentos.size
                    val availableAngle = 360f - totalGapAngle

                    var currentStartAngle = -90f

                    segmentos.forEach { seg ->
                        val sweepAngle = (seg.duracaoSegundos.toFloat() / tempoTotalSegundos.toFloat()) * availableAngle

                        // Segmento inativo
                        drawArc(
                            color = seg.cor.copy(alpha = 0.3f),
                            startAngle = currentStartAngle,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                            topLeft = androidx.compose.ui.geometry.Offset(topLeftX, topLeftY),
                            size = androidx.compose.ui.geometry.Size(diameter, diameter)
                        )

                        // Segmento ativo
                        if (decorrido > seg.inicioSegundos) {
                            val decorridoNoSegmento = (decorrido - seg.inicioSegundos).coerceAtMost(seg.duracaoSegundos)
                            val activeSweep = (decorridoNoSegmento.toFloat() / seg.duracaoSegundos.toFloat()) * sweepAngle

                            drawArc(
                                color = seg.cor,
                                startAngle = currentStartAngle,
                                sweepAngle = activeSweep,
                                useCenter = false,
                                style = Stroke(width = strokeWidth + 3.dp.toPx(), cap = StrokeCap.Round),
                                topLeft = androidx.compose.ui.geometry.Offset(topLeftX, topLeftY),
                                size = androidx.compose.ui.geometry.Size(diameter, diameter)
                            )
                        }

                        currentStartAngle += sweepAngle + gapAngle
                    }
                } else {
                    drawArc(
                        color = Color(0xFF4FC3F7),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        topLeft = androidx.compose.ui.geometry.Offset(topLeftX, topLeftY),
                        size = androidx.compose.ui.geometry.Size(diameter, diameter)
                    )
                }
            }

            // Conteúdo Central (Relógio Dígito & Tema Ativo)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = tempoFormatado,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (segmentoAtual != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = segmentoAtual.cor,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = segmentoAtual.tema.titulo,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else {
                    Text(
                        text = if (emAndamento) "Tempo de Oração" else "$duracaoTotalMinutos min total",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Legenda dos Temas e Cores
        if (segmentos.isNotEmpty()) {
            Text(
                text = "Divisão do Tempo por Tema (${segmentos.firstOrNull()?.duracaoMinutosFormatada} cada):",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                maxItemsInEachRow = 3
            ) {
                segmentos.forEach { seg ->
                    val eAtual = segmentoAtual?.tema?.id == seg.tema.id
                    Card(
                        modifier = Modifier.padding(4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (eAtual) seg.cor.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(seg.cor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${seg.tema.titulo} (${seg.duracaoMinutosFormatada})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (eAtual) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}
