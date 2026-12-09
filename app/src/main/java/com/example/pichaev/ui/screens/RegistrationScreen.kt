package com.example.pichaev.ui.screens


import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.example.pichaev.data.AppDatabase
import com.example.pichaev.data.RegistrationData
import com.example.pichaev.data.RegisterResult
import com.example.pichaev.data.UserRepository
import kotlinx.coroutines.launch
import android.app.DatePickerDialog
import android.util.Log
import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pichaev.AVATARS
import com.example.pichaev.Prefs
import com.example.pichaev.R
import com.example.pichaev.User
import com.example.pichaev.ui.theme.PichaevTheme
import java.util.Calendar

/** Экран «Регистрация»: аватар, логин, пароль, ФИО, e-mail, телефон, дата рождения, пол. */
@Composable
fun RegistrationScreen(
    onRegistered: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current


    val repo = remember(context) {
        UserRepository(AppDatabase.getInstance(context))
    }
    val scope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }
    var databaseError by remember { mutableStateOf<String?>(null) }


    // Состояние формы (сохраняется при повороте экрана)
    var avatarIndex by rememberSaveable { mutableIntStateOf(0) }
    var login by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var password2 by rememberSaveable { mutableStateOf("") }
    var fio by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var birth by rememberSaveable { mutableStateOf("") }
    var gender by rememberSaveable { mutableStateOf("") }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    val errEmpty = stringResource(R.string.error_empty_field)
    val errPasswords = stringResource(R.string.error_passwords_differ)
    val errEmail = stringResource(R.string.error_bad_email)
    val errBirth = stringResource(R.string.error_no_birth)
    val errGender = stringResource(R.string.error_no_gender)
    val msgDone = stringResource(R.string.registration_done)
    val male = stringResource(R.string.gender_male)
    val female = stringResource(R.string.gender_female)

    // Ошибки полей вычисляются из текущих значений (null — ошибки нет)
    val loginError = if (showErrors && login.isBlank()) errEmpty else null
    val passwordError = if (showErrors && password.isEmpty()) errEmpty else null
    val password2Error = when {
        !showErrors -> null
        password2.isEmpty() -> errEmpty
        password2 != password -> errPasswords
        else -> null
    }
    val fioError = if (showErrors && fio.isBlank()) errEmpty else null
    val emailError = when {
        !showErrors -> null
        email.isBlank() -> errEmpty
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> errEmail
        else -> null
    }

    /** Выбрать следующий аватар по кругу. */
    fun nextAvatar() {
        avatarIndex = (avatarIndex + 1) % AVATARS.size
        Log.i(TAG, "Выбран аватар №${avatarIndex + 1}")
    }

    /** Открыть системный календарь и записать выбранную дату. */
    fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, day ->
                birth = String.format("%02d.%02d.%04d", day, month + 1, year)   // месяцы с нуля
                Log.i(TAG, "Выбрана дата рождения: $birth")
            },
            calendar.get(Calendar.YEAR) - 18,
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    ScreenColumn(horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenTitle(stringResource(R.string.registration_title))

        // Аватар: клик по картинке или по кнопке выбирает следующий
        Image(
            painter = painterResource(AVATARS[avatarIndex]),
            contentDescription = stringResource(R.string.avatar_description),
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .clickable {
                    Log.i(TAG, "Клик по аватару: выбор следующей картинки")
                    nextAvatar()
                }
        )
        TextButton(onClick = {
            Log.i(TAG, "Нажата кнопка «Выбрать аватар»")
            nextAvatar()
        }) {
            Text(stringResource(R.string.btn_choose_avatar))
        }

        FormField(login, { login = it }, stringResource(R.string.hint_login), loginError)
        FormField(password, { password = it }, stringResource(R.string.hint_password), passwordError,
            isPassword = true)
        FormField(password2, { password2 = it }, stringResource(R.string.hint_password_repeat),
            password2Error, isPassword = true)
        FormField(fio, { fio = it }, stringResource(R.string.hint_fio), fioError)
        FormField(email, { email = it }, stringResource(R.string.hint_email), emailError,
            keyboardType = KeyboardType.Email)
        FormField(phone, { phone = it }, stringResource(R.string.hint_phone), null,
            keyboardType = KeyboardType.Phone)

        // Дата рождения — кнопка, которая открывает календарь
        Spacer(Modifier.height(8.dp))
        WideOutlinedButton(
            if (birth.isEmpty()) stringResource(R.string.btn_choose_birth)
            else stringResource(R.string.birth_selected, birth)
        ) {
            Log.i(TAG, "Нажата кнопка выбора даты рождения: открытие календаря")
            showDatePicker()
        }
        if (showErrors && birth.isEmpty()) ErrorText(errBirth)

        // Пол: две радиокнопки в строке
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text(stringResource(R.string.label_gender))
            Spacer(Modifier.width(16.dp))
            for (option in listOf(male, female)) {
                RadioButton(
                    selected = gender == option,
                    onClick = {
                        gender = option
                        Log.i(TAG, "Выбран пол: $option")
                    }
                )
                Text(option)
                Spacer(Modifier.width(16.dp))
            }
        }
        if (showErrors && gender.isEmpty()) ErrorText(errGender)

        Spacer(Modifier.height(16.dp))

        WideButton(stringResource(R.string.btn_do_register)) {
            Log.i(TAG, "Нажата кнопка «Зарегистрироваться»: проверка данных")
            showErrors = true   // после этого под пустыми полями появятся подсказки
            val invalid = login.isBlank() || password.isEmpty() || password2 != password ||
                fio.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ||
                birth.isEmpty() || gender.isEmpty()
            if (invalid) {
                Log.i(TAG, "Регистрация не выполнена: форма заполнена с ошибками")
                return@WideButton
            }


            if (isSaving) return@WideButton
            isSaving = true
            databaseError = null

            scope.launch {
                try {
                    val result = repo.register(
                        RegistrationData(
                            login.trim(),
                            password,
                            fio.trim(),
                            email.trim(),
                            phone.trim(),
                            birth,
                            gender,
                            avatarIndex
                        )
                    )

                    when (result) {
                        RegisterResult.REGISTERED -> {
                            Toast.makeText(
                                context, msgDone, Toast.LENGTH_SHORT
                            ).show()
                            onRegistered()
                        }

                        RegisterResult.LOGIN_TAKEN -> {
                            databaseError = "Этот логин уже занят"
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Ошибка регистрации", e)
                    databaseError = "Не удалось сохранить пользователя"
                } finally {
                    isSaving = false
                }
            }

        }
        if (isSaving) Text("Регистрация...")
        databaseError?.let { ErrorText(it) }
        WideOutlinedButton(stringResource(R.string.btn_back)) {
            Log.i(TAG, "Нажата кнопка «Назад»: возврат на экран входа")
            onBackClick()
        }
    }
}

/** Поле ввода формы с подписью и текстом ошибки под ним. */
@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = if (error != null) { { Text(error) } } else null,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword) KeyboardType.Password else keyboardType
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

/** Красный текст ошибки. */
@Composable
private fun ErrorText(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp)
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RegistrationScreenPreview() {
    PichaevTheme(dynamicColor = false) {
        RegistrationScreen(onRegistered = {}, onBackClick = {})
    }
}
