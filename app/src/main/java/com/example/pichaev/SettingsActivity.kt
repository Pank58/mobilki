package com.example.pichaev

import android.os.Bundle
import android.widget.Button
import android.widget.Switch

/** Окно «Настройки»: переключатель темы День/Ночь. */
class SettingsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val swNight = findViewById<Switch>(R.id.swNightMode)
        // Сначала выставляем текущее значение, потом вешаем слушатель,
        // чтобы не вызвать recreate() в цикле.
        swNight.isChecked = Prefs.isNightMode(this)
        swNight.setOnCheckedChangeListener { _, isChecked ->
            Prefs.setNightMode(this, isChecked)
            recreate() // пересоздаём окно с новой темой
        }

        findViewById<Button>(R.id.btnSettingsBack).setOnClickListener { finish() }
    }
}
