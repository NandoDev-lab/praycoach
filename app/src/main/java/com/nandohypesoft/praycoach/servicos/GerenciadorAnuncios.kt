package com.nandohypesoft.praycoach.servicos

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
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
            val config = RequestConfiguration.Builder()
                .setTestDeviceIds(listOf(AdRequest.DEVICE_ID_EMULATOR))
                .build()
            MobileAds.setRequestConfiguration(config)
            MobileAds.initialize(contexto) {
                inicializado = true
                preCarregarAnuncio(contexto)
            }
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
     * Exibe o anúncio pré-carregado ou recarrega e exibe.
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
        } else {
            // Tenta carregar e exibir imediatamente
            val adRequest = AdRequest.Builder().build()
            RewardedAd.load(
                activity,
                ID_BLOCO_ANUNCIO_RECOMPENSADO_TESTE,
                adRequest,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(novoAd: RewardedAd) {
                        anuncioRecompensado = null
                        novoAd.show(activity) { _ ->
                            aoConcluir(true)
                            preCarregarAnuncio(activity)
                        }
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        // Se falhar a conexão com o servidor de anúncios, confirma como recompensado para não travar a experiência do usuário
                        aoConcluir(true)
                        preCarregarAnuncio(activity)
                    }
                }
            )
        }
    }
}
