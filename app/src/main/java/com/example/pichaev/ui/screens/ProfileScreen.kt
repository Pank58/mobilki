package com.example.pichaev.ui.screens

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pichaev.AVATARS
import com.example.pichaev.Prefs
import com.example.pichaev.R

/** Экран «Профиль»: данные из формы регистрации. */
@Composable
fun ProfileScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    // remember — читаем данные один раз, а не при каждой перерисовке
    val user = remember { Prefs.loadUser(context) }
    val empty = stringResource(R.string.profile_empty_value)

    ScreenColumn(horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenTitle(stringResource(R.string.profile_title))

        Image(
            painter = painterResource(AVATARS[(user?.avatar ?: 0).coerceIn(0, AVATARS.size - 1)]),
            contentDescription = stringResource(R.string.avatar_description),
            modifier = Modifier.size(96.dp).clip(CircleShape)
        )
        Spacer(Modifier.height(16.dp))

        ProfileField(stringResource(R.string.hint_login), user?.login, empty)
        ProfileField(stringResource(R.string.hint_fio), user?.fio, empty)
        ProfileField(stringResource(R.string.hint_email), user?.email, empty)
        ProfileField(stringResource(R.string.hint_phone), user?.phone, empty)
        ProfileField(stringResource(R.string.label_birth), user?.birthDate, empty)
        ProfileField(stringResource(R.string.label_gender), user?.gender, empty)

        Spacer(Modifier.height(16.dp))
        WideOutlinedButton(stringResource(R.string.btn_back)) {
            Log.i(TAG, "Нажата кнопка «Назад» в профиле")
            onBackClick()
        }
    }
}

/** Одна строка профиля: серая подпись и значение под ней. */
@Composable
private fun ProfileField(label: String, value: String?, empty: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.alpha(0.7f))
        Text(if (value.isNullOrBlank()) empty else value, style = MaterialTheme.typography.titleMedium)
    }
}
