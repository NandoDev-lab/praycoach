package com.nandohypesoft.praycoach.servicos

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.nandohypesoft.praycoach.MainActivity
import com.nandohypesoft.praycoach.R
import java.util.Calendar

/**
 * Gerenciador responsável por criar canais de notificação, exibir alertas com botões de ação e agendar alarmes.
 */
object GerenciadorNotificacoes {

    const val CANAL_ID = "canal_oracao_praycoach"
    const val NOME_CANAL = "Lembretes de Oração"
    const val ID_NOTIFICACAO_LEMBRETE = 1001

    fun criarCanalDeNotificacao(contexto: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_ID,
                NOME_CANAL,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificações e alarmes para o horário agendado de oração."
                enableVibration(true)
            }
            val gerenciador = contexto.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            gerenciador.createNotificationChannel(canal)
        }
    }

    fun agendarAlarmesDeOracao(contexto: Context, horariosString: String, tempoPorSessaoMinutos: Int) {
        val alarmManager = contexto.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val listaHorarios = horariosString.split(",").map { it.trim() }.filter { it.isNotBlank() }

        listaHorarios.forEachIndexed { index, horarioStr ->
            val partes = horarioStr.split(":")
            if (partes.size == 2) {
                val hora = partes[0].toIntOrNull() ?: 0
                val minuto = partes[1].toIntOrNull() ?: 0

                val calendarioAlarme = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hora)
                    set(Calendar.MINUTE, minuto)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)

                    if (timeInMillis <= System.currentTimeMillis()) {
                        add(Calendar.DAY_OF_YEAR, 1)
                    }
                }

                val intent = Intent(contexto, ReceptorAlarmeOracao::class.java).apply {
                    action = "ACAO_DISPARAR_ALARME_ORACAO"
                    putExtra("EXTRA_TEMPO_SESSAO", tempoPorSessaoMinutos)
                    putExtra("EXTRA_HORARIO_STR", horarioStr)
                }

                val pendingIntent = PendingIntent.getBroadcast(
                    contexto,
                    index + 2000,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendarioAlarme.timeInMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        calendarioAlarme.timeInMillis,
                        pendingIntent
                    )
                }
            }
        }
    }

    fun exibirNotificacaoOracao(contexto: Context, tempoPorSessaoMinutos: Int) {
        criarCanalDeNotificacao(contexto)

        val intentIniciarModoFoco = Intent(contexto, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("ABRIR_MODO_FOCO", true)
            putExtra("INICIAR_SESSAO_AUTOMATICA", true)
            putExtra("TEMPO_MINUTOS", tempoPorSessaoMinutos)
            putExtra("CANCELAR_NOTIFICACAO", true)
        }

        val pendingIntentAcao = PendingIntent.getActivity(
            contexto,
            100,
            intentIniciarModoFoco,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacao = NotificationCompat.Builder(contexto, CANAL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Hora da Sua Oração! 🙏")
            .setContentText("Sua sessão de $tempoPorSessaoMinutos minutos está pronta. Clique abaixo para iniciar no modo foco.")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntentAcao)
            .setFullScreenIntent(pendingIntentAcao, true)
            .addAction(
                R.mipmap.ic_launcher,
                "▶ INICIAR ORAÇÃO (MODO FOCO)",
                pendingIntentAcao
            )
            .build()

        val gerenciador = contexto.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        gerenciador.notify(ID_NOTIFICACAO_LEMBRETE, notificacao)
    }

    fun cancelarNotificacaoLembrete(contexto: Context) {
        val gerenciador = contexto.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        gerenciador.cancel(ID_NOTIFICACAO_LEMBRETE)
    }
}
