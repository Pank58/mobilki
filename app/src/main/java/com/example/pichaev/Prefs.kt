package com.example.pichaev

import android.content.Context
import android.content.SharedPreferences

/** Данные пользователя из формы регистрации. */
data class User(
    val login: String,
    val password: String,
    val name: String,
    val email: String,
    val phone: String,
    val birthDate: String,
    val gender: String
)

/**
 * Обёртка над SharedPreferences: здесь хранятся настройка темы (день/ночь)
 * и данные зарегистрированного пользователя, чтобы они не пропадали
 * после закрытия приложения.
 */
object Prefs {
    private const val FILE_NAME = "pichaev_prefs"

    private const val KEY_NIGHT = "night_mode"
    private const val KEY_LOGIN = "user_login"
    private const val KEY_PASSWORD = "user_password"
    private const val KEY_NAME = "user_name"
    private const val KEY_EMAIL = "user_email"
    private const val KEY_PHONE = "user_phone"
    private const val KEY_BIRTH = "user_birth"
    private const val KEY_GENDER = "user_gender"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun isNightMode(context: Context): Boolean =
        prefs(context).getBoolean(KEY_NIGHT, false)

    fun setNightMode(context: Context, night: Boolean) {
        prefs(context).edit().putBoolean(KEY_NIGHT, night).apply()
    }

    fun saveUser(context: Context, user: User) {
        prefs(context).edit()
            .putString(KEY_LOGIN, user.login)
            .putString(KEY_PASSWORD, user.password)
            .putString(KEY_NAME, user.name)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_PHONE, user.phone)
            .putString(KEY_BIRTH, user.birthDate)
            .putString(KEY_GENDER, user.gender)
            .apply()
    }

    /** Возвращает сохранённого пользователя или null, если регистрации ещё не было. */
    fun loadUser(context: Context): User? {
        val p = prefs(context)
        val login = p.getString(KEY_LOGIN, null) ?: return null
        return User(
            login = login,
            password = p.getString(KEY_PASSWORD, "") ?: "",
            name = p.getString(KEY_NAME, "") ?: "",
            email = p.getString(KEY_EMAIL, "") ?: "",
            phone = p.getString(KEY_PHONE, "") ?: "",
            birthDate = p.getString(KEY_BIRTH, "") ?: "",
            gender = p.getString(KEY_GENDER, "") ?: ""
        )
    }
}
