package com.example.pichaev

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast

/**
 * Окно «Список пользователей»: ListView + поле ввода и кнопка «Добавить» внизу.
 * Данные хранятся в списке users, а ArrayAdapter связывает их с ListView.
 */
class UserListActivity : BaseActivity() {

    companion object {
        private const val TAG = "UserListActivity"
        private const val STATE_USERS = "state_users"
    }

    /** Источник данных для списка. */
    private val users = ArrayList<String>()

    /** Адаптер — посредник между списком users и ListView. */
    private lateinit var adapter: ArrayAdapter<String>

    private lateinit var lvUsers: ListView
    private lateinit var etNewUser: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_list)
        Log.i(TAG, "UserListActivity: onCreate")

        // 1. Заполняем источник данных
        if (savedInstanceState != null) {
            // после поворота экрана — восстанавливаем список из Bundle
            users.addAll(savedInstanceState.getStringArrayList(STATE_USERS) ?: arrayListOf())
            Log.i(TAG, "Список восстановлен после пересоздания: ${users.size} шт.")
        } else {
            loadInitialUsers()
        }

        // 2. Создаём адаптер: контекст, макет строки, id TextView в нём, данные
        adapter = ArrayAdapter(this, R.layout.item_user, R.id.itemContent, users)

        // 3. Устанавливаем адаптер в ListView
        lvUsers = findViewById(R.id.lvUsers)
        lvUsers.adapter = adapter

        // Нажатие на строку списка
        lvUsers.setOnItemClickListener { _, _, position, _ ->
            val name = users[position]
            Log.i(TAG, "Нажат элемент списка №${position + 1}: «$name»")
            Toast.makeText(this, getString(R.string.user_selected, name), Toast.LENGTH_SHORT).show()
        }

        etNewUser = findViewById(R.id.etNewUser)
        findViewById<Button>(R.id.btnAddUser).setOnClickListener { addUser() }
    }

    /** Начальные данные: зарегистрированный пользователь (если есть) и примеры из strings_lab3.xml. */
    private fun loadInitialUsers() {
        val registered = Prefs.loadUser(this)
        if (registered != null) {
            users.add("${registered.name} (${registered.login})")
        }
        users.addAll(resources.getStringArray(R.array.sample_users))
        Log.i(TAG, "Загружен начальный список: ${users.size} шт.")
    }

    /** Обработчик кнопки «Добавить». */
    private fun addUser() {
        var name = etNewUser.text.toString().trim()
        if (name.isEmpty()) {
            // если поле пустое — придумываем имя сами
            name = getString(R.string.default_user_name, users.size + 1)
        }

        users.add(name)                 // меняем данные…
        adapter.notifyDataSetChanged()  // …и сообщаем адаптеру, чтобы список перерисовался
        lvUsers.smoothScrollToPosition(users.size - 1)
        etNewUser.text.clear()

        Log.i(TAG, "Нажата кнопка «Добавить»: добавлен «$name», всего ${users.size} шт.")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList(STATE_USERS, users)
        Log.i(TAG, "UserListActivity: onSaveInstanceState, сохранено ${users.size} шт.")
    }
}
