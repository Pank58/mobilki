package com.example.pichaev.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.pichaev.data.AppDatabase
import com.example.pichaev.data.AuthLog
import com.example.pichaev.data.UserRepository

@Composable
fun AuthLogScreen(currentUserId: Long, onBackClick: () -> Unit) {
    val context = LocalContext.current
    val repo = remember(context) {
        UserRepository(AppDatabase.getInstance(context), context)
    }

    val threadTask = rememberThreadTask()
    var logs by remember(currentUserId) { mutableStateOf("") }
    var isAdmin by remember(currentUserId) { mutableStateOf<Boolean?>(null) }
    var error by remember(currentUserId) { mutableStateOf<String?>(null) }

    DisposableEffect(currentUserId) {
        error = null
        threadTask.execute(
            name = "Logs",
            background = {
                val admin = repo.findUser(currentUserId)?.isAdmin == true
                val content = if (admin) AuthLog.readLog(context) else ""
                admin to content
            },
            onResult = { result ->
                result.onSuccess { (admin, content) ->
                    isAdmin = admin
                    logs = content
                }.onFailure { exception ->
                    Log.e(TAG, "Ошибка чтения журнала", exception)
                    error = "Не удалось загрузить журнал"
                }
            }
        )
        onDispose { /* Не обновляем закрытый экран. */ }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        ScreenTitle("Журнал авторизаций")
        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            when {
                error != null -> Text(error!!)
                isAdmin == null -> Column {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(8.dp))
                    Text("Проверка доступа, загрузка журнала...")
                }
                isAdmin == false -> Text("Нет прав администратора")
                logs.isBlank() -> Text("Записей пока нет")
                else -> SelectionContainer { Text(logs) }
            }
        }

        WideOutlinedButton("Назад") { onBackClick() }
    }
}
