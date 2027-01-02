package com.nandohypesoft.praycoach.servicos

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import java.util.Locale

/**
 * Gerenciador de alteração de idioma do aplicativo em tempo de execução (Português / Inglês).
 */
object GerenciadorIdioma {

    /**
     * Altera o idioma do aplicativo para o código fornecido ("pt-BR" ou "en").
     */
    fun alterarIdioma(contexto: Context, codigoIdioma: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = contexto.getSystemService(Context.LOCALE_SERVICE) as? LocaleManager
            localeManager?.applicationLocales = LocaleList.forLanguageTags(codigoIdioma)
        } else {
            val locale = Locale.forLanguageTag(codigoIdioma)
            Locale.setDefault(locale)
            val config = contexto.resources.configuration
            config.setLocale(locale)
            contexto.resources.updateConfiguration(config, contexto.resources.displayMetrics)
        }
    }

    /**
     * Retorna o código do idioma atualmente ativo no aplicativo.
     */
    fun obterIdiomaAtual(contexto: Context): String {
        val tags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = contexto.getSystemService(Context.LOCALE_SERVICE) as? LocaleManager
            localeManager?.applicationLocales?.toLanguageTags()
        } else {
            contexto.resources.configuration.locales.toLanguageTags()
        }
        return if (!tags.isNullOrBlank() && tags.startsWith("en")) "en" else "pt-BR"
    }
}
