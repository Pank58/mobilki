
package com.example.pichaev.ui.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    userId: Long,
    currentUserId: Long,
    viewerIsAdmin: Boolean,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    val repo = remember(context) {
        UserRepository(AppDatabase.getInstance(context))
    }

    val scope = rememberCoroutineScope()

    var user by remember(userId) {
        mutableStateOf<UserEntity?>(null)
    }

    var isPromoting by remember(userId) {
        mutableStateOf(false)
    }

    LaunchedEffect(userId) {
        user = repo.findUser(userId)
    }

    val empty = stringResource(R.string.profile_empty_value)

    ScreenColumn(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ScreenTitle(stringResource(R.string.profile_title))

        Image(
            painter = painterResource(
                AVATARS[
                    (user?.avatar ?: 0).coerceIn(
                        0, AVATARS.size - 1
                    )
                ]
            ),
            contentDescription = stringResource(
                R.string.avatar_description
            ),
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
        )

        Spacer(Modifier.height(16.dp))

        ProfileField(
            stringResource(R.string.hint_login),
            user?.login,
            empty
        )

        ProfileField(
            stringResource(R.string.hint_fio),
            user?.fio,
            empty
        )

        ProfileField(
            stringResource(R.string.hint_email),
            user?.email,
            empty
        )

        ProfileField(
            stringResource(R.string.hint_phone),
            user?.phone,
            empty
        )

        ProfileField(
            stringResource(R.string.label_birth),
            user?.birthDate,
            empty
        )

        ProfileField(
            stringResource(R.string.label_gender),
            user?.gender,
            empty
        )

        // Показываем текущую роль пользователя
        user?.let { selectedUser ->

            Text(
                text = if (selectedUser.isAdmin)
                    "Роль: Администратор"
                else
                    "Роль: Пользователь"
            )

            // Кнопка только для администратора,
            // открывшего профиль обычного пользователя
            if (
                viewerIsAdmin &&
                currentUserId != selectedUser.id &&
                !selectedUser.isAdmin
            ) {
                Spacer(Modifier.height(16.dp))

                WideButton(
                    if (isPromoting)
                        "Сохранение..."
                    else
                        "Сделать администратором"
                ) {
                    if (!isPromoting) {
                        isPromoting = true

                        scope.launch {
                            try {
                                val success = repo.makeAdmin(
                                    currentUserId,
                                    selectedUser.id
                                )

                                if (success) {
                                    // Перезагружаем пользователя
                                    user = repo.findUser(
                                        selectedUser.id
                                    )
                                }

                                Toast.makeText(
                                    context,
                                    if (success)
                                        "Администратор назначен"
                                    else
                                        "Недостаточно прав",
                                    Toast.LENGTH_SHORT
                                ).show()

                            } catch (e: Exception) {
                                Log.e(
                                    TAG,
                                    "Ошибка назначения администратора",
                                    e
                                )

                                Toast.makeText(
                                    context,
                                    "Ошибка базы данных",
                                    Toast.LENGTH_SHORT
                                ).show()

                            } finally {
                                isPromoting = false
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        WideOutlinedButton(
            stringResource(R.string.btn_back)
        ) {
            Log.i(TAG, "Нажата кнопка «Назад»")
            onBackClick()
        }
    }
}

// Одна строка с данными пользователя
@Composable
private fun ProfileField(
    label: String,
    value: String?,
    empty: String
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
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
