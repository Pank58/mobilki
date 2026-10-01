package com.example.pichaev

import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast

/** Окно «Регистрация». */
class RegistrationActivity : BaseActivity() {

    companion object {
        private const val TAG = "RegistrationActivity"

        private const val STATE_LOGIN = "state_login"
        private const val STATE_PASSWORD = "state_password"
        private const val STATE_PASSWORD2 = "state_password2"
        private const val STATE_NAME = "state_name"
        private const val STATE_EMAIL = "state_email"
        private const val STATE_PHONE = "state_phone"
        private const val STATE_BIRTH = "state_birth"
        private const val STATE_GENDER = "state_gender"
        private const val STATE_AGREE = "state_agree"
    }

    private lateinit var etLogin: EditText
    private lateinit var etPassword: EditText
    private lateinit var etPassword2: EditText
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etBirth: EditText
    private lateinit var rgGender: RadioGroup
    private lateinit var cbAgree: CheckBox

    // ---------- Жизненный цикл ----------

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration)
        Log.i(TAG, "RegistrationActivity: onCreate")

        etLogin = findViewById(R.id.etRegLogin)
        etPassword = findViewById(R.id.etRegPassword)
        etPassword2 = findViewById(R.id.etRegPassword2)
        etName = findViewById(R.id.etRegName)
        etEmail = findViewById(R.id.etRegEmail)
        etPhone = findViewById(R.id.etRegPhone)
        etBirth = findViewById(R.id.etRegBirth)
        rgGender = findViewById(R.id.rgGender)
        cbAgree = findViewById(R.id.cbAgree)

        findViewById<Button>(R.id.btnDoRegister).setOnClickListener { register() }
        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }

    override fun onStart() {
        super.onStart()
        Log.i(TAG, "RegistrationActivity: onStart")
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        Log.i(TAG, "RegistrationActivity: onRestoreInstanceState")
        etLogin.setText(savedInstanceState.getString(STATE_LOGIN, ""))
        etPassword.setText(savedInstanceState.getString(STATE_PASSWORD, ""))
        etPassword2.setText(savedInstanceState.getString(STATE_PASSWORD2, ""))
        etName.setText(savedInstanceState.getString(STATE_NAME, ""))
        etEmail.setText(savedInstanceState.getString(STATE_EMAIL, ""))
        etPhone.setText(savedInstanceState.getString(STATE_PHONE, ""))
        etBirth.setText(savedInstanceState.getString(STATE_BIRTH, ""))
        val genderId = savedInstanceState.getInt(STATE_GENDER, -1)
        if (genderId != -1) rgGender.check(genderId) else rgGender.clearCheck()
        cbAgree.isChecked = savedInstanceState.getBoolean(STATE_AGREE, false)
    }

    override fun onResume() {
        super.onResume()
        Log.i(TAG, "RegistrationActivity: onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.i(TAG, "RegistrationActivity: onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.i(TAG, "RegistrationActivity: onStop")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        Log.i(TAG, "RegistrationActivity: onSaveInstanceState")
        outState.putString(STATE_LOGIN, etLogin.text.toString())
        outState.putString(STATE_PASSWORD, etPassword.text.toString())
        outState.putString(STATE_PASSWORD2, etPassword2.text.toString())
        outState.putString(STATE_NAME, etName.text.toString())
        outState.putString(STATE_EMAIL, etEmail.text.toString())
        outState.putString(STATE_PHONE, etPhone.text.toString())
        outState.putString(STATE_BIRTH, etBirth.text.toString())
        outState.putInt(STATE_GENDER, rgGender.checkedRadioButtonId)
        outState.putBoolean(STATE_AGREE, cbAgree.isChecked)
    }

    override fun onRestart() {
        super.onRestart()
        Log.i(TAG, "RegistrationActivity: onRestart")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.i(TAG, "RegistrationActivity: onDestroy")
    }

    // ---------- Логика окна ----------

    private fun register() {
        val login = etLogin.text.toString().trim()
        val password = etPassword.text.toString()
        val password2 = etPassword2.text.toString()
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val birth = etBirth.text.toString().trim()

        // Проверка обязательных полей
        val required = listOf(etLogin, etPassword, etPassword2, etName, etEmail)
        var ok = true
        for (field in required) {
            if (field.text.isNullOrBlank()) {
                field.error = getString(R.string.error_empty_field)
                ok = false
            }
        }
        if (!ok) return

        if (password != password2) {
            etPassword2.error = getString(R.string.error_passwords_differ)
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = getString(R.string.error_bad_email)
            return
        }
        if (rgGender.checkedRadioButtonId == -1) {
            Toast.makeText(this, R.string.error_no_gender, Toast.LENGTH_SHORT).show()
            return
        }
        if (!cbAgree.isChecked) {
            Toast.makeText(this, R.string.error_no_agree, Toast.LENGTH_SHORT).show()
            return
        }

        val gender = findViewById<RadioButton>(rgGender.checkedRadioButtonId).text.toString()

        Prefs.saveUser(this, User(login, password, name, email, phone, birth, gender))
        Toast.makeText(this, R.string.registration_done, Toast.LENGTH_SHORT).show()
        finish() // возвращаемся в окно «Приветствие»
    }
}
