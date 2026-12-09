package com.example.pichaev

import android.content.Context
import android.content.SharedPreferences

/** Данные пользователя из формы регистрации. */
data class User(
    val login: String,
    val password: String,
    val fio: String,
    val email: String,
    val phone: String,
    val birthDate: String,
    val gender: String,
    val avatar: Int          // номер аватара 0..3
)

/** Картинки-аватары (res/drawable/avatar_1..4.xml). */
val AVATARS = intArrayOf(
    R.drawable.avatar_1,
    R.drawable.avatar_2,
    R.drawable.avatar_3,
    R.drawable.avatar_4
)

/**
 * Хранилище на основе SharedPreferences: тема (день/ночь) и зарегистрированный пользователь.
 * Данные сохраняются в файле и не пропадают после закрытия приложения.
 */
object Prefs {
    private const val FILE_NAME = "pichaev_prefs"

    private const val KEY_NIGHT = "night_mode"
    private const val KEY_DB_DELAY_ENABLED = "db_delay_enabled"
    private const val KEY_DB_DELAY_SECONDS = "db_delay_seconds"
    private const val KEY_LOGIN = "user_login"
    private const val KEY_PASSWORD = "user_password"
    private const val KEY_FIO = "user_fio"
    private const val KEY_EMAIL = "user_email"
    private const val KEY_PHONE = "user_phone"
    private const val KEY_BIRTH = "user_birth"
    private const val KEY_GENDER = "user_gender"
    private const val KEY_AVATAR = "user_avatar"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun isNightMode(context: Context): Boolean =
        prefs(context).getBoolean(KEY_NIGHT, false)

    fun setNightMode(context: Context, night: Boolean) {
        prefs(context).edit().putBoolean(KEY_NIGHT, night).apply()
    }

    // Настройки ЛР №6. Задержка отключена по умолчанию.
    fun isDbDelayEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_DB_DELAY_ENABLED, false)

    fun setDbDelayEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_DB_DELAY_ENABLED, enabled).apply()
    }

    fun getDbDelaySeconds(context: Context): Int =
        prefs(context).getInt(KEY_DB_DELAY_SECONDS, 3).coerceIn(1, 5)

    fun setDbDelaySeconds(context: Context, seconds: Int) {
        prefs(context).edit()
            .putInt(KEY_DB_DELAY_SECONDS, seconds.coerceIn(1, 5))
            .apply()
    }

    fun saveUser(context: Context, user: User) {
        prefs(context).edit()
            .putString(KEY_LOGIN, user.login)
            .putString(KEY_PASSWORD, user.password)
            .putString(KEY_FIO, user.fio)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_PHONE, user.phone)
            .putString(KEY_BIRTH, user.birthDate)
            .putString(KEY_GENDER, user.gender)
            .putInt(KEY_AVATAR, user.avatar)
            .apply()
    }

    /** Сохранённый пользователь или null, если регистрации ещё не было. */
    fun loadUser(context: Context): User? {
        val p = prefs(context)
        val login = p.getString(KEY_LOGIN, null) ?: return null
        return User(
            login = login,
            password = p.getString(KEY_PASSWORD, "") ?: "",
            fio = p.getString(KEY_FIO, "") ?: "",
            email = p.getString(KEY_EMAIL, "") ?: "",
            phone = p.getString(KEY_PHONE, "") ?: "",
            birthDate = p.getString(KEY_BIRTH, "") ?: "",
            gender = p.getString(KEY_GENDER, "") ?: "",
            avatar = p.getInt(KEY_AVATAR, 0)
        )
    }
}
