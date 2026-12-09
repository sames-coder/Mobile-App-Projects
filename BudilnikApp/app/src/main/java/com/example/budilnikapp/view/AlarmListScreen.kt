package com.example.budilnikapp.view

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.budilnikapp.data.AlarmEntity


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmListScreen(viewModel: AlarmViewModel,navController: NavController) {

    val alarms by viewModel.alarms.collectAsState()
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp

    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var alarmToDelete by remember { mutableStateOf<AlarmEntity?>(null) }
    var alarmToUpdate by remember { mutableStateOf<AlarmEntity?>(null) }

    val sortedAlarms = remember(alarms) {
        alarms.sortedBy { it.hour * 60 + it.minute }
    }

    val gradientBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Budilnik") },
                actions = {
                    IconButton(onClick = { navController.navigate("setting") }) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Sozlamalar",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.background(gradientBrush)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                elevation = FloatingActionButtonDefaults.elevation(8.dp),
                modifier = Modifier.padding(
                    end = if (screenWidth > 600) 32.dp else 16.dp,
                    bottom = if (screenWidth > 600) 32.dp else 16.dp
                )
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Alarm",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background) // <-- Column fonini ham background qilamiz
                .padding(padding)
                .padding(16.dp)
        ) {
            if (alarms.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Budilnik qo‘shilmagan",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sortedAlarms, key = { it.id }) { alarm ->
                        var expanded by remember { mutableStateOf(false) }

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = String.format("%02d:%02d", alarm.hour, alarm.minute),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = alarm.isEnabled,
                                        onCheckedChange = { isChecked ->
                                            viewModel.toggleAlarm(alarm, isChecked)
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                            checkedTrackColor = MaterialTheme.colorScheme.primary
                                        )
                                    )

                                    Box {
                                        IconButton(onClick = { expanded = true }) {
                                            Icon(
                                                Icons.Default.MoreVert,
                                                contentDescription = "More",
                                                tint = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        DropdownMenu(
                                            expanded = expanded,
                                            onDismissRequest = { expanded = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("Update") },
                                                onClick = {
                                                    expanded = false
                                                    alarmToUpdate = alarm
                                                    showUpdateDialog = true
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Delete") },
                                                onClick = {
                                                    expanded = false
                                                    alarmToDelete = alarm
                                                    showDeleteDialog = true
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }

        // Dialoglar
        if (showAddDialog) {
            AddAlarmDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { h, m ->
                    viewModel.addAlarm(h, m)
                    showAddDialog = false
                }
            )
        }

        if (showDeleteDialog && alarmToDelete != null) {
            DeleteAlarmDialog(
                onDismiss = { showDeleteDialog = false },
                onConfirm = {
                    viewModel.deleteAlarm(alarmToDelete!!)
                    showDeleteDialog = false
                    alarmToDelete = null
                }
            )
        }

        if (showUpdateDialog && alarmToUpdate != null) {
            UpdateAlarmDialog(
                alarm = alarmToUpdate!!,
                onDismiss = { showUpdateDialog = false; alarmToUpdate = null },
                onConfirm = { h, m ->
                    viewModel.updateAlarm(alarmToUpdate!!, h, m)
                    showUpdateDialog = false
                    alarmToUpdate = null
                }
            )
        }
    }
}
