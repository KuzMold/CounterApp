package com.example.counterapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit

private const val SETTINGS_NAME = "counter_settings"
private const val COUNT_KEY = "count"
private const val STEP_KEY = "step"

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
    val settings = remember { context.getSharedPreferences(SETTINGS_NAME, Context.MODE_PRIVATE) }

    var count by remember { mutableIntStateOf(settings.getInt(COUNT_KEY, 0)) }
    var step by remember { mutableIntStateOf(settings.getInt(STEP_KEY, 1)) }

    LaunchedEffect(count, step) {
        settings.edit {
            putInt(COUNT_KEY, count)
            putInt(STEP_KEY, step)
        }
    }
    val steps: List<Int> = listOf(1, 5, 10, 20)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Счетчик") },
                actions = {
                    IconButton(onClick = { count = 0 }, enabled = count != 0) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Сбросить"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Шаг",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    steps.forEach { value ->
                        FilterChip(
                            selected = step == value,
                            onClick = { step = value },
                            label = { Text("+$value") }
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = count,
                contentAlignment = Alignment.Center,
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    (slideInVertically { it / 2 * direction } + fadeIn())
                        .togetherWith(slideOutVertically { -it / 2 * direction } + fadeOut())
                        .using(SizeTransform(clip = false))
                },
                label = "counter_animation"
            ) { targetCount ->
                Text(
                    text = targetCount.toString(),
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledIconButton(
                    onClick = { count = (count - step).coerceAtLeast(0) },
                    enabled = count > 0,
                    modifier = Modifier.size(72.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Уменьшить",
                        modifier = Modifier.size(32.dp)
                    )
                }
                Button(
                    onClick = { count = 0 },
                    enabled = count != 0,
                    modifier = Modifier
                        .height(72.dp)
                        .width(150.dp)
                ) {
                    Text("Сброс")
                }
                FilledIconButton(
                    onClick = { count += step },
                    modifier = Modifier.size(72.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Увеличить",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}

