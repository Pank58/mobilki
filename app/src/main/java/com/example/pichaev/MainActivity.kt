package com.example.pichaev

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.pichaev.ui.screens.LoginScreen
import com.example.pichaev.ui.screens.MenuScreen
import com.example.pichaev.ui.screens.ProfileScreen
import com.example.pichaev.ui.screens.RegistrationScreen
import com.example.pichaev.ui.screens.SettingsScreen
import com.example.pichaev.ui.screens.TAG
import com.example.pichaev.ui.screens.UserListScreen
import com.example.pichaev.ui.theme.PichaevTheme

/** Все экраны приложения. */
enum class Screen { Login, Registration, Menu, Profile, Settings, Users }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Log.i(TAG, "MainActivity: onCreate")

        setContent {
            // Тема хранится в состоянии
            var isDark by rememberSaveable { mutableStateOf(Prefs.isNightMode(this@MainActivity)) }

            PichaevTheme(darkTheme = isDark) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    Box(Modifier.padding(innerPadding)) {
                        PichaevApp(
                            isDark = isDark,
                            onDarkChange = { dark ->
                                isDark = dark
                                Prefs.setNightMode(this@MainActivity, dark)
                            },
                            onExit = { finish() }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Корневой компонент: хранит, какой экран открыт, и показывает его.
 * Переход между окнами = изменение состояния screen.
 */
@Composable
fun PichaevApp(
    isDark: Boolean,
    onDarkChange: (Boolean) -> Unit,
    onExit: () -> Unit
) {
    var screen by rememberSaveable { mutableStateOf(Screen.Login) }
    var login by rememberSaveable { mutableStateOf("") }

    // Системная кнопка «Назад»
    BackHandler(enabled = screen != Screen.Login) {
        screen = when (screen) {
            Screen.Profile, Screen.Settings, Screen.Users -> Screen.Menu
            else -> Screen.Login
        }
    }

    when (screen) {
        Screen.Login -> LoginScreen(
            onLoginSuccess = { userLogin ->
                login = userLogin
                screen = Screen.Menu
            },
            onRegisterClick = { screen = Screen.Registration },
            onExitClick = onExit
        )

        Screen.Registration -> RegistrationScreen(
            onRegistered = { screen = Screen.Login },
            onBackClick = { screen = Screen.Login }
        )

        Screen.Menu -> MenuScreen(
            login = login,
            onStartClick = { screen = Screen.Users },
            onProfileClick = { screen = Screen.Profile },
            onSettingsClick = { screen = Screen.Settings },
            onExitClick = { screen = Screen.Login }
        )

        Screen.Profile -> ProfileScreen(onBackClick = { screen = Screen.Menu })

        Screen.Settings -> SettingsScreen(
            isDark = isDark,
            onDarkChange = onDarkChange,
            onBackClick = { screen = Screen.Menu }
        )

        Screen.Users -> UserListScreen(onBackClick = { screen = Screen.Menu })
    }
}
