package com.nandohypesoft.praycoach.servicos

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

/**
 * Gerenciador de Anúncios Recompensados (Rewarded Ads) com AdMob e pré-carregamento em segundo plano.
 */
object GerenciadorAnuncios {

    // ID de teste oficial do Google para Anúncios Recompensados (Rewarded Ads)
    private const val ID_BLOCO_ANUNCIO_RECOMPENSADO_TESTE = "ca-app-pub-3940256099942544/5224354917"

    private var anuncioRecompensado: RewardedAd? = null
    private var carregando = false
    private var inicializado = false

    fun inicializar(contexto: Context) {
        if (!inicializado) {
            MobileAds.initialize(contexto) {}
            inicializado = true
            preCarregarAnuncio(contexto)
        }
    }

    /**
     * Carrega o anúncio antecipadamente para que fique pronto para exibição instantânea.
     */
    fun preCarregarAnuncio(contexto: Context) {
        if (anuncioRecompensado != null || carregando) return

        carregando = true
        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(
            contexto.applicationContext,
            ID_BLOCO_ANUNCIO_RECOMPENSADO_TESTE,
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    anuncioRecompensado = ad
                    carregando = false
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    anuncioRecompensado = null
                    carregando = false
                }
            }
        )
    }

    /**
     * Exibe o anúncio pré-carregado ou recarrega caso necessário.
     */
    fun carregarEExibirAnuncioRecompensado(
        activity: Activity,
        aoConcluir: (recompensado: Boolean) -> Unit
    ) {
        inicializar(activity)

        val ad = anuncioRecompensado
        if (ad != null) {
            anuncioRecompensado = null
            ad.show(activity) { _ ->
                aoConcluir(true)
                preCarregarAnuncio(activity)
            }
        } else { // Se ainda não tiver carregado, carrega e exibe
            val adRequest = AdRequest.Builder().build()
            RewardedAd.load(
                activity,
                ID_BLOCO_ANUNCIO_RECOMPENSADO_TESTE,
                adRequest,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(novoAd: RewardedAd) {
                        novoAd.show(activity) { _ ->
                            aoConcluir(true)
                            preCarregarAnuncio(activity)
                        }
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        aoConcluir(false)
                        preCarregarAnuncio(activity)
                    }
                }
            )
        }
    }
}
