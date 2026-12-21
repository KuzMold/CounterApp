package com.example.counterapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.content.edit

private const val SETTINGS_NAME = "counter_settings"
private const val COUNT_KEY = "count"
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                CounterScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounterScreen() {
    val context = LocalContext.current
    val settings = remember { context.getSharedPreferences(SETTINGS_NAME,Context.MODE_PRIVATE)}

    var count by remember { mutableIntStateOf(settings.getInt(COUNT_KEY,0)) }

    LaunchedEffect(count) {
        settings.edit{ putInt( COUNT_KEY, count)}
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Счетчик") }) }
    ){padding->
        Column(
            modifier = Modifier
                .padding(padding)
        ) {
            Text(
                text = count.toString(),
                fontSize = 96.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Button(
                onClick={ count += 1}
            ){
                Text("Вперед")
            }
            Button(
                onClick={ count = 0},
                enabled = count != 0
            ){
                Text("Сброс")
            }
        }
    }

}

