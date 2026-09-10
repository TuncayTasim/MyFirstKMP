package com.example.myfirstkmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.myfirstkmp.data.ReminderDatabase
import com.example.myfirstkmp.data.getReminderDatabase
import kotlin.getValue

class MainActivity : ComponentActivity() {
    private val database: ReminderDatabase by lazy {
        getReminderDatabase(getDatabaseBuilder(applicationContext))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App(
                database = database
            )
        }
    }
}
