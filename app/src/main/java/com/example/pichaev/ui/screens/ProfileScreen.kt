package com.example.pichaev.ui.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pichaev.AVATARS
import com.example.pichaev.R
import com.example.pichaev.data.AppDatabase
import com.example.pichaev.data.UserEntity
import com.example.pichaev.data.UserRepository

@Composable
fun ProfileScreen(
    userId: Long,
    currentUserId: Long,
    viewerIsAdmin: Boolean,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val repo = remember(context) {
        UserRepository(AppDatabase.getInstance(context), context)
    }
    val threadTask = rememberThreadTask()

    var user by remember(userId) { mutableStateOf<UserEntity?>(null) }
    var isLoading by remember(userId) { mutableStateOf(true) }
    var loadError by remember(userId) { mutableStateOf<String?>(null) }
    var isPromoting by remember(userId) { mutableStateOf(false) }

    // Создание фонового Thread при открытии профиля, один раз на userId.
    DisposableEffect(userId) {
        isLoading = true
        loadError = null
        threadTask.execute(
            name = "Profile",
            background = { repo.findUser(userId) },
            onResult = { result ->
                isLoading = false
                result.onSuccess { user = it }.onFailure { error ->
                    Log.e(TAG, "Ошибка загрузки профиля", error)
                    loadError = "Ошибка загрузки профиля"
                }
            }
        )
        onDispose { /* ThreadTask отключит доставку результатов при закрытии экрана. */ }
    }

    val empty = stringResource(R.string.profile_empty_value)
    ScreenColumn(horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenTitle(stringResource(R.string.profile_title))

        when {
            isLoading -> {
                CircularProgressIndicator()
                Spacer(Modifier.height(8.dp))
                Text("Загрузка профиля...")
            }
            loadError != null -> Text(loadError!!)
            user == null -> Text("Пользователь не найден")
            else -> {
                val selected = user!!
                Image(
                    painter = painterResource(
                        AVATARS[selected.avatar.coerceIn(0, AVATARS.size - 1)]
                    ),
                    contentDescription = stringResource(R.string.avatar_description),
                    modifier = Modifier.size(96.dp).clip(CircleShape)
                )
                Spacer(Modifier.height(16.dp))

                ProfileField(stringResource(R.string.hint_login), selected.login, empty)
                ProfileField(stringResource(R.string.hint_fio), selected.fio, empty)
                ProfileField(stringResource(R.string.hint_email), selected.email, empty)
                ProfileField(stringResource(R.string.hint_phone), selected.phone, empty)
                ProfileField(stringResource(R.string.label_birth), selected.birthDate, empty)
                ProfileField(stringResource(R.string.label_gender), selected.gender, empty)
                Text(
                    if (selected.isAdmin) "Роль: Администратор"
                    else "Роль: Пользователь"
                )

                // Функциональность ЛР №5: назначение нового администратора.
                if (viewerIsAdmin && currentUserId != selected.id && !selected.isAdmin) {
                    Spacer(Modifier.height(16.dp))
                    WideButton(
                        if (isPromoting) "Назначение..." else "Сделать администратором"
                    ) {
                        if (!isPromoting) {
                            isPromoting = true
                            threadTask.execute(
                                name = "MakeAdmin",
                                background = {
                                    val success = repo.makeAdmin(currentUserId, selected.id)
                                    val updated = if (success) repo.findUser(selected.id) else null
                                    success to updated
                                },
                                onResult = { result ->
                                    isPromoting = false
                                    result.onSuccess { (success, updated) ->
                                        if (success) user = updated
                                        Toast.makeText(
                                            context,
                                            if (success) "Администратор назначен"
                                            else "Недостаточно прав",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }.onFailure { error ->
                                        Log.e(TAG, "Ошибка назначения администратора", error)
                                        Toast.makeText(
                                            context, "Ошибка базы данных", Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            )
                        }
                    }
                    if (isPromoting) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        WideOutlinedButton(stringResource(R.string.btn_back)) { onBackClick() }
    }
}

@Composable
private fun ProfileField(label: String, value: String?, empty: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.alpha(0.7f)
        )
        Text(
            if (value.isNullOrBlank()) empty else value,
            style = MaterialTheme.typography.titleMedium
        )
    }
}
