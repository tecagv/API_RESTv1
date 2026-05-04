package com.example.supabasetodos

import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TodoRepository {
    private val supabase = SupabaseClientProvider.client

    suspend fun listTodos(): List<TodoItem> = withContext(Dispatchers.IO) {
        supabase.postgrest["todos"]
            .select()
            .decodeList<TodoItem>()
    }

    suspend fun addTodo(name: String) = withContext(Dispatchers.IO) {
        supabase.postgrest["todos"]
            .insert(TodoInsert(name = name.trim()))
    }

    suspend fun renameTodo(id: Int, name: String) = withContext(Dispatchers.IO) {
        supabase.postgrest["todos"].update(
            {
                set("name", name.trim())
            }
        ) {
            filter {
                eq("id", id)
            }
        }
    }

    suspend fun deleteTodo(id: Int) = withContext(Dispatchers.IO) {
        supabase.postgrest["todos"].delete {
            filter {
                eq("id", id)
            }
        }
    }
}
