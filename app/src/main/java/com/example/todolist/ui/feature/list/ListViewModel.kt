package com.example.todolist.ui.feature.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.ToDoRepository
import com.example.todolist.navigation.addEditRoute
import com.example.todolist.ui.UiEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ListViewModel(
    private val repository: ToDoRepository
) : ViewModel() {

    val todos = repository.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onEvent(event: ListEvent) {
        when (event) {
            is ListEvent.Delete -> {
                delete(event.id)
            }
            is ListEvent.CompletedChanged -> {
                completedChanged(event.id, event.isCompleted)
            }
            is ListEvent.AddEdit -> {
                addEdit(event.id)
            }
        }
    }

    private fun delete(id: Long) {
        viewModelScope.launch {
            _uiEvent.send(UiEvent.ShowSnackbar("Iten deleted"))
            repository.delete(id)
        }
    }

    private fun completedChanged(id: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateCompleted(id = id, isCompleted = isCompleted)
        }
    }

    private fun addEdit(id: Long?) {
        viewModelScope.launch {
            _uiEvent.send(UiEvent.Navigate(addEditRoute(id)))
        }
    }
}