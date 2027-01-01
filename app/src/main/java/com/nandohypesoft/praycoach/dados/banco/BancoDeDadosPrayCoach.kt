package com.nandohypesoft.praycoach.dados.banco

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.nandohypesoft.praycoach.dados.dao.PerfilUsuarioDao
import com.nandohypesoft.praycoach.dados.dao.SessaoOracaoDao
import com.nandohypesoft.praycoach.dados.dao.TemaOracaoDao
import com.nandohypesoft.praycoach.dados.modelo.PerfilUsuario
import com.nandohypesoft.praycoach.dados.modelo.SessaoOracao
import com.nandohypesoft.praycoach.dados.modelo.TemaOracao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Banco de dados Room principal do aplicativo Pray Coach.
 * Opera de forma 100% offline e local no dispositivo.
 */
@Database(
    entities = [PerfilUsuario::class, TemaOracao::class, SessaoOracao::class],
    version = 1,
    exportSchema = false
)
abstract class BancoDeDadosPrayCoach : RoomDatabase() {

    abstract fun perfilUsuarioDao(): PerfilUsuarioDao
    abstract fun temaOracaoDao(): TemaOracaoDao
    abstract fun sessaoOracaoDao(): SessaoOracaoDao

    companion object {
        @Volatile
        private var INSTANCIA: BancoDeDadosPrayCoach? = null

        fun obterInstancia(contexto: Context): BancoDeDadosPrayCoach {
            return INSTANCIA ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    contexto.applicationContext,
                    BancoDeDadosPrayCoach::class.java,
                    "pray_coach_db"
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Inserção de temas iniciais ao criar o banco pela primeira vez
                            CoroutineScope(Dispatchers.IO).launch {
                                val daoTemas = obterInstancia(contexto).temaOracaoDao()
                                daoTemas.inserirTemasIniciais(temasPadrao())
                            }
                        }
                    })
                    .build()
                INSTANCIA = instancia
                instancia
            }
        }

        private fun temasPadrao(): List<TemaOracao> {
            return listOf(
                TemaOracao(
                    titulo = "Gratidão e Louvor",
                    descricao = "Agradeça a Deus por suas bênçãos, saúde, provisão e vitórias diárias.",
                    versiculosOuGuias = "Salmos 100:4 - Entrai pelas portas dele com louvor, e em seus átrios com hinos; louvai-o, e bendizei o seu nome.",
                    categoria = "Gratidão"
                ),
                TemaOracao(
                    titulo = "Família e Lar",
                    descricao = "Interceda pela proteção, paz, amor e união da sua família.",
                    versiculosOuGuias = "Josué 24:15 - Eu e a minha casa serviremos ao Senhor.",
                    categoria = "Intercessão"
                ),
                TemaOracao(
                    titulo = "Saúde e Restauração",
                    descricao = "Peça por cura física, mental, renovo de forças e saúde emocional.",
                    versiculosOuGuias = "Jeremias 17:14 - Cura-me, Senhor, e sararei; salva-me, e serei salvo; porque tu és o meu louvor.",
                    categoria = "Saúde"
                ),
                TemaOracao(
                    titulo = "Proteção Espiritual",
                    descricao = "Clame por blindagem espiritual contra distrações, angústia e tentações.",
                    versiculosOuGuias = "Salmos 91:1-2 - Aquele que habita no esconderijo do Altíssimo, à sombra do Onipotente descansará.",
                    categoria = "Proteção"
                ),
                TemaOracao(
                    titulo = "Sabedoria e Propósito",
                    descricao = "Busque discernimento para tomada de decisões no trabalho, estudos e vida pessoal.",
                    versiculosOuGuias = "Tiago 1:5 - Se algum de vós tem falta de sabedoria, peça-a a Deus, que a todos dá liberalmente.",
                    categoria = "Direcionamento"
                )
            )
        }
    }
}
