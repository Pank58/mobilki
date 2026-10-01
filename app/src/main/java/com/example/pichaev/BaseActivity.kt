package com.example.pichaev

import android.app.Activity
import android.os.Bundle

/**
 * Базовая activity для всех окон приложения.
 * Применяет выбранную в «Настройках» тему (День/Ночь) ДО создания интерфейса.
 *
 * Класс помечен open — иначе в Kotlin от него нельзя наследоваться
 * (по умолчанию все классы final).
 */
open class BaseActivity : Activity() {

    /** Какая тема была применена при создании этой activity. */
    private var appliedNightMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        appliedNightMode = Prefs.isNightMode(this)
        // Тему нужно установить до super.onCreate() и setContentView()
        setTheme(if (appliedNightMode) R.style.Theme_Pichaev_Night else R.style.Theme_Pichaev_Day)
        super.onCreate(savedInstanceState)
    }

    override fun onResume() {
        super.onResume()
        // Если тему поменяли в «Настройках», пока это окно было в стеке,
        // пересоздаём его, чтобы применить новую тему.
        if (appliedNightMode != Prefs.isNightMode(this)) {
            recreate()
        }
    }
}
