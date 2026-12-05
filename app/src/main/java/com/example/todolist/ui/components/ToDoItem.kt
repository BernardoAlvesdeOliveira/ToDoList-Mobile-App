package com.example.todolist.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.todolist.ui.theme.ToDoListTheme
import androidx.compose.ui.Modifier
import com.example.todolist.domain.Todo
import com.example.todolist.domain.todo1
import com.example.todolist.domain.todo2
import com.example.todolist.domain.todo3

@Composable
fun ToDoItem(
    modifier: Modifier = Modifier,
    todo: Todo,

    // Paramêtros criados para manipular ações nos blocos de cada tarefa
    onCompletedChange: (Boolean) -> Unit,
    onItemClick: () -> Unit,
    onDeletedClick: () -> Unit
) {

    // Estrutura principal dos blocos
    Surface(

        // Estilização dos blocos
        onClick = onItemClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        shadowElevation = 2.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline
        )
    ) {
        // Preenchimento do conteúdo de cada bloco no formato de linha
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = todo.isCompleted,
                onCheckedChange = onCompletedChange
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Colocando o título e a descrição em formato de coluna, empilhados
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = todo.title,
                    style = MaterialTheme.typography.titleLarge
                )

                todo.description?.let {
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = todo.description,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = onDeletedClick
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete"
                )
            }
        }
    }
}

@Preview
@Composable
fun ToDoItemPreview() {
    ToDoListTheme() {
        ToDoItem(
            todo = todo1,
            onCompletedChange = {},
            onItemClick = {},
            onDeletedClick = {}
        )
    }
}

@Preview
@Composable
fun ToDoItemCompletedPreview() {
    ToDoListTheme() {
        ToDoItem(
            todo = todo2,
            onCompletedChange = {},
            onItemClick = {},
            onDeletedClick = {}
        )
    }
}