package com.studysync.ui.components
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@Composable
fun Metric(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.headlineMedium)
        }
    }
}
@Composable
fun EntryDialog(title: String, labels: List<String>, close:() -> Unit, extra:@Composable () -> Unit = {
}, save:(List<String>) -> Unit) {
    val values = remember {
        mutableStateListOf<String>().apply {
            addAll(labels.map {
                ""
            })
        }
    }
    AlertDialog(onDismissRequest = close, title = {
        Text(title)
    }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            extra()
            labels.forEachIndexed {
                i, l -> OutlinedTextField(values[i], {
                    values[i] = it
                }, label = {
                    Text(l)
                }, singleLine = true)
            }
        }
    }, confirmButton = {
        TextButton(onClick = {
            save(values.toList())
        }, enabled = values.all {
            it.isNotBlank()
        }) {
            Text("Save")
        }
    }, dismissButton = {
        TextButton(onClick = close) {
            Text("Cancel")
        }
    })
}
