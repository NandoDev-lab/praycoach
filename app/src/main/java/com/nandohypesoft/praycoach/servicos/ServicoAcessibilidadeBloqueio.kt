package com.nandohypesoft.praycoach.servicos

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import com.nandohypesoft.praycoach.MainActivity

/**
 * Serviço de Acessibilidade responsável por bloquear estritamente a saída do aplicativo Pray Coach durante o Modo Foco.
 */
class ServicoAcessibilidadeBloqueio : AccessibilityService() {

    override fun onAccessibilityEvent(evento: AccessibilityEvent?) {
        if (evento == null) return

        if (ServicoModoFoco.modoFocoAtivo) {
            val pacoteAtual = evento.packageName?.toString() ?: return

            // Se o usuário tentar abrir qualquer outro aplicativo ou painel durante a oração
            if (pacoteAtual != packageName && !pacoteAtual.contains("inputmethod")) {
                // Executa ação para voltar ao início ou trazer a tela de oração de volta para frente imediatamente
                performGlobalAction(GLOBAL_ACTION_HOME)

                val intentFoco = Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra("ABRIR_MODO_FOCO", true)
                }
                startActivity(intentFoco)
            }
        }
    }

    override fun onInterrupt() {}

    companion object {
        fun verificarServicoAtivo(contexto: Context): Boolean {
            val servicoNome = "${contexto.packageName}/${ServicoAcessibilidadeBloqueio::class.java.canonicalName}"
            val servicosHabilitados = Settings.Secure.getString(
                contexto.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            return servicosHabilitados.contains(servicoNome)
        }
    }
}
