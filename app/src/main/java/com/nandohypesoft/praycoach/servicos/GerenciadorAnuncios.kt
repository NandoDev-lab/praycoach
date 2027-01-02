package com.nandohypesoft.praycoach.servicos

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

/**
 * Gerenciador de Anúncios Recompensados (Rewarded Ads) com AdMob.
 */
object GerenciadorAnuncios {

    // ID de teste oficial do Google para Anúncios Recompensados (Rewarded Ads)
    private const val ID_BLOCO_ANUNCIO_RECOMPENSADO_TESTE = "ca-app-pub-3940256099942544/5224354917"

    private var anuncioRecompensado: RewardedAd? = null
    private var inicializado = false

    fun inicializar(contexto: Context) {
        if (!inicializado) {
            MobileAds.initialize(contexto) {}
            inicializado = true
        }
    }

    fun carregarEExibirAnuncioRecompensado(
        activity: Activity,
        aoConcluir: (recompensado: Boolean) -> Unit
    ) {
        inicializar(activity)

        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(
            activity,
            ID_BLOCO_ANUNCIO_RECOMPENSADO_TESTE,
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    anuncioRecompensado = ad
                    ad.show(activity) { rewardItem ->
                        aoConcluir(true)
                    }
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    anuncioRecompensado = null
                    // Se falhar ao carregar o anúncio, chama o callback para não travar o usuário
                    aoConcluir(false)
                }
            }
        )
    }
}
