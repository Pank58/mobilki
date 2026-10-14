package com.example.pichaev

import android.app.Activity
import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import java.util.Calendar

/**
 * Форма регистрации: логин, пароль, ФИО, дата рождения, пол, аватар.
 * Переходов между окнами нет — все обработчики пишут в лог, что они делают.
 */
class RegistrationActivity : Activity() {

    companion object {
        private const val TAG = "RegistrationActivity"
        private const val STATE_AVATAR = "state_avatar"
    }

    private lateinit var ivAvatar: ImageView
    private lateinit var etLogin: EditText
    private lateinit var etPassword: EditText
    private lateinit var etFio: EditText
    private lateinit var etBirth: EditText
    private lateinit var rgGender: RadioGroup

    /** Картинки, из которых выбирается аватар (res/drawable/avatar_1..4.xml). */
    private val avatars = intArrayOf(
        R.drawable.avatar_1,
        R.drawable.avatar_2,
        R.drawable.avatar_3,
        R.drawable.avatar_4
    )

    /** Номер текущего аватара в массиве avatars. */
    private var avatarIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration)

        ivAvatar = findViewById(R.id.ivAvatar)
        etLogin = findViewById(R.id.etLogin)
        etPassword = findViewById(R.id.etPassword)
        etFio = findViewById(R.id.etFio)
        etBirth = findViewById(R.id.etBirth)
        rgGender = findViewById(R.id.rgGender)

        // После поворота экрана возвращаем выбранный аватар.
        if (savedInstanceState != null) {
            avatarIndex = savedInstanceState.getInt(STATE_AVATAR, 0)
            ivAvatar.setImageResource(avatars[avatarIndex])
        }

        // Выбор аватара: кликом по картинке или кнопкой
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

        // Выбор пола
        rgGender.setOnCheckedChangeListener { _, checkedId ->
            val gender = findViewById<RadioButton>(checkedId).text
            Log.i(TAG, "Выбран пол: $gender")
        }

        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            Log.i(TAG, "Нажата кнопка «Зарегистрироваться»: проверка и вывод данных формы")
            register()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_AVATAR, avatarIndex)
    }

    /** Показывает следующий аватар; после последнего — снова первый. */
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
            calendar.get(Calendar.YEAR) - 18,   // по умолчанию — 18 лет назад
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    /** Обработчик кнопки «Зарегистрироваться»: проверяет поля и выводит данные в лог. */
    private fun register() {
        // Проверяем, что все поля заполнены
        var ok = true
        for (field in listOf(etLogin, etPassword, etFio, etBirth)) {
            if (field.text.isNullOrBlank()) {
                field.error = getString(R.string.error_empty_field)
                ok = false
            }
        }
        if (rgGender.checkedRadioButtonId == -1) {
            Toast.makeText(this, R.string.error_no_gender, Toast.LENGTH_SHORT).show()
            ok = false
        }
        if (!ok) {
            Log.i(TAG, "Регистрация не выполнена: заполнены не все поля")
            return
        }

        val gender = findViewById<RadioButton>(rgGender.checkedRadioButtonId).text
        Log.i(TAG, "Данные формы: логин=${etLogin.text}, ФИО=${etFio.text}, " +
                "дата рождения=${etBirth.text}, пол=$gender, аватар №${avatarIndex + 1}")
        Toast.makeText(this, R.string.registration_done, Toast.LENGTH_SHORT).show()
    }
}
