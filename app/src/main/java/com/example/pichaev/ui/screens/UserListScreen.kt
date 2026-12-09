
package com.example.pichaev.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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

@Composable
fun UserListScreen(
    currentUserId: Long,
    onUserClick: (Long) -> Unit,
    onLogsClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    val dao = remember(context) {
        AppDatabase.getInstance(context).userDao()
    }

    val usersFlow = remember(dao) {
        dao.observeUsers()
    }

    val users by usersFlow.collectAsState(
        initial = emptyList()
    )

    var isAdmin by remember(currentUserId) {
        mutableStateOf<Boolean?>(null)
    }

    LaunchedEffect(currentUserId) {
        isAdmin = dao.findById(currentUserId)?.isAdmin == true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        ScreenTitle("Администрирование")

        if (isAdmin == true) {
            WideOutlinedButton("Журнал входов") {
                onLogsClick()
            }
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(users, key = { it.id }) { user ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUserClick(user.id)
                            }
                            .padding(12.dp)
                    ) {
                        Image(
                            painter = painterResource(
                                AVATARS[user.avatar.coerceIn(
                                    0, AVATARS.size - 1
                                )]
                            ),
                            contentDescription = "Аватар",
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                        )

                        Spacer(Modifier.width(12.dp))

                        Column {
                            Text(
                                text = user.fio,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text("Логин: ${user.login}")

                            Text(
                                if (user.isAdmin)
                                    "Администратор"
                                else
                                    "Пользователь"
                            )
                        }
                    }

                    HorizontalDivider()
                }
            }
        } else {
            Text(
                if (isAdmin == null)
                    "Загрузка..."
                else
                    "Нет прав администратора"
            )

            Spacer(Modifier.weight(1f))
        }

        WideOutlinedButton("Назад") {
            onBackClick()
        }
    }
}
