package com.example.pichaev.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pichaev.Prefs
import com.example.pichaev.R
import com.example.pichaev.ui.theme.PichaevTheme
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    isDark: Boolean,
    onDarkChange: (Boolean) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var delayEnabled by remember(context) {
        mutableStateOf(Prefs.isDbDelayEnabled(context))
    }
    var delaySeconds by remember(context) {
        mutableIntStateOf(Prefs.getDbDelaySeconds(context))
    }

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
                    Log.i(TAG, "Ночная тема: $it")
                    onDarkChange(it)
                }
            )
        }

        HorizontalDivider()
        Spacer(Modifier.height(16.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Text("Имитировать задержку БД", modifier = Modifier.weight(1f))
            Switch(
                checked = delayEnabled,
                onCheckedChange = { value ->
                    delayEnabled = value
                    Prefs.setDbDelayEnabled(context, value)
                }
            )
        }

        Text("Длительность: $delaySeconds сек.")
        Slider(
            value = delaySeconds.toFloat(),
            onValueChange = { value ->
                delaySeconds = value.roundToInt().coerceIn(1, 5)
                Prefs.setDbDelaySeconds(context, delaySeconds)
            },
            valueRange = 1f..5f,
            steps = 3,
            enabled = delayEnabled,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))
        WideOutlinedButton(stringResource(R.string.btn_back)) {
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
