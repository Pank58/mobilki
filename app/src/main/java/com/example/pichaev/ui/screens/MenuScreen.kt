package com.example.pichaev.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.pichaev.R
import com.example.pichaev.ui.theme.PichaevTheme

/** Экран «Меню»: «Старт», «Профиль», «Настройки», «Сообщить о проблеме», «Выход». */
@Composable
fun MenuScreen(
    login: String,
    isAdmin: Boolean,
    onStartClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onExitClick: () -> Unit
) {
    val context = LocalContext.current

    // Показан ли диалог «Сообщить о проблеме»
    var showReportDialog by rememberSaveable { mutableStateOf(false) }

    ScreenColumn(horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenTitle(stringResource(R.string.menu_welcome, login))

        if (isAdmin) {
            WideButton("Администрирование") {
                onStartClick()
            }
        }
        WideButton(stringResource(R.string.btn_profile)) {
            Log.i(TAG, "Нажата кнопка «Профиль»")
            onProfileClick()
        }
        WideButton(stringResource(R.string.btn_settings)) {
            Log.i(TAG, "Нажата кнопка «Настройки»")
            onSettingsClick()
        }
        WideButton(stringResource(R.string.btn_report)) {
            Log.i(TAG, "Нажата кнопка «Сообщить о проблеме»: показ диалога")
            showReportDialog = true
        }
        WideOutlinedButton(stringResource(R.string.btn_exit)) {
            Log.i(TAG, "Нажата кнопка «Выход»: возврат на экран входа")
            onExitClick()
        }
    }

    // Диалог рисуется, только пока showReportDialog == true
    if (showReportDialog) {
        val email = stringResource(R.string.support_email)
        val subject = stringResource(R.string.report_subject)
        val phone = stringResource(R.string.support_phone)
        val noEmailApp = stringResource(R.string.error_no_email_app)
        val noDialApp = stringResource(R.string.error_no_dial_app)

        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text(stringResource(R.string.report_title)) },
            confirmButton = {
                TextButton(onClick = {
                    showReportDialog = false
                    Log.i(TAG, "Выбрано «Написать письмо»")
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:")
                        putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
                        putExtra(Intent.EXTRA_SUBJECT, subject)
                    }
                    startImplicit(context, intent, noEmailApp)
                }) { Text(stringResource(R.string.report_email)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showReportDialog = false
                    Log.i(TAG, "Выбрано «Позвонить»")
                    val intent = Intent(Intent.ACTION_DIAL).apply {
                        data = Uri.parse("tel:$phone")
                    }
                    startImplicit(context, intent, noDialApp)
                }) { Text(stringResource(R.string.report_call)) }
            }
        )
    }
}

/** Запуск неявного Intent с проверкой, что подходящее приложение есть. */
private fun startImplicit(context: Context, intent: Intent, errorMessage: String) {
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Log.e(TAG, errorMessage)
        Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MenuScreenPreview() {
    PichaevTheme(dynamicColor = false) {
        MenuScreen(
            login = "ivan",
            isAdmin = true,
            onStartClick = {},
            onProfileClick = {},
            onSettingsClick = {},
            onExitClick = {}
        )
    }
}

