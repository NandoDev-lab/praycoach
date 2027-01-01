package com.nandohypesoft.praycoach

import android.app.Application
import com.nandohypesoft.praycoach.dados.banco.BancoDeDadosPrayCoach
import com.nandohypesoft.praycoach.dados.repositorio.RepositorioOracao

/**
 * Classe de aplicação global do Pray Coach.
 * Inicializa a instância singleton do banco de dados e repositório local.
 */
class PrayCoachApplication : Application() {

    val bancoDeDados: BancoDeDadosPrayCoach by lazy {
        BancoDeDadosPrayCoach.obterInstancia(this)
    }

    val repositorioOracao: RepositorioOracao by lazy {
        RepositorioOracao(
            perfilUsuarioDao = bancoDeDados.perfilUsuarioDao(),
            temaOracaoDao = bancoDeDados.temaOracaoDao(),
            sessaoOracaoDao = bancoDeDados.sessaoOracaoDao()
        )
    }

    override fun onCreate() {
        super.onCreate()
        instanciaApp = this
    }

    companion object {
        private lateinit var instanciaApp: PrayCoachApplication

        fun obterInstancia(): PrayCoachApplication {
            return instanciaApp
        }
    }
}
