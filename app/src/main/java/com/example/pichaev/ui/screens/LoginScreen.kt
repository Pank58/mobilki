package com.example.pichaev.ui.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.remember
import com.example.pichaev.data.AppDatabase
import com.example.pichaev.data.UserEntity
import com.example.pichaev.data.UserRepository
import com.example.pichaev.data.AuthLog
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pichaev.R
import com.example.pichaev.ui.theme.PichaevTheme

/** Экран «Приветствие»: логотип, логин, пароль, кнопки «Вход», «Регистрация», «Выход». */
@Composable
fun LoginScreen(
    onLoginSuccess: (user: UserEntity) -> Unit,
    onRegisterClick: () -> Unit,
    onExitClick: () -> Unit
) {
    val context = LocalContext.current

    val repo = remember(context) {
        UserRepository(AppDatabase.getInstance(context), context)
    }
    val threadTask = rememberThreadTask()
    var isSigningIn by remember { mutableStateOf(false) }

    // Состояние полей. rememberSaveable сохраняет его при повороте экрана (через Bundle).
    var login by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    // Строки из ресурсов получаем заранее: внутри onClick stringResource вызывать нельзя
    val errEmpty = stringResource(R.string.error_empty_field)
    val errWrong = stringResource(R.string.error_wrong_credentials)

    ScreenColumn(horizontalAlignment = Alignment.CenterHorizontally) {
        // Логотип: иконка приложения на зелёном круге
        Box(
            modifier = Modifier
                .padding(top = 24.dp)
                .size(120.dp)
                .clip(CircleShape)
                .background(Color(0xFF3DDC84)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = stringResource(R.string.logo_description),
                modifier = Modifier.fillMaxSize()
            )
        }

        ScreenTitle(stringResource(R.string.hello_title))

        OutlinedTextField(
            value = login,
            onValueChange = { login = it },
            label = { Text(stringResource(R.string.hint_login)) },
            singleLine = true,
            isError = showErrors && login.isBlank(),
            supportingText = if (showErrors && login.isBlank()) { { Text(errEmpty) } } else null,
            modifier = Modifier.fillMaxWidth(),

        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.hint_password)) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),   // точки вместо символов
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = showErrors && password.isEmpty(),
            supportingText = if (showErrors && password.isEmpty()) { { Text(errEmpty) } } else null,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(16.dp))

        WideButton(stringResource(R.string.btn_sign_in)) {
            Log.i(TAG, "Нажата кнопка «Вход»: проверка логина и пароля")
            showErrors = true
            if (login.isBlank() || password.isEmpty()) return@WideButton


            if (isSigningIn) return@WideButton
            isSigningIn = true

            // Снимок значений полей берём в UI-потоке до старта Thread.
            val enteredLogin = login
            val enteredPassword = password
            threadTask.execute(
                name = "SignIn",
                background = {
                    val user = repo.signIn(enteredLogin, enteredPassword)
                    if (user != null) {
                        try {
                            AuthLog.recordLogin(context, user)
                        } catch (e: Exception) {
                            Log.e(TAG, "Не удалось записать журнал", e)
                        }
                    }
                    user
                },
                onResult = { result ->
                    // Этот блок запускается Handler-ом в UI-потоке.
                    isSigningIn = false
                    result.onSuccess { user ->
                        if (user == null) {
                            Toast.makeText(context, errWrong, Toast.LENGTH_SHORT).show()
                        } else {
                            onLoginSuccess(user)
                        }
                    }.onFailure { error ->
                        Log.e(TAG, "Ошибка авторизации", error)
                        Toast.makeText(context, "Ошибка базы данных", Toast.LENGTH_SHORT).show()
                    }
                }
            )

        }
        if (isSigningIn) {
            Spacer(Modifier.height(12.dp))
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
            Text("Проверка данных, запрос к базе...")
        }
        WideOutlinedButton(stringResource(R.string.btn_register)) {
            Log.i(TAG, "Нажата кнопка «Регистрация»: переход к форме регистрации")
            onRegisterClick()
        }
        WideOutlinedButton(stringResource(R.string.btn_exit)) {
            Log.i(TAG, "Нажата кнопка «Выход»: закрытие приложения")
            onExitClick()
        }
        }


}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    PichaevTheme(dynamicColor = false) {
        LoginScreen(onLoginSuccess = {}, onRegisterClick = {}, onExitClick = {})
    }
}
