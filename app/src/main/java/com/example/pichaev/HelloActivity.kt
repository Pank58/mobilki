package com.example.pichaev

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

/**
 * Окно «Приветствие» (вход): логотип, логин, пароль,
 * кнопки «Вход», «Регистрация», «Выход».
 */
class HelloActivity : BaseActivity() {

    companion object {
        private const val TAG = "HelloActivity"

        // Ключи для сохранения состояния при повороте экрана
        private const val STATE_LOGIN = "state_login"
        private const val STATE_PASSWORD = "state_password"

        // Ключ для передачи логина в MenuActivity через Intent
        const val EXTRA_LOGIN = "extra_login"
    }

    private lateinit var etLogin: EditText
    private lateinit var etPassword: EditText

    // ---------- Жизненный цикл ----------

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_helloact)
        Log.i(TAG, "HelloActivity: onCreate")

        etLogin = findViewById(R.id.etLogin)
        etPassword = findViewById(R.id.etPassword)

        findViewById<Button>(R.id.btnSignIn).setOnClickListener { signIn() }

        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            // Явный Intent: указываем конкретный класс activity
            startActivity(Intent(this, RegistrationActivity::class.java))
        }

        findViewById<Button>(R.id.btnExit).setOnClickListener {
            finishAffinity() // закрыть все activity приложения
        }
    }

    override fun onStart() {
        super.onStart()
        Log.i(TAG, "HelloActivity: onStart")
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        Log.i(TAG, "HelloActivity: onRestoreInstanceState")
        etLogin.setText(savedInstanceState.getString(STATE_LOGIN, ""))
        etPassword.setText(savedInstanceState.getString(STATE_PASSWORD, ""))
    }

    override fun onResume() {
        super.onResume()
        Log.i(TAG, "HelloActivity: onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.i(TAG, "HelloActivity: onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.i(TAG, "HelloActivity: onStop")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        Log.i(TAG, "HelloActivity: onSaveInstanceState")
        outState.putString(STATE_LOGIN, etLogin.text.toString())
        outState.putString(STATE_PASSWORD, etPassword.text.toString())
    }

    override fun onRestart() {
        super.onRestart()
        Log.i(TAG, "HelloActivity: onRestart")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.i(TAG, "HelloActivity: onDestroy")
    }

    // ---------- Логика окна ----------

    private fun signIn() {
        val login = etLogin.text.toString().trim()
        val password = etPassword.text.toString()

        if (login.isEmpty()) {
            etLogin.error = getString(R.string.error_empty_field)
            return
        }
        if (password.isEmpty()) {
            etPassword.error = getString(R.string.error_empty_field)
            return
        }

        val user = Prefs.loadUser(this)
        if (user == null) {
            Toast.makeText(this, R.string.error_no_user, Toast.LENGTH_SHORT).show()
            return
        }
        if (user.login != login || user.password != password) {
            Toast.makeText(this, R.string.error_wrong_credentials, Toast.LENGTH_SHORT).show()
            return
        }

        // Передаём логин в окно «Меню» через Intent (putExtra)
        val intent = Intent(this, MenuActivity::class.java)
        intent.putExtra(EXTRA_LOGIN, login)
        startActivity(intent)
    }
}
