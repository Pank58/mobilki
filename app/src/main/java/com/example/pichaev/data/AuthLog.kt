package com.example.pichaev.data

import android.content.Context
import java.io.FileNotFoundException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Методы вызываются в дочернем Thread, а не из UI. */
object AuthLog {
    private const val FILE_NAME = "auth_log.txt"

    fun recordLogin(context: Context, user: UserEntity) {
        val date = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()).format(Date())
        val login = user.login.replace('\n', ' ').replace('\r', ' ')
        val record = "$date | ID: ${user.id} | $login | Успешный вход\n"

        context.applicationContext.openFileOutput(FILE_NAME, Context.MODE_APPEND).use { stream ->
            stream.write(record.toByteArray(Charsets.UTF_8))
        }
    }

    fun readLog(context: Context): String = try {
        context.applicationContext.openFileInput(FILE_NAME)
            .bufferedReader().use { it.readText() }
    } catch (_: FileNotFoundException) {
        ""
    }
}
