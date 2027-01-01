package com.nandohypesoft.praycoach.servicos

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nandohypesoft.praycoach.PrayCoachApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver que captura os alarmes agendados e a reinicialização do dispositivo (BOOT_COMPLETED).
 */
class ReceptorAlarmeOracao : BroadcastReceiver() {

    override fun onReceive(contexto: Context, intent: Intent) {
        val acao = intent.action

        if (acao == Intent.ACTION_BOOT_COMPLETED) {
            // Reagendar todos os alarmes caso o dispositivo tenha sido reiniciado
            val app = contexto.applicationContext as? PrayCoachApplication ?: return
            CoroutineScope(Dispatchers.IO).launch {
                val perfil = app.repositorioOracao.obterPerfilDireto()
                if (perfil != null && perfil.onboardingConcluido) {
                    GerenciadorNotificacoes.agendarAlarmesDeOracao(
                        contexto,
                        perfil.horariosAgendados,
                        perfil.tempoPorSessaoMinutos
                    )
                }
            }
        } else if (acao == "ACAO_DISPARAR_ALARME_ORACAO") {
            val tempoSessao = intent.getIntExtra("EXTRA_TEMPO_SESSAO", 10)
            GerenciadorNotificacoes.exibirNotificacaoOracao(contexto, tempoSessao)

            // Reagendar para o dia seguinte o mesmo horário
            val app = contexto.applicationContext as? PrayCoachApplication ?: return
            CoroutineScope(Dispatchers.IO).launch {
                val perfil = app.repositorioOracao.obterPerfilDireto()
                if (perfil != null && perfil.onboardingConcluido) {
                    GerenciadorNotificacoes.agendarAlarmesDeOracao(
                        contexto,
                        perfil.horariosAgendados,
                        perfil.tempoPorSessaoMinutos
                    )
                }
            }
        }
    }
}
