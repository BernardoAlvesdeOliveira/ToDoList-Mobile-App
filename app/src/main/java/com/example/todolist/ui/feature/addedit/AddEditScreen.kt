package com.example.todolist.ui.feature.addedit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todolist.data.ToDoDatabaseProvider
import com.example.todolist.data.ToDoRepositoryImpl
import com.example.todolist.ui.UiEvent
import com.example.todolist.ui.theme.ToDoListTheme

@Composable
fun addEditScreen(
    id: Long?,
    navigateBack: () -> Unit,
) {

    val context = LocalContext.current.applicationContext

    val viewModel = viewModel<AddEditViewModel> {
        AddEditViewModel(
            id = id,
            repository = ToDoRepositoryImpl(
                dao = ToDoDatabaseProvider.provide(context).toDoDao
            )
        )
    }

    val title: String = viewModel.title
    val description: String? = viewModel.description

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { uiEvent ->
            when (uiEvent) {
                is UiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(
                        message = uiEvent.message
                    )
                }
                UiEvent.NavigationBack -> {
                    navigateBack()
                }
                is UiEvent.Navigate<*> -> {

                }
            }
        }
    }

    addEditContent(
        title = title,
        description = description,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent
    )
}

@Composable
fun addEditContent(
    title: String,
    description: String?,
    snackbarHostState: SnackbarHostState,
    onEvent: (AddEditEvent) -> Unit
) {
    Scaffold(

        // Criando a estrutra do botão
        floatingActionButton = {

            // Botão de salvar
            FloatingActionButton(onClick = {
                onEvent(AddEditEvent.Save)
            }) {

                // Criação do ícone do botão
                Icon(

                    // imagem vetorizada do ícone do botão
                    imageVector = Icons.Default.Check,

                    // Descrição do botão
                    contentDescription = "Save"
                )
            }
        },

        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) {
        paddingValues -> Column(
            modifier = Modifier.padding(paddingValues).padding(18.dp)
        ) {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = title,
                onValueChange = {
                    onEvent(
                        AddEditEvent.TitleChanged(it)
                    )
                },
                placeholder = {
                    Text(text = "Title")
                }
            )

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = description ?: "",
                onValueChange = {
                    onEvent(
                        AddEditEvent.DescriptionChanged(it)
                    )
                },
                placeholder = {
                    Text(text = "Description (optional)")
                }
            )
        }
    }
}

@Preview
@Composable
private fun addEditContentPreview() {
    ToDoListTheme() {
        addEditContent(
            title = "",
            description = null,
            snackbarHostState = SnackbarHostState(),
            onEvent = {}
        )
    }
}