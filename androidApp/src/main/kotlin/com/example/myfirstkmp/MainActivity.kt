package com.example.myfirstkmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.myfirstkmp.data.getReminderDatabase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App(
                database = getReminderDatabase(getDatabaseBuilder(this@MainActivity))
            )
        }
    }
}

@Preview
@Composable
fun AppActivityPreview() {
    val database = getReminderDatabase(getDatabaseBuilder(LocalContext.current))
    App(database)
}
