package com.example.pichaev.ui.screens

import android.os.Handler
import android.os.Looper
import android.os.Message
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember


class ThreadTask {
    private companion object {
        const val MESSAGE_RESULT = 1
    }

    private class UiResult(val deliver: () -> Unit)

    @Volatile
    private var disposed = false

    private val handler = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            if (msg.what == MESSAGE_RESULT && !disposed) {
                (msg.obj as? UiResult)?.deliver?.invoke()
            }
        }
    }

    fun <T> execute(
        name: String,
        background: () -> T,
        onResult: (Result<T>) -> Unit
    ) {
        Thread({
            Log.d("Lab6Db", "Начало: $name, поток: ${Thread.currentThread().name}")
            val result: Result<T> = try {
                Result.success(background())
            } catch (e: Exception) {
                Result.failure(e)
            }

            if (!disposed) {
                val message = Message.obtain().apply {
                    what = MESSAGE_RESULT
                    obj = UiResult { onResult(result) }
                }
                handler.sendMessage(message)
            }
        }, "Lab6-$name").start()
    }

    fun dispose() {
        disposed = true
        handler.removeCallbacksAndMessages(null)
    }
}


@Composable
fun rememberThreadTask(): ThreadTask {
    val task = remember { ThreadTask() }
    DisposableEffect(task) {
        onDispose { task.dispose() }
    }
    return task
}
