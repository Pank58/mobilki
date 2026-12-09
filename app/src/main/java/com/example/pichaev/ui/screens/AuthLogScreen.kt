
package com.example.pichaev.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.pichaev.data.AppDatabase
import com.example.pichaev.data.AuthLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AuthLogScreen(
    currentUserId: Long,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    var logs by remember {
        mutableStateOf("")
    }

    var isAdmin by remember(currentUserId) {
        mutableStateOf<Boolean?>(null)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(currentUserId) {
        try {
            val admin = withContext(Dispatchers.IO) {
                AppDatabase.getInstance(context)
                    .userDao()
                    .findById(currentUserId)
                    ?.isAdmin == true
            }

            if (admin) {
                logs = AuthLog.readLog(context)
            }

            isAdmin = admin

        } catch (e: Exception) {
            Log.e("AuthLogScreen", "Ошибка чтения", e)
            error = "Не удалось загрузить журнал"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        ScreenTitle("Журнал авторизаций")

        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            when {
                error != null -> {
                    Text(error!!)
                }

                isAdmin == null -> {
                    Text("Загрузка...")
                }

                isAdmin == false -> {
                    Text("Нет прав администратора")
                }

                logs.isBlank() -> {
                    Text("Записей пока нет")
                }

                else -> {
                    SelectionContainer {
                        Text(logs)
                    }
                }
            }
        }

        WideOutlinedButton("Назад") {
            onBackClick()
        }
    }
}
