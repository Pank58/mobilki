package com.example.pichaev

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import android.widget.ImageView
import kotlin.random.Random

/**
 * Список пользователей: ListView и строка добавления внизу.
 * Данные хранятся в списке users, а ArrayAdapter связывает их с ListView.
 */
class UserListActivity : Activity() {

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

    private val avatars = intArrayOf(
        R.drawable.avatar_1,
        R.drawable.avatar_2,
        R.drawable.avatar_3,
        R.drawable.avatar_4
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_list)

        // Источник данных
        if (savedInstanceState != null) {
            users.addAll(savedInstanceState.getStringArrayList(STATE_USERS) ?: arrayListOf())
        } else {
            users.addAll(resources.getStringArray(R.array.sample_users))
        }
        Log.i(TAG, "Список загружен: ${users.size} шт.")

        // Создаём адаптер
        adapter = object : ArrayAdapter<String>(this, R.layout.item_user, R.id.itemContent, users) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent )
                val randint=Random.nextInt()
                val avatar = avatars[randint.mod(avatars.size)]
                view.findViewById<ImageView>(R.id.itemAvatar).setImageResource(avatar)
                return view
            }
        }

        // Устанавливаем адаптер в ListView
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

    /** Обработчик кнопки «Добавить». */
    private fun addUser() {
        var name = etNewUser.text.toString().trim()
        if (name.isEmpty()) {
            name = getString(R.string.default_user_name, users.size + 1)
        }

        users.add(name)
        adapter.notifyDataSetChanged()  // сообщение адаптеру, чтобы список перерисовался
        lvUsers.smoothScrollToPosition(users.size - 1)
        etNewUser.text.clear()

        Log.i(TAG, "Нажата кнопка «Добавить»: добавлен «$name», всего ${users.size} шт.")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList(STATE_USERS, users)
    }
}
