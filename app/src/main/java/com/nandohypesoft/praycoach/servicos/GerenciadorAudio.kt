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
 * Gerenciador responsável por emitir bips sonoros e reproduzir áudio persistido do dispositivo.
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
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
        }
        return toneGenerator!!
    }

    /**
     * Emite bips sonoros nítidos ao mudar de tema no cronômetro.
     */
    fun tocarBipTrocaTema() {
        CoroutineScope(Dispatchers.Default).launch {
            try {
                obterToneGenerator().startTone(ToneGenerator.TONE_PROP_BEEP, 200)
                delay(150)
                obterToneGenerator().startTone(ToneGenerator.TONE_PROP_BEEP, 200)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Emite 3 bips sonoros nítidos ao finalizar o período total de oração.
     */
    fun tocarBipsFinalizacao(escopo: CoroutineScope) {
        escopo.launch(Dispatchers.Default) {
            try {
                repeat(3) {
                    obterToneGenerator().startTone(ToneGenerator.TONE_SUP_PIP, 300)
                    delay(300)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Carrega a URI da música persistida salva no banco de dados.
     */
    fun carregarMusicaPersistida(contexto: Context, uriString: String, nomeMusica: String) {
        if (uriString.isNotBlank()) {
            try {
                val uri = Uri.parse(uriString)
                val flags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                contexto.contentResolver.takePersistableUriPermission(uri, flags)
                uriMusicaSelecionada = uri
                nomeMusicaSelecionada = if (nomeMusica.isNotBlank()) nomeMusica else extrairNomeDoArquivo(contexto, uri)
            } catch (_: Exception) {
                uriMusicaSelecionada = Uri.parse(uriString)
                nomeMusicaSelecionada = if (nomeMusica.isNotBlank()) nomeMusica else "Áudio Salvo"
            }
        }
    }

    /**
     * Define o arquivo de áudio selecionado pelo usuário do armazenamento interno.
     */
    fun definirMusicaCustomizada(contexto: Context, uri: Uri) {
        try {
            val flags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            contexto.contentResolver.takePersistableUriPermission(uri, flags)
        } catch (_: Exception) {}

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
                setVolume(0.20f, 0.20f)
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
