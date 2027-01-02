package com.nandohypesoft.praycoach.servicos

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.media.MediaPlayer
import android.net.Uri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Gerenciador responsável por emitir bips sonoros em trocas de tema e tocar música de fundo durante a oração.
 */
object GerenciadorAudio {

    private var toneGenerator: ToneGenerator? = null
    private var mediaPlayerMusicaFundo: MediaPlayer? = null
    var musicaFundoAtiva: Boolean = false
        private set

    private fun obterToneGenerator(): ToneGenerator {
        if (toneGenerator == null) {
            toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
        }
        return toneGenerator!!
    }

    /**
     * Emite 1 bip sonoro ao mudar de tema no cronômetro.
     */
    fun tocarBipTrocaTema() {
        try {
            obterToneGenerator().startTone(ToneGenerator.TONE_PROP_BEEP, 250)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Emite 3 bips sonoros ao finalizar o período total de oração.
     */
    fun tocarBipsFinalizacao(escopo: CoroutineScope) {
        escopo.launch(Dispatchers.Default) {
            try {
                repeat(3) {
                    obterToneGenerator().startTone(ToneGenerator.TONE_PROP_BEEP2, 200)
                    delay(350)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Inicia a reprodução da faixa de música de fundo suave para oração.
     */
    fun iniciarMusicaFundo(contexto: Context) {
        pararMusicaFundo()
        try {
            // Utiliza um som ambiente suave gerado pelo sistema
            mediaPlayerMusicaFundo = MediaPlayer.create(contexto, android.provider.Settings.System.DEFAULT_RINGTONE_URI)
            if (mediaPlayerMusicaFundo == null) {
                mediaPlayerMusicaFundo = MediaPlayer.create(contexto, android.provider.Settings.System.DEFAULT_NOTIFICATION_URI)
            }
            mediaPlayerMusicaFundo?.isLooping = true
            mediaPlayerMusicaFundo?.setVolume(0.25f, 0.25f)
            mediaPlayerMusicaFundo?.start()
            musicaFundoAtiva = true
        } catch (e: Exception) {
            e.printStackTrace()
            musicaFundoAtiva = false
        }
    }

    /**
     * Encerra a música de fundo.
     */
    fun pararMusicaFundo() {
        try {
            if (mediaPlayerMusicaFundo?.isPlaying == true) {
                mediaPlayerMusicaFundo?.stop()
            }
            mediaPlayerMusicaFundo?.release()
            mediaPlayerMusicaFundo = null
            musicaFundoAtiva = false
        } catch (e: Exception) {
            e.printStackTrace()
            musicaFundoAtiva = false
        }
    }

    /**
     * Alterna o estado da música de fundo (ligado/desligado).
     */
    fun alternarMusicaFundo(contexto: Context): Boolean {
        if (musicaFundoAtiva) {
            pararMusicaFundo()
        } else {
            iniciarMusicaFundo(contexto)
        }
        return musicaFundoAtiva
    }
}
