package com.example.todolist.domain

data class Todo(
    val id: Long,
    val title: String,
    val description: String?,
    val isCompleted: Boolean
)

// fake objects
val todo1 = Todo(
    id = 1,
    title = "Todo 1",
    description = "Description for todo 1",
    isCompleted = false
)

val todo2 = Todo(
    id = 2,
    title = "Todo 2",
    description = "Description for todo 2",
    isCompleted = true
)

val todo3 = Todo(
    id = 3,
    title = "Todo 3",
    description = "Description for todo 3",
    isCompleted = true
)

val todo4 = Todo(
    id = 4,
    title = "Todo 4",
    description = "Description for todo 4",
    isCompleted = true
)

val todo5 = Todo(
    id = 5,
    title = "Todo 5",
    description = "Description for todo 5",
    isCompleted = true
)

val todo6 = Todo(
    id = 6,
    title = "Todo 6",
    description = "Description for todo 6",
    isCompleted = true
)

val todo7 = Todo(
    id = 7,
    title = "Todo 7",
    description = "Description for todo 7",
    isCompleted = true
)

val todo8 = Todo(
    id = 8,
    title = "Todo 8",
    description = "Description for todo 8",
    isCompleted = true
)

val todo9 = Todo(
    id = 9,
    title = "Todo 9",
    description = "Description for todo 9",
    isCompleted = true
)