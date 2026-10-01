package com.example.pichaev

import android.os.Bundle
import android.widget.Button
import android.widget.TextView

/** Окно «Профиль»: показывает данные из формы регистрации. */
class ProfileActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val user = Prefs.loadUser(this)
        val empty = getString(R.string.profile_empty_value)

        fun valueOrDash(value: String?) = if (value.isNullOrBlank()) empty else value

        findViewById<TextView>(R.id.tvProfileLogin).text = valueOrDash(user?.login)
        findViewById<TextView>(R.id.tvProfileName).text = valueOrDash(user?.name)
        findViewById<TextView>(R.id.tvProfileEmail).text = valueOrDash(user?.email)
        findViewById<TextView>(R.id.tvProfilePhone).text = valueOrDash(user?.phone)
        findViewById<TextView>(R.id.tvProfileBirth).text = valueOrDash(user?.birthDate)
        findViewById<TextView>(R.id.tvProfileGender).text = valueOrDash(user?.gender)

        findViewById<Button>(R.id.btnProfileBack).setOnClickListener { finish() }
    }
}
