package com.nandohypesoft.praycoach.ui.temas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nandohypesoft.praycoach.dados.modelo.TemaOracao

/**
 * Tela de Gerenciamento e Cadastro de Temas para Direcionamento da Oração.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaGerenciadorTemas(
    viewModel: TemasViewModel,
    aoVoltar: () -> Unit
) {
    val estadoUi by viewModel.estadoUi.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Temas de Oração", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.abrirDialogoNovoTema() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Novo Tema")
            }
        }
    ) { preenchimento ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(preenchimento)
        ) {
            if (estadoUi.carregando) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (estadoUi.listaTemas.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nenhum tema cadastrado ainda.\nClique no botão + para cadastrar um novo tema.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(estadoUi.listaTemas, key = { it.id }) { tema ->
                        ItemCardTema(
                            tema = tema,
                            aoEditar = { viewModel.abrirDialogoEditarTema(tema) },
                            aoDeletar = { viewModel.deletarTema(tema) },
                            aoAlternarAtivo = { viewModel.alternarAtivo(tema) }
                        )
                    }
                }
            }
        }
    }

    if (estadoUi.exibindoDialogoEdicao) {
        DialogoEdicaoTema(
            tema = estadoUi.temaEmEdicao,
            aoSalvar = { titulo, desc, vers, cat ->
                viewModel.salvarTema(titulo, desc, vers, cat)
            },
            aoCancelar = { viewModel.fecharDialogo() }
        )
    }
}

@Composable
private fun ItemCardTema(
    tema: TemaOracao,
    aoEditar: () -> Unit,
    aoDeletar: () -> Unit,
    aoAlternarAtivo: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (tema.ativo) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surfaceContainerLowest
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tema.titulo,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = aoEditar) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar Tema")
                    }
                    IconButton(onClick = aoDeletar) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Deletar Tema",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            SuggestionChip(
                onClick = {},
                label = { Text(tema.categoria) }
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tema.descricao,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (tema.versiculosOuGuias.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Versículos / Guias:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = tema.versiculosOuGuias,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun DialogoEdicaoTema(
    tema: TemaOracao?,
    aoSalvar: (titulo: String, descricao: String, versiculos: String, categoria: String) -> Unit,
    aoCancelar: () -> Unit
) {
    var titulo by remember { mutableStateOf(tema?.titulo ?: "") }
    var descricao by remember { mutableStateOf(tema?.descricao ?: "") }
    var versiculos by remember { mutableStateOf(tema?.versiculosOuGuias ?: "") }
    var categoria by remember { mutableStateOf(tema?.categoria ?: "Geral") }

    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text(if (tema?.id == 0L) "Novo Tema de Oração" else "Editar Tema") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título do Tema") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = categoria,
                    onValueChange = { categoria = it },
                    label = { Text("Categoria (ex: Gratidão, Família, Saúde)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descricao,
                    onValueChange = { descricao = it },
                    label = { Text("Descrição e Objetivos da Oração") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                OutlinedTextField(
                    value = versiculos,
                    onValueChange = { versiculos = it },
                    label = { Text("Versículos Bíblicos ou Pontos de Foco") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { aoSalvar(titulo, descricao, versiculos, categoria) },
                enabled = titulo.isNotBlank()
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = aoCancelar) {
                Text("Cancelar")
            }
        }
    )
}
