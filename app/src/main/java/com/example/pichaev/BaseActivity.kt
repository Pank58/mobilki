package com.example.pichaev

import android.app.Activity
import android.os.Bundle

/**
 * Базовая activity для всех окон приложения.
 * Применяет выбранную в «Настройках» тему.
 */
open class BaseActivity : Activity() {


    private var appliedNightMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        appliedNightMode = Prefs.isNightMode(this)
        setTheme(if (appliedNightMode) R.style.Theme_Pichaev_Night else R.style.Theme_Pichaev_Day)
        super.onCreate(savedInstanceState)
    }

    override fun onResume() {
        super.onResume()
        if (appliedNightMode != Prefs.isNightMode(this)) {
            recreate()
        }
    }
}
