package com.example.pichaev

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

/** Окно «Меню». */
class MenuActivity : BaseActivity() {

    companion object {
        private const val TAG = "MenuActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        // Достаём логин, переданный из HelloActivity через Intent
        val login = intent.getStringExtra(HelloActivity.EXTRA_LOGIN) ?: ""
        findViewById<TextView>(R.id.tvWelcome).text = getString(R.string.menu_welcome, login)

        findViewById<Button>(R.id.btnStart).setOnClickListener {
            Toast.makeText(this, R.string.start_stub, Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        findViewById<Button>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        findViewById<Button>(R.id.btnReport).setOnClickListener { showReportDialog() }
        findViewById<Button>(R.id.btnMenuExit).setOnClickListener {
            finish() // выход из аккаунта — возврат к окну «Приветствие»
        }
    }

    /** Диалог выбора: написать письмо или позвонить. */
    private fun showReportDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.report_title)
            .setItems(R.array.report_options) { _, which ->
                if (which == 0) sendEmail() else dialSupport()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    /** Неявный Intent: открыть почтовое приложение. */
    private fun sendEmail() {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:") // только почтовые приложения
            putExtra(Intent.EXTRA_EMAIL, arrayOf(getString(R.string.support_email)))
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.report_subject))
        }
        startImplicit(intent, R.string.error_no_email_app)
    }

    /** Неявный Intent: открыть приложение для звонков с набранным номером. */
    private fun dialSupport() {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:" + getString(R.string.support_phone))
        }
        startImplicit(intent, R.string.error_no_dial_app)
    }

    private fun startImplicit(intent: Intent, errorMessage: Int) {
        // resolveActivity проверяет, есть ли в системе приложение для этого Intent.
        // Начиная с Android 11 для этого нужен блок <queries> в манифесте.
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Log.e(TAG, getString(errorMessage))
            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
        }
    }
}
