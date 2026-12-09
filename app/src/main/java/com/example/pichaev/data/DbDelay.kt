package com.example.pichaev.data

import android.content.Context
import android.util.Log
import com.example.pichaev.Prefs
object DbDelay {
    fun pause(context: Context) {
        if (!Prefs.isDbDelayEnabled(context)) return
        val ms = Prefs.getDbDelaySeconds(context) * 1000L
        Log.d("Lab6Db", "Thread.sleep($ms), поток: ${Thread.currentThread().name}")
        // Специально блокируем только рабочий поток, как в методичке.
        Thread.sleep(ms)
    }
}
