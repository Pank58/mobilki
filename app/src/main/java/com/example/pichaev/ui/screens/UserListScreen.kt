package com.example.pichaev.ui.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pichaev.AVATARS
import com.example.pichaev.Prefs
import com.example.pichaev.R
import kotlinx.coroutines.launch

/** Экран «Список пользователей»: LazyColumn и строка «Добавить» внизу. */
@Composable
fun UserListScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val samples = stringArrayResource(R.array.sample_users)

    // Список пользователей — состояние. При замене списка новым экран перерисуется сам.
    var users by rememberSaveable {
        val start = ArrayList<String>()
        Prefs.loadUser(context)?.let { start.add("${it.fio} (${it.login})") }
        start.addAll(samples)
        mutableStateOf<List<String>>(start)
    }
    var newName by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()      // позиция прокрутки списка
    val scope = rememberCoroutineScope()         // для плавной прокрутки (это suspend-функция)

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        // weight(1f): список занимает всё свободное место, строка добавления остаётся внизу
        LazyColumn(state = listState, modifier = Modifier.weight(1f).fillMaxWidth()) {
            item { ScreenTitle(stringResource(R.string.users_title)) }

            items(users) { name ->
                UserRow(name) {
                    Log.i(TAG, "Нажат пользователь: «$name»")
                    Toast.makeText(context, context.getString(R.string.user_selected, name),
                        Toast.LENGTH_SHORT).show()
                }
                HorizontalDivider()
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                label = { Text(stringResource(R.string.hint_new_user)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                val name = newName.trim().ifEmpty {
                    context.getString(R.string.default_user_name, users.size + 1)
                }
                users = users + name          // новый список = старый + имя
                newName = ""
                // прокрутить к новому элементу (индекс 0 занят заголовком, поэтому users.size)
                scope.launch { listState.animateScrollToItem(users.size) }
                Log.i(TAG, "Нажата кнопка «Добавить»: добавлен «$name», всего ${users.size}")
            }) {
                Text(stringResource(R.string.btn_add))
            }
        }
        OutlinedButton(
            onClick = {
                Log.i(TAG, "Нажата кнопка «Назад» в списке пользователей")
                onBackClick()
            },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text(stringResource(R.string.btn_back))
        }
    }
}

/** Одна строка списка: аватар (выбирается по имени) и имя. */
@Composable
private fun UserRow(name: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
    ) {
        Image(
            painter = painterResource(AVATARS[name.hashCode().mod(AVATARS.size)]),
            contentDescription = stringResource(R.string.avatar_description),
            modifier = Modifier.size(40.dp).clip(CircleShape)
        )
        Spacer(Modifier.width(16.dp))
        Text(name, style = MaterialTheme.typography.titleMedium)
    }
}
