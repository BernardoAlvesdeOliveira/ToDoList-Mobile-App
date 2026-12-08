package com.example.todolist.ui.feature.list

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.todolist.ui.theme.ToDoListTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.ui.unit.dp
import com.example.todolist.domain.Todo
import com.example.todolist.domain.todo3
import com.example.todolist.domain.todo2
import com.example.todolist.domain.todo1
import com.example.todolist.domain.todo4
import com.example.todolist.domain.todo5
import com.example.todolist.domain.todo6
import com.example.todolist.domain.todo7
import com.example.todolist.domain.todo8
import com.example.todolist.domain.todo9
import com.example.todolist.ui.components.ToDoItem
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todolist.data.ToDoDatabaseProvider
import com.example.todolist.data.ToDoRepositoryImpl
import com.example.todolist.navigation.addEditRoute
import com.example.todolist.ui.UiEvent
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.credentials.exceptions.ClearCredentialException
import com.example.todolist.auth.Auth
import kotlinx.coroutines.launch


@Composable
fun listScreen(
    navigationToAddEditScreen: (id: Long?) -> Unit,
    onLogout: () -> Unit
) {

    val credentialContext = LocalContext.current
    val context = credentialContext.applicationContext
    val viewModel = viewModel<ListViewModel> {
        ListViewModel(
            repository = ToDoRepositoryImpl(
                dao = ToDoDatabaseProvider.provide(context).toDoDao
            )
        )
    }

    val todos by viewModel.todos.collectAsState()

    val snackbarHostState = remember {
        SnackbarHostState()
    }
    val auth = remember { Auth() }
    val coroutineScope = rememberCoroutineScope()
    var isSigningOut by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { uiEvent ->
            when(uiEvent) {
                is UiEvent.Navigate<*> -> {
                    when (uiEvent.route) {
                        is addEditRoute -> {
                            navigationToAddEditScreen(uiEvent.route.id)
                        }
                    }
                }
                is UiEvent.NavigationBack -> {
                }
                is UiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(
                        message = uiEvent.message
                    )
                }
            }
        }
    }

    listContent(
        todos = todos,
        snackbarHostState = snackbarHostState,
        isSigningOut = isSigningOut,
        onLogout = {
            if (!isSigningOut) {
                coroutineScope.launch {
                    isSigningOut = true
                    try {
                        auth.signOut(credentialContext)
                    } catch (exception: ClearCredentialException) {
                        Log.e("ListScreen", "Failed to clear Google credential state", exception)
                        Toast.makeText(
                            credentialContext,
                            "A conta foi desconectada, mas não foi possível limpar as credenciais Google.",
                            Toast.LENGTH_LONG
                        ).show()
                    } finally {
                        isSigningOut = false
                        onLogout()
                    }
                }
            }
        },
        onEvent = viewModel::onEvent
    )
}

@Composable
fun listContent(
    todos: List<Todo>,
    snackbarHostState: SnackbarHostState,
    onEvent: (ListEvent) -> Unit,
    isSigningOut: Boolean = false,
    onLogout: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onLogout, enabled = !isSigningOut) {
                    Text(if (isSigningOut) "Saindo..." else "Sair")
                }
            }
        },

        // Criando a estrutra do botão principal
        floatingActionButton = {

            // Botão de "+" que fica no canto inferior direito
            FloatingActionButton(onClick = {
                onEvent(ListEvent.AddEdit(null))
            }) {

                // Criação do ícone do botão
                Icon(

                    // imagem vetorizada do ícone do botão
                    imageVector = Icons.Default.Add,

                    // Descrição do botão
                    contentDescription = "Add"
                )
            }
        },

        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) {

        /*
        * "paddingValues" é o nome atribuido ao item,
        * para que ele não precise usar "it".
        *
        * "LazyColumn" é o item responsável pela criação
        * da estrutura dos blocos das atividades.
        * */
        paddingValues -> LazyColumn(

            /*
            * Esse paramêtro "modifier" serve para dizer
            * ao Android que nós já consideramos os espaços
            * reservados do próprio android, como a barra onde
            * aparece a hora, bateria e as notificações e que ele
            * não precisa considerar novamente, assim evitando
            * espaçamentos desnecessários ou problemas de posicionamento.
            *
            * Modifier: permite modificar o comportamento visual de um componente.
            * consumeWindowInsets(): informa que determinados insets já foram considerados.
            * paddingValues: contém os valores de espaçamento recebidos do componente pai.
            * padding: Aplica efetivamente o espaçamento recebido do Scaffold.
            * */
            modifier = Modifier
                .consumeWindowInsets(paddingValues)
                .padding(paddingValues),

            contentPadding = PaddingValues(18.dp)
        ) {
            /*
            * A função "itemsIndexed" percorre a lista "todos",
            * permitindo acessar duas informações de cada elemento:
            * "index": a posição do elemento na lista.
            * "todo": os dados da tarefa naquela posição.
            * */
            itemsIndexed(todos) {
                index,
                todo -> ToDoItem(
                    todo = todo,
                    onCompletedChange = {
                        onEvent(ListEvent.CompletedChanged(todo.id, it))
                    },
                    onItemClick = {
                        onEvent(ListEvent.AddEdit(todo.id))
                    },
                    onDeletedClick = {
                        onEvent(ListEvent.Delete(todo.id))
                    }
                )

                /*
                * Nesse condicional nós fazemos com que o espaço
                * que separa os itens só seja adicionado enquanto
                * não estivermos na última tarefa.
                * */
                if (index < todos.lastIndex) {
                    Spacer(modifier = Modifier.height(18.dp))
                }
            }
        }
    }
}

@Preview
@Composable
private fun listContentPreview() {
    ToDoListTheme{
        listContent(
            todos = listOf(
                todo1,
                todo2,
                todo3,
                todo4,
                todo5,
                todo6,
                todo7,
                todo8,
                todo9
            ),
            snackbarHostState = SnackbarHostState(),
            onEvent = {}
        )
    }
}