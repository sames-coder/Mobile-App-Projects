package com.example.budilnikapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.budilnikapp.receiver.AlarmService
import com.example.budilnikapp.ui.theme.BudilnikAppTheme
import kotlin.random.Random

class AlarmDismissActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            BudilnikAppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DismissDialog(
                        onCorrect = {
                            stopAlarmService()
                            finish()
                        }
                    )
                }
            }
        }
    }

    @Composable
    fun DismissDialog(onCorrect: () -> Unit) {
        // Random matematik masala
        val operators = listOf("+", "-", "*")
        val num1 = remember { Random.nextInt(1, 20) }
        val num2 = remember { Random.nextInt(1, 20) }
        val operator = remember { operators.random() }

        val correctAnswer = when (operator) {
            "+" -> num1 + num2
            "-" -> num1 - num2
            "*" -> num1 * num2
            else -> 0
        }

        // Random string
        val randomString = remember {
            (1..8).map { (('a'..'z') + ('0'..'9')).random() }.joinToString("")
        }

        var userMath by remember { mutableStateOf("") }
        var userString by remember { mutableStateOf("") }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Alarmni o'chirish uchun 2 shartni bajaring",
                style = MaterialTheme.typography.titleMedium
            )

            // Matematik masala
            Text("Matematik masala: $num1 $operator $num2 = ?")
            OutlinedTextField(
                value = userMath,
                onValueChange = { userMath = it },
                label = { Text("Javobingiz") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Random string
            Text("Random kod: $randomString")
            OutlinedTextField(
                value = userString,
                onValueChange = { userString = it },
                label = { Text("Kod kiriting") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (userMath.toIntOrNull() == correctAnswer && userString == randomString) {
                        onCorrect()
                    } else {
                        Toast.makeText(
                            this@AlarmDismissActivity,
                            "Xato! Qayta urinib ko‘ring",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Tasdiqlash")
            }
        }
    }

    private fun stopAlarmService() {
        val intent = Intent(this, AlarmService::class.java)
        stopService(intent)
    }
}
