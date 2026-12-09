
package com.example.pichaev.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileNotFoundException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AuthLog {

    private const val FILE_NAME = "auth_log.txt"

    suspend fun recordLogin(
        context: Context,
        user: UserEntity
    ) = withContext(Dispatchers.IO) {

        val date = SimpleDateFormat(
            "dd.MM.yyyy HH:mm:ss",
            Locale.getDefault()
        ).format(Date())

        val login = user.login
            .replace('\n', ' ')
            .replace('\r', ' ')

        val record = "$date | ID: ${user.id} | " +
                "$login | Успешный вход\n"

        context.applicationContext.openFileOutput(
            FILE_NAME,
            Context.MODE_APPEND
        ).use { stream ->
            stream.write(record.toByteArray(Charsets.UTF_8))
        }
    }

    suspend fun readLog(context: Context): String =
        withContext(Dispatchers.IO) {
            try {
                context.applicationContext.openFileInput(
                    FILE_NAME
                ).bufferedReader().use { reader ->
                    reader.readText()
                }
            } catch (e: FileNotFoundException) {
                ""
            }
        }
}
