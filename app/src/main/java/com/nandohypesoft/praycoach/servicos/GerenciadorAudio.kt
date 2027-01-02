package com.nandohypesoft.praycoach.servicos

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Gerenciador responsável por emitir bips sonoros e reproduzir músicas personalizadas do armazenamento interno.
 */
object GerenciadorAudio {

    private var toneGenerator: ToneGenerator? = null
    private var mediaPlayerMusicaFundo: MediaPlayer? = null

    var uriMusicaSelecionada: Uri? = null
        private set
    var nomeMusicaSelecionada: String = ""
        private set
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
     * Define o arquivo de áudio selecionado pelo usuário do armazenamento interno.
     */
    fun definirMusicaCustomizada(contexto: Context, uri: Uri) {
        try {
            // Solicita permissão persistente de leitura da URI selecionada
            val flags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            contexto.contentResolver.takePersistableUriPermission(uri, flags)
        } catch (e: Exception) {
            // Ignora se não for persistente
        }

        uriMusicaSelecionada = uri
        nomeMusicaSelecionada = extrairNomeDoArquivo(contexto, uri)
    }

    /**
     * Inicia a reprodução da música de fundo personalizada selecionada do armazenamento interno.
     */
    fun iniciarMusicaFundo(contexto: Context) {
        pararMusicaFundo()
        val uri = uriMusicaSelecionada ?: return

        try {
            mediaPlayerMusicaFundo = MediaPlayer().apply {
                setDataSource(contexto, uri)
                isLooping = true
                setVolume(0.35f, 0.35f)
                prepare()
                start()
            }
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

    private fun extrairNomeDoArquivo(contexto: Context, uri: Uri): String {
        var resultado: String? = null
        if (uri.scheme == "content") {
            val cursor = contexto.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val idx = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx != -1) {
                        resultado = it.getString(idx)
                    }
                }
            }
        }
        if (resultado == null) {
            resultado = uri.path
            val cut = resultado?.lastIndexOf('/') ?: -1
            if (cut != -1) {
                resultado = resultado?.substring(cut + 1)
            }
        }
        return resultado ?: "Áudio de Oração"
    }
}
