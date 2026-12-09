package com.example.pichaev.ui.screens

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.pichaev.AVATARS
import com.example.pichaev.data.AppDatabase
import com.example.pichaev.data.UserRepository
import com.example.pichaev.data.UserEntity

@Composable
fun UserListScreen(
    currentUserId: Long,
    onUserClick: (Long) -> Unit,
    onLogsClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val repo = remember(context) {
        UserRepository(AppDatabase.getInstance(context), context)
    }

    val threadTask = rememberThreadTask()
    var users by remember(currentUserId) { mutableStateOf<List<UserEntity>?>(null) }
    var isLoading by remember(currentUserId) { mutableStateOf(true) }
    var isAdmin by remember(currentUserId) { mutableStateOf<Boolean?>(null) }
    var error by remember(currentUserId) { mutableStateOf<String?>(null) }

    DisposableEffect(currentUserId) {
        isLoading = true
        error = null
        // И проверка прав, и чтение списка выполняются в одном рабочем Thread.
        threadTask.execute(
            name = "Users",
            background = { repo.listUsersForAdmin(currentUserId) },
            onResult = { result ->
                isLoading = false
                result.onSuccess { loaded ->
                    isAdmin = loaded != null
                    users = loaded
                }.onFailure { exception ->
                    Log.e(TAG, "Ошибка чтения списка", exception)
                    error = "Ошибка обращения к базе данных"
                }
            }
        )
        onDispose { /* Не обновляем закрытый экран. */ }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        ScreenTitle("Администрирование")

        if (isAdmin == true) {
            WideOutlinedButton("Журнал входов") { onLogsClick() }

            if (users == null) {
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(8.dp))
                    Text("Загрузка списка пользователей...")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    items(users!!, key = { it.id }) { user ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                                .clickable { onUserClick(user.id) }
                                .padding(12.dp)
                        ) {
                            Image(
                                painter = painterResource(
                                    AVATARS[user.avatar.coerceIn(0, AVATARS.size - 1)]
                                ),
                                contentDescription = "Аватар",
                                modifier = Modifier.size(48.dp).clip(CircleShape)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(user.fio, style = MaterialTheme.typography.titleMedium)
                                Text("Логин: ${user.login}")
                                Text(if (user.isAdmin) "Администратор" else "Пользователь")
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (error != null) {
                    Text(error!!)
                } else if (isLoading) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(8.dp))
                    Text("Проверка прав администратора...")
                } else {
                    Text("Нет прав администратора")
                }
            }
        }

        WideOutlinedButton("Назад") { onBackClick() }
    }
}
