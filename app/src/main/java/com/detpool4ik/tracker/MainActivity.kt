package com.detpool4ik.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.detpool4ik.tracker.data.TrackerDatabase
import com.detpool4ik.tracker.ui.theme.MyApplicationTheme

// MainActivity — только точка входа в приложение.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Открываем базу данных на телефоне.
        val database = TrackerDatabase.get(applicationContext)
        val dao = database.dao()

        // Запускаем интерфейс и подключаем тему из базового проекта.
        setContent {
            MyApplicationTheme {
                TrackerApp(dao)
            }
        }
    }
}
