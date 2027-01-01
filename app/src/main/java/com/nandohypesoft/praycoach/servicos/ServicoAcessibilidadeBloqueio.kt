package com.nandohypesoft.praycoach.servicos

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.nandohypesoft.praycoach.MainActivity

/**
 * Serviço de Acessibilidade que impede a navegação para outros aplicativos durante o Modo Foco em Oração.
 */
class ServicoAcessibilidadeBloqueio : AccessibilityService() {

    override fun onAccessibilityEvent(evento: AccessibilityEvent?) {
        if (evento == null) return

        if (ServicoModoFoco.modoFocoAtivo) {
            val pacoteAtual = evento.packageName?.toString() ?: return

            // Se o aplicativo aberto não for o Pray Coach nem a interface de sistema/teclado essencial
            if (pacoteAtual != packageName && !pacoteAtual.contains("inputmethod")) {
                // Redireciona imediatamente de volta para a tela de oração
                val intentFoco = Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra("ABRIR_MODO_FOCO", true)
                }
                startActivity(intentFoco)
            }
        }
    }

    override fun onInterrupt() {
        // Método exigido pela classe AccessibilityService
    }
}
