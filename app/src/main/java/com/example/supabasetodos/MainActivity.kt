package com.example.supabasetodos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    TodoList()
                }
            }
        }
    }
}

@Composable
fun TodoList(
    repository: TodoRepository = remember { TodoRepository() },
) {
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<TodoItem>>(emptyList()) }
    var newName by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    fun refresh() {
        scope.launch {
            isLoading = true
            error = null
            runCatching { repository.listTodos() }
                .onSuccess { items = it }
                .onFailure { error = it.message ?: "Falha ao carregar tarefas." }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        refresh()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Supabase Todos",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                modifier = Modifier.weight(1f),
                label = { Text("Nova tarefa") },
                singleLine = true,
            )
            Button(
                enabled = newName.isNotBlank(),
                onClick = {
                    val name = newName
                    newName = ""
                    scope.launch {
                        error = null
                        runCatching { repository.addTodo(name) }
                            .onSuccess { refresh() }
                            .onFailure { error = it.message ?: "Falha ao adicionar tarefa." }
                    }
                },
            ) {
                Text("Adicionar")
            }
        }

        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        if (isLoading) {
            CircularProgressIndicator()
        } else if (items.isEmpty()) {
            Text("Nenhuma tarefa encontrada.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items, key = { it.id }) { item ->
                    TodoRow(
                        item = item,
                        onRename = { name ->
                            scope.launch {
                                error = null
                                runCatching { repository.renameTodo(item.id, name) }
                                    .onSuccess { refresh() }
                                    .onFailure { error = it.message ?: "Falha ao atualizar tarefa." }
                            }
                        },
                        onDelete = {
                            scope.launch {
                                error = null
                                runCatching { repository.deleteTodo(item.id) }
                                    .onSuccess { refresh() }
                                    .onFailure { error = it.message ?: "Falha ao excluir tarefa." }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun TodoRow(
    item: TodoItem,
    onRename: (String) -> Unit,
    onDelete: () -> Unit,
) {
    var isEditing by remember(item.id) { mutableStateOf(false) }
    var draftName by remember(item.id, item.name) { mutableStateOf(item.name) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
        ) {
            if (isEditing) {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Spacer(modifier = Modifier.height(8.dp))
            } else {
                Text(
                    text = item.name,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                if (isEditing) {
                    TextButton(onClick = { isEditing = false }) {
                        Text("Cancelar")
                    }
                    TextButton(
                        enabled = draftName.isNotBlank(),
                        onClick = {
                            isEditing = false
                            onRename(draftName)
                        },
                    ) {
                        Text("Salvar")
                    }
                } else {
                    TextButton(onClick = { isEditing = true }) {
                        Text("Editar")
                    }
                    TextButton(onClick = onDelete) {
                        Text("Excluir")
                    }
                }
            }
        }
    }
}
