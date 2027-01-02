package com.nandohypesoft.praycoach

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nandohypesoft.praycoach.servicos.GerenciadorNotificacoes
import com.nandohypesoft.praycoach.ui.ProvedorViewModels
import com.nandohypesoft.praycoach.ui.dashboard.DashboardViewModel
import com.nandohypesoft.praycoach.ui.dashboard.TelaDashboard
import com.nandohypesoft.praycoach.ui.onboarding.OnboardingViewModel
import com.nandohypesoft.praycoach.ui.onboarding.TelaOnboarding
import com.nandohypesoft.praycoach.ui.sessao.SessaoOracaoViewModel
import com.nandohypesoft.praycoach.ui.sessao.TelaSessaoOracao
import com.nandohypesoft.praycoach.ui.temas.TelaGerenciadorTemas
import com.nandohypesoft.praycoach.ui.temas.TemasViewModel
import com.nandohypesoft.praycoach.ui.theme.PrayCoachTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Activity principal do aplicativo Pray Coach.
 * Gerencia a solicitação de permissões de notificação, cancelamento do lembrete, modo foco e navegação.
 */
class MainActivity : ComponentActivity() {

    private val solicitarPermissaoNotificacao = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        verificarESolicitarPermissaoNotificacao()
        processarIntentNotificacao(intent)

        val app = application as PrayCoachApplication
        val repositorio = app.repositorioOracao
        val factory = ProvedorViewModels(repositorio)

        val abrirModoFocoDireto = intent.getBooleanExtra("ABRIR_MODO_FOCO", false)
        val iniciarSessaoAutomatica = intent.getBooleanExtra("INICIAR_SESSAO_AUTOMATICA", false)
        val tempoMinutosExtra = intent.getIntExtra("TEMPO_MINUTOS", -1)

        setContent {
            PrayCoachTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var carregandoPerfil by remember { mutableStateOf(true) }
                    var onboardingConcluido by remember { mutableStateOf(false) }

                    LaunchedEffect(Unit) {
                        withContext(Dispatchers.IO) {
                            val perfil = repositorio.obterPerfilDireto()
                            if (perfil != null && perfil.onboardingConcluido) {
                                onboardingConcluido = true
                                GerenciadorNotificacoes.agendarAlarmesDeOracao(
                                    this@MainActivity,
                                    perfil.horariosAgendados,
                                    perfil.tempoPorSessaoMinutos
                                )
                            } else {
                                onboardingConcluido = false
                            }
                        }
                        carregandoPerfil = false
                    }

                    if (carregandoPerfil) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        val navController = rememberNavController()
                        val destinoInicial = when {
                            abrirModoFocoDireto -> "sessao"
                            !onboardingConcluido -> "onboarding"
                            else -> "dashboard"
                        }

                        NavHost(
                            navController = navController,
                            startDestination = destinoInicial
                        ) {
                            composable("onboarding") {
                                val onboardingViewModel: OnboardingViewModel = viewModel(factory = factory)
                                TelaOnboarding(
                                    viewModel = onboardingViewModel,
                                    aoConcluirOnboarding = {
                                        navController.navigate("dashboard") {
                                            popUpTo("onboarding") { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable("dashboard") {
                                val dashboardViewModel: DashboardViewModel = viewModel(factory = factory)
                                TelaDashboard(
                                    viewModel = dashboardViewModel,
                                    aoIniciarSessao = { navController.navigate("sessao") },
                                    aoAbrirGerenciadorTemas = { navController.navigate("temas") },
                                    aoAbrirConfiguracoes = { navController.navigate("onboarding") }
                                )
                            }

                            composable("sessao") {
                                val sessaoViewModel: SessaoOracaoViewModel = viewModel(factory = factory)
                                LaunchedEffect(tempoMinutosExtra) {
                                    if (tempoMinutosExtra > 0) {
                                        sessaoViewModel.definirDuracaoMinutos(tempoMinutosExtra)
                                    }
                                    if (iniciarSessaoAutomatica) {
                                        sessaoViewModel.iniciarSessao(
                                            this@MainActivity,
                                            if (tempoMinutosExtra > 0) tempoMinutosExtra else null
                                        )
                                    }
                                }
                                TelaSessaoOracao(
                                    viewModel = sessaoViewModel,
                                    aoVoltar = {
                                        desativarBloqueioEstritoLockTask()
                                        navController.popBackStack()
                                    },
                                    aoAtivarLockTask = { ativarBloqueioEstritoLockTask() },
                                    aoDesativarLockTask = { desativarBloqueioEstritoLockTask() }
                                )
                            }

                            composable("temas") {
                                val temasViewModel: TemasViewModel = viewModel(factory = factory)
                                TelaGerenciadorTemas(
                                    viewModel = temasViewModel,
                                    aoVoltar = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        processarIntentNotificacao(intent)
    }

    private fun processarIntentNotificacao(intent: Intent?) {
        if (intent != null && intent.getBooleanExtra("CANCELAR_NOTIFICACAO", false)) {
            GerenciadorNotificacoes.cancelarNotificacaoLembrete(this)
        }
    }

    fun ativarBloqueioEstritoLockTask() {
        try {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            startLockTask()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun desativarBloqueioEstritoLockTask() {
        try {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            stopLockTask()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun verificarESolicitarPermissaoNotificacao() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                solicitarPermissaoNotificacao.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
