package com.example.pichaev

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import java.util.Calendar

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
        private const val STATE_AVATAR = "state_avatar"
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
    private lateinit var ivAvatar: ImageView

    /** Картинки, из которых выбирается аватар (res/drawable/avatar_1..4.xml). */
    private val avatars = intArrayOf(
        R.drawable.avatar_1,
        R.drawable.avatar_2,
        R.drawable.avatar_3,
        R.drawable.avatar_4
    )

    /** Номер выбранного аватара в массиве avatars. */
    private var avatarIndex = 0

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
        ivAvatar = findViewById(R.id.ivAvatar)

        // Выбор аватара: кликом по картинке или кнопкой «Выбрать аватар»
        ivAvatar.setOnClickListener {
            Log.i(TAG, "Клик по аватару: выбор следующей картинки")
            nextAvatar()
        }
        findViewById<Button>(R.id.btnChooseAvatar).setOnClickListener {
            Log.i(TAG, "Нажата кнопка «Выбрать аватар»: выбор следующей картинки")
            nextAvatar()
        }

        // Дата рождения выбирается в календаре
        etBirth.setOnClickListener {
            Log.i(TAG, "Клик по полю «Дата рождения»: открытие календаря")
            showDatePicker()
        }

        findViewById<Button>(R.id.btnDoRegister).setOnClickListener {
            Log.i(TAG, "Нажата кнопка «Зарегистрироваться»: проверка введённых данных")
            register()
        }
        findViewById<Button>(R.id.btnBack).setOnClickListener {
            Log.i(TAG, "Нажата кнопка «Назад»: закрытие окна регистрации")
            finish()
        }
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
        avatarIndex = savedInstanceState.getInt(STATE_AVATAR, 0)
        ivAvatar.setImageResource(avatars[avatarIndex])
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
        outState.putInt(STATE_AVATAR, avatarIndex)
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

    /** Показывает следующий аватар из массива; после последнего — снова первый. */
    private fun nextAvatar() {
        avatarIndex = (avatarIndex + 1) % avatars.size
        ivAvatar.setImageResource(avatars[avatarIndex])
        Log.i(TAG, "Выбран аватар №${avatarIndex + 1}")
    }

    /** Открывает диалог выбора даты и записывает выбранную дату в поле. */
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, day ->
                // month считается с нуля: январь = 0, поэтому прибавляем 1
                val date = String.format("%02d.%02d.%04d", day, month + 1, year)
                etBirth.setText(date)
                Log.i(TAG, "Выбрана дата рождения: $date")
            },
            calendar.get(Calendar.YEAR) - 18,      // по умолчанию — 18 лет назад
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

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
        if (!ok) {
            Log.i(TAG, "Регистрация отменена: не заполнены обязательные поля")
            return
        }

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
        Log.i(TAG, "Пользователь «$login» сохранён (аватар №${avatarIndex + 1})")
        Toast.makeText(this, R.string.registration_done, Toast.LENGTH_SHORT).show()
        finish() // возвращаемся в окно «Приветствие»
    }
}
