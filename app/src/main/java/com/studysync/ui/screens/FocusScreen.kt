package com.studysync.ui.screens
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studysync.data.*
import com.studysync.ui.*
import com.studysync.ui.components.*
import android.os.SystemClock
import kotlinx.coroutines.delay
import androidx.compose.runtime.saveable.rememberSaveable
/** The monotonic deadline avoids drift while the screen is backgrounded. */
@Composable
fun FocusScreen(store: StudyRecords) {
    var duration by rememberSaveable {
        mutableStateOf(25)
    }
    var remaining by rememberSaveable {
        mutableStateOf(25*60L)
    }
    var deadline by rememberSaveable {
        mutableStateOf(0L)
    }
    LaunchedEffect(deadline) {
        while (deadline>0) {
            remaining = ((deadline-SystemClock.elapsedRealtime()+999)/1000).coerceAtLeast(0)
            if (remaining==0L) {
                store.add(
                    "Study history",
                    StudyRecord("Focus session", java.util.Date().toString(), duration.toDouble())
                )
                deadline = 0
                break
            }
            delay(200)
        }
    }
    Text("Focus session", style = MaterialTheme.typography.headlineMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(25, 5, 15).forEach {
            m -> FilterChip(selected = duration==m, onClick = {
                deadline = 0
                duration = m
                remaining = m*60L
            }, label = {
                Text("$m min")
            })
        }
    }
    Card {
        Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
            CircularProgressIndicator(progress = {
                remaining.toFloat()/(duration*60)
            }, modifier = Modifier.size(220.dp), strokeWidth = 9.dp)
            Text("%02d:%02d".format(remaining/60, remaining%60), style = MaterialTheme.typography.displayLarge)
            }
            Button(onClick = {
                if (deadline>0) {
                    deadline = 0
                }else {
                    if (remaining==0L)remaining = duration*60L
                    deadline = SystemClock.elapsedRealtime()+remaining*1000
                }
            }) {
                Text(if (deadline>0)"Pause" else "Start / resume")
            }
            TextButton(onClick = {
                deadline = 0
                remaining = duration*60L
            }) {
                Text("Reset")
            }
        }
    }
    Text("Completed sessions are saved. Keep this screen open during a session. Background notifications are not available.")
}
