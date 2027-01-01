package com.nandohypesoft.praycoach.ui.temas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nandohypesoft.praycoach.dados.modelo.TemaOracao
import com.nandohypesoft.praycoach.dados.repositorio.RepositorioOracao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Estado da tela de Gerenciamento e Cadastro de Temas de Oração.
 */
data class EstadoTemas(
    val listaTemas: List<TemaOracao> = emptyList(),
    val temaEmEdicao: TemaOracao? = null,
    val exibindoDialogoEdicao: Boolean = false,
    val carregando: Boolean = true
)

/**
 * ViewModel responsável pelas operações de CRUD de temas de oração.
 */
class TemasViewModel(
    private val repositorioOracao: RepositorioOracao
) : ViewModel() {

    private val _estadoUi = MutableStateFlow(EstadoTemas())
    val estadoUi: StateFlow<EstadoTemas> = _estadoUi.asStateFlow()

    init {
        observarTemas()
    }

    private fun observarTemas() {
        viewModelScope.launch {
            repositorioOracao.todosOsTemas.collect { lista ->
                _estadoUi.update {
                    it.copy(listaTemas = lista, carregando = false)
                }
            }
        }
    }

    fun abrirDialogoNovoTema() {
        _estadoUi.update {
            it.copy(
                temaEmEdicao = TemaOracao(titulo = "", descricao = "", categoria = "Geral"),
                exibindoDialogoEdicao = true
            )
        }
    }

    fun abrirDialogoEditarTema(tema: TemaOracao) {
        _estadoUi.update {
            it.copy(
                temaEmEdicao = tema,
                exibindoDialogoEdicao = true
            )
        }
    }

    fun fecharDialogo() {
        _estadoUi.update {
            it.copy(exibindoDialogoEdicao = false, temaEmEdicao = null)
        }
    }

    fun salvarTema(
        titulo: String,
        descricao: String,
        versiculos: String,
        categoria: String
    ) {
        val temaAtual = _estadoUi.value.temaEmEdicao ?: return
        if (titulo.isBlank()) return

        viewModelScope.launch {
            val novoTema = temaAtual.copy(
                titulo = titulo,
                descricao = descricao,
                versiculosOuGuias = versiculos,
                categoria = categoria.ifBlank { "Geral" }
            )
            repositorioOracao.salvarTema(novoTema)
            fecharDialogo()
        }
    }

    fun deletarTema(tema: TemaOracao) {
        viewModelScope.launch {
            repositorioOracao.deletarTema(tema)
        }
    }

    fun alternarAtivo(tema: TemaOracao) {
        viewModelScope.launch {
            repositorioOracao.salvarTema(tema.copy(ativo = !tema.ativo))
        }
    }
}
