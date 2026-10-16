package com.example.pichaev.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pichaev.R
import com.example.pichaev.ui.theme.PichaevTheme

/**
 * Экран «Настройки»: переключатель День/Ночь.
 * Сам экран тему не хранит: он получает текущее значение isDark
 * и сообщает об изменении через onDarkChange (подъём состояния).
 */
@Composable
fun SettingsScreen(
    isDark: Boolean,
    onDarkChange: (Boolean) -> Unit,
    onBackClick: () -> Unit
) {
    ScreenColumn {
        ScreenTitle(stringResource(R.string.settings_title))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Text(stringResource(R.string.setting_night_mode), modifier = Modifier.weight(1f))
            Switch(
                checked = isDark,
                onCheckedChange = {
                    Log.i(TAG, "Переключатель «Ночная тема»: $it")
                    onDarkChange(it)
                }
            )
        }

        Spacer(Modifier.height(16.dp))
        WideOutlinedButton(stringResource(R.string.btn_back)) {
            Log.i(TAG, "Нажата кнопка «Назад» в настройках")
            onBackClick()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    PichaevTheme(dynamicColor = false) {
        SettingsScreen(isDark = false, onDarkChange = {}, onBackClick = {})
    }
}
