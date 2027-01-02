package com.nandohypesoft.praycoach.servicos

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.nandohypesoft.praycoach.MainActivity
import com.nandohypesoft.praycoach.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/**
 * Serviço em primeiro plano responsável por manter o Modo Foco estrito ativado.
 */
class ServicoModoFoco : Service() {

    private val escopoServico = CoroutineScope(Dispatchers.Main + Job())
    private var jobMonitoramento: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val duracaoMinutos = intent?.getIntExtra("EXTRA_DURACAO_MINUTOS", 10) ?: 10
        val idTema = intent?.getLongExtra("EXTRA_ID_TEMA", -1L) ?: -1L

        iniciarModoFocoEmPrimeiroPlano(duracaoMinutos, idTema)
        iniciarMonitoramentoBloqueio(duracaoMinutos)

        return START_NOT_STICKY
    }

    private fun iniciarModoFocoEmPrimeiroPlano(duracaoMinutos: Int, idTema: Long) {
        modoFocoAtivo = true
        tempoRestanteSegundos.value = duracaoMinutos * 60

        val gerenciadorNotificacao = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_FOCO_ID,
                "Modo Foco em Oração",
                NotificationManager.IMPORTANCE_LOW
            )
            gerenciadorNotificacao.createNotificationChannel(canal)
        }

        val intentSessao = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            putExtra("ABRIR_MODO_FOCO", true)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intentSessao,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacao: Notification = NotificationCompat.Builder(this, CANAL_FOCO_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🔒 Pray Coach: Modo Foco Estrito Ativo")
            .setContentText("Dispositivo e aplicativos bloqueados para oração.")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setContentIntent(pendingIntent)
            .build()

        startForeground(ID_NOTIFICACAO_FOCO, notificacao)

        // Ativa o Modo Não Perturbe total se tiver permissão
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && gerenciadorNotificacao.isNotificationPolicyAccessGranted) {
            gerenciadorNotificacao.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_NONE)
        }
    }

    private fun iniciarMonitoramentoBloqueio(duracaoMinutos: Int) {
        jobMonitoramento?.cancel()
        jobMonitoramento = escopoServico.launch {
            val tempoTotalSegundos = duracaoMinutos * 60
            var segundosDecorridos = 0

            while (segundosDecorridos < tempoTotalSegundos && modoFocoAtivo) {
                delay(1000)
                segundosDecorridos++
                val restante = tempoTotalSegundos - segundosDecorridos
                tempoRestanteSegundos.value = restante

                verificarERecuperarFocoEstrito()
            }

            finalizarModoFoco()
        }
    }

    private fun verificarERecuperarFocoEstrito() {
        if (!modoFocoAtivo) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val tempoAtual = System.currentTimeMillis()
            val stats = usm.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                tempoAtual - 3000,
                tempoAtual
            )
            if (!stats.isNullOrEmpty()) {
                val appMaisRecente = stats.maxByOrNull { it.lastTimeUsed }
                if (appMaisRecente != null && appMaisRecente.packageName != packageName) {
                    val intentRedirecionar = Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        putExtra("ABRIR_MODO_FOCO", true)
                    }
                    startActivity(intentRedirecionar)
                }
            }
        }
    }

    private fun finalizarModoFoco() {
        modoFocoAtivo = false

        val gerenciadorNotificacao = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && gerenciadorNotificacao.isNotificationPolicyAccessGranted) {
            gerenciadorNotificacao.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
        }

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        modoFocoAtivo = false
        jobMonitoramento?.cancel()
        super.onDestroy()
    }

    companion object {
        const val CANAL_FOCO_ID = "canal_modo_foco_praycoach"
        const val ID_NOTIFICACAO_FOCO = 2002

        var modoFocoAtivo: Boolean = false
            private set

        val tempoRestanteSegundos = MutableStateFlow(0)

        fun verificarModoAviaoAtivo(contexto: Context): Boolean {
            return try {
                Settings.Global.getInt(contexto.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
            } catch (e: Exception) {
                false
            }
        }
    }
}
