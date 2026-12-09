package com.example.budilnikapp.view

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.DialogProperties
import com.example.budilnikapp.data.AlarmEntity

@Composable
fun AddAlarmDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
    initialHour: Int? = null,
    initialMinute: Int? = null
) {
    val context = LocalContext.current
    var hour by remember { mutableStateOf(initialHour ?: 7) }
    var minute by remember { mutableStateOf(initialMinute ?: 0) }

    // TimePickerDialog
    val timePickerDialog = remember {
        TimePickerDialog(
            context,
            { _, selectedHour, selectedMinute ->
                hour = selectedHour
                minute = selectedMinute
            },
            hour,
            minute,
            true
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Budilnik") },
        text = {
            Column {
                Text("Vaqtni tanlang")
                Spacer(Modifier.height(8.dp))

                // Soat va daqiqa ko‘rsatuvchi Text, bosganda TimePicker ochiladi
                TextButton(onClick = { timePickerDialog.show() }) {
                    Text(text = String.format("%02d:%02d", hour, minute))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(hour, minute) }) {
                Text("Saqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish")
            }
        },
        properties = DialogProperties(dismissOnClickOutside = true)
    )
}



@Composable
fun DeleteAlarmDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Budilnikni o‘chirish",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm
            ) {
                Text(
                    text = "Ha, o‘chirilsin",
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    text = "Bekor qilish",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    )
}


@Composable
fun UpdateAlarmDialog(
    alarm: AlarmEntity,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    val context = LocalContext.current
    var hour by remember { mutableStateOf(alarm.hour) }
    var minute by remember { mutableStateOf(alarm.minute) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Budilnikni yangilash") },
        text = {
            Column {
                Button(onClick = {
                    val picker = TimePickerDialog(
                        context,
                        { _, h, m ->
                            hour = h
                            minute = m
                        }, hour, minute, true
                    )
                    picker.show()
                }) {
                    Text(String.format("%02d:%02d", hour, minute))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(hour, minute) }) {
                Text("Saqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish")
            }
        }
    )
}

