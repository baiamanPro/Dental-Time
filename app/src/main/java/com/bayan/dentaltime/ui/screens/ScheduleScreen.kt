package com.bayan.dentaltime.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bayan.dentaltime.data.Appointment
import com.bayan.dentaltime.viewmodel.AppointmentViewModel
import com.bayan.dentaltime.viewmodel.CalendarMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(vm: AppointmentViewModel) {
    val currentDate by vm.currentDate.collectAsState()
    val mode by vm.mode.collectAsState()
    val appointments by vm.appointments.collectAsState()
    
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedAppointment by remember { mutableStateOf<Appointment?>(null) }

    val iosBackgroundColor = Color(0xFFF2F2F7)
    val iosBlue = Color(0xFF007AFF)

    Scaffold(
        containerColor = iosBackgroundColor,
        topBar = {
            Column(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.8f))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DentalTime",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        )
                    )
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add", tint = iosBlue)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp),
                    color = Color(0xFFE3E3E8),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(modifier = Modifier.padding(2.dp)) {
                        CalendarMode.values().forEach { m ->
                            val isSelected = mode == m
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable { vm.setMode(m) },
                                color = if (isSelected) Color.White else Color.Transparent,
                                shape = RoundedCornerShape(6.dp),
                                shadowElevation = if (isSelected) 2.dp else 0.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = when(m) {
                                            CalendarMode.DAY -> "День"
                                            CalendarMode.WEEK -> "Неделя"
                                            CalendarMode.MONTH -> "Месяц"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (isSelected) Color.Black else Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { 
                        vm.setDate(when(mode) {
                            CalendarMode.DAY -> currentDate.minusDays(1)
                            CalendarMode.WEEK -> currentDate.minusWeeks(1)
                            CalendarMode.MONTH -> currentDate.minusMonths(1)
                        })
                    }) {
                        Icon(Icons.Default.KeyboardArrowLeft, "Prev", tint = iosBlue)
                    }
                    
                    Text(
                        text = when(mode) {
                            CalendarMode.DAY -> currentDate.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru")))
                            CalendarMode.WEEK -> "Неделя " + currentDate.format(DateTimeFormatter.ofPattern("d MMM", Locale("ru")))
                            CalendarMode.MONTH -> currentDate.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale("ru")))
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    IconButton(onClick = { 
                        vm.setDate(when(mode) {
                            CalendarMode.DAY -> currentDate.plusDays(1)
                            CalendarMode.WEEK -> currentDate.plusWeeks(1)
                            CalendarMode.MONTH -> currentDate.plusMonths(1)
                        })
                    }) {
                        Icon(Icons.Default.KeyboardArrowRight, "Next", tint = iosBlue)
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (appointments.isEmpty() && mode != CalendarMode.DAY) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "Записей нет", 
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Crossfade(targetState = mode) { currentMode ->
                    when (currentMode) {
                        CalendarMode.DAY -> DayView(appointments) { selectedAppointment = it }
                        CalendarMode.WEEK -> WeekView(appointments) { selectedAppointment = it }
                        CalendarMode.MONTH -> MonthView(appointments) { selectedAppointment = it }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddAppointmentDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, notes, hour ->
                vm.add(
                    Appointment(
                        patientName = name,
                        phone = "",
                        notes = notes,
                        date = currentDate.toString(),
                        startHour = hour,
                        duration = 1,
                    ),
                )
                showAddDialog = false
            },
        )
    }

    selectedAppointment?.let { app ->
        AppointmentDetailDialog(
            appointment = app,
            onDismiss = { selectedAppointment = null },
            onDelete = {
                vm.delete(app)
                selectedAppointment = null
            }
        )
    }
}

@Composable
fun DayView(appointments: List<Appointment>, onAppClick: (Appointment) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        val hours = 8..20
        items(hours.toList()) { hour ->
            val appointment = appointments.find { it.startHour == hour }
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = String.format(Locale.getDefault(), "%02d:00", hour),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    modifier = Modifier.width(48.dp)
                )
                
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .padding(start = 8.dp)
                        .clickable { appointment?.let { onAppClick(it) } },
                    color = if (appointment != null) Color(0xFFE1F5FE) else Color.White,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (appointment != null) {
                        Row {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(4.dp)
                                    .background(Color(0xFF0288D1))
                            )
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    appointment.patientName, 
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    appointment.notes, 
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.DarkGray,
                                    maxLines = 1
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Color(0xFFE5E5EA))
                                .align(Alignment.CenterVertically)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeekView(appointments: List<Appointment>, onAppClick: (Appointment) -> Unit) {
    val grouped = remember(appointments) {
        appointments.groupBy { it.date }.toList().sortedBy { it.first }
    }
    
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        items(grouped) { (dateStr, apps) ->
            Text(
                text = LocalDate.parse(dateStr).format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("ru"))),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(vertical = 8.dp),
                color = Color(0xFF007AFF)
            )
            apps.forEach { app ->
                AppointmentItem(app, onAppClick)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun MonthView(appointments: List<Appointment>, onAppClick: (Appointment) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        items(appointments.sortedBy { it.date }) { app ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                 Text(
                    text = LocalDate.parse(app.date).format(DateTimeFormatter.ofPattern("dd.MM")),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.width(44.dp),
                    color = Color.Gray
                )
                AppointmentItem(app, onAppClick)
            }
        }
    }
}

@Composable
fun AppointmentItem(app: Appointment, onClick: (Appointment) -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick(app) },
        color = Color.White,
        shape = RoundedCornerShape(10.dp),
        shadowElevation = 1.dp
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                String.format(Locale.getDefault(), "%02d:00", app.startHour),
                fontWeight = FontWeight.Bold,
                color = Color(0xFF007AFF),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text(app.patientName, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                if (app.notes.isNotEmpty()) {
                    Text(app.notes, style = MaterialTheme.typography.bodySmall, color = Color.Gray, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun AppointmentDetailDialog(
    appointment: Appointment,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Детали записи", fontWeight = FontWeight.Bold) },
        containerColor = Color.White,
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                DetailRow("Пациент", appointment.patientName)
                DetailRow("Дата", LocalDate.parse(appointment.date).format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru"))))
                DetailRow("Время", String.format(Locale.getDefault(), "%02d:00", appointment.startHour))
                if (appointment.notes.isNotEmpty()) {
                    DetailRow("Заметки", appointment.notes)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть", color = Color(0xFF007AFF))
            }
        },
        dismissButton = {
            TextButton(onClick = onDelete) {
                Text("Удалить запись", color = Color.Red)
            }
        }
    )
}

@Composable
fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun AddAppointmentDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var hourStr by remember { mutableStateOf("8") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новая запись", fontWeight = FontWeight.Bold) },
        containerColor = Color.White,
        text = {
            Column {
                OutlinedTextField(
                    value = name, 
                    onValueChange = { name = it }, 
                    label = { Text("Имя пациента") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = notes, 
                    onValueChange = { notes = it }, 
                    label = { Text("Заметки") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = hourStr, 
                    onValueChange = { hourStr = it }, 
                    label = { Text("Час (8-20)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    val h = hourStr.toIntOrNull() ?: 8
                    onConfirm(name, notes, h) 
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = Color(0xFF007AFF))
            }
        }
    )
}
