package com.nandohypesoft.praycoach.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nandohypesoft.praycoach.dados.repositorio.RepositorioOracao
import com.nandohypesoft.praycoach.ui.dashboard.DashboardViewModel
import com.nandohypesoft.praycoach.ui.onboarding.OnboardingViewModel
import com.nandohypesoft.praycoach.ui.sessao.SessaoOracaoViewModel
import com.nandohypesoft.praycoach.ui.temas.TemasViewModel

/**
 * Provedor Factory para instanciar as ViewModels com a dependência do RepositorioOracao.
 */
class ProvedorViewModels(
    private val repositorioOracao: RepositorioOracao
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(OnboardingViewModel::class.java) -> {
                OnboardingViewModel(repositorioOracao) as T
            }
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> {
                DashboardViewModel(repositorioOracao) as T
            }
            modelClass.isAssignableFrom(TemasViewModel::class.java) -> {
                TemasViewModel(repositorioOracao) as T
            }
            modelClass.isAssignableFrom(SessaoOracaoViewModel::class.java) -> {
                SessaoOracaoViewModel(repositorioOracao) as T
            }
            else -> throw IllegalArgumentException("Classe ViewModel desconhecida: ${modelClass.name}")
        }
    }
}
