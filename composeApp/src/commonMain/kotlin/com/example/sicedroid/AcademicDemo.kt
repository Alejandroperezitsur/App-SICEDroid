package com.example.sicedroid

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sicedroid.ui.AcademicOptionCard

private enum class DemoPage { HOME, SCHEDULE, GRADES }

private data class SampleClass(val time: String, val subject: String, val room: String)
private data class SampleGrade(val subject: String, val score: Int)
private val weekdays = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes")
private val sampleSchedule = listOf(
    listOf(SampleClass("09:00–10:00", "Programación web", "Lab. 2"), SampleClass("11:00–12:00", "Redes", "Aula B12")),
    listOf(SampleClass("10:00–11:00", "Bases de datos", "Lab. 1")),
    listOf(SampleClass("09:00–10:00", "Programación web", "Lab. 2")),
    listOf(SampleClass("10:00–11:00", "Bases de datos", "Lab. 1")),
    listOf(SampleClass("11:00–12:00", "Redes", "Aula B12")),
)
private val sampleGrades = listOf(
    listOf(SampleGrade("Programación web", 90), SampleGrade("Bases de datos", 88), SampleGrade("Redes", 95)),
    listOf(SampleGrade("Programación web", 92), SampleGrade("Bases de datos", 91), SampleGrade("Redes", 96)),
)

@Composable
internal fun AcademicDemo(onExit: () -> Unit) {
    var page by rememberSaveable { mutableStateOf(DemoPage.HOME.name) }
    var day by rememberSaveable { mutableIntStateOf(0) }
    var period by rememberSaveable { mutableIntStateOf(0) }
    val current = DemoPage.valueOf(page)
    val goHome = { page = DemoPage.HOME.name }
    val next = sampleSchedule.first().first()

    HandleSystemBack(enabled = current != DemoPage.HOME, onBack = goHome)
    MaterialTheme(colorScheme = sicedroidColors) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primary) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("SICEDroid", style = MaterialTheme.typography.titleLarge)
                            Text("Datos de ejemplo", style = MaterialTheme.typography.labelMedium)
                        }
                        if (current != DemoPage.HOME) {
                            TextButton(onClick = goHome, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onPrimary)) {
                                Text("Inicio")
                            }
                        }
                    }
                }
                key(current) {
                    Column(
                        Modifier.weight(1f).widthIn(max = 700.dp).fillMaxWidth()
                            .verticalScroll(rememberScrollState()).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        when (current) {
                            DemoPage.HOME -> {
                                Text("Inicio académico", style = MaterialTheme.typography.headlineMedium)
                                Text("Sexto semestre · Ingeniería en Sistemas")
                                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Próxima clase", style = MaterialTheme.typography.labelLarge)
                                        Text(next.subject, style = MaterialTheme.typography.titleLarge)
                                        Text("Lunes · ${next.time} · ${next.room}")
                                    }
                                }
                                AcademicOptionCard("Horario", "Clases, horas y aulas", Icons.Default.DateRange, MaterialTheme.colorScheme.secondaryContainer) {
                                    page = DemoPage.SCHEDULE.name
                                }
                                AcademicOptionCard("Calificaciones", "Resultados por periodo", Icons.Default.Grade, MaterialTheme.colorScheme.tertiaryContainer) {
                                    page = DemoPage.GRADES.name
                                }
                                TextButton(onClick = onExit) { Text("Volver a iniciar sesión") }
                            }
                            DemoPage.SCHEDULE -> {
                                Text("Horario", style = MaterialTheme.typography.headlineMedium)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(weekdays.size) { index ->
                                        FilterChip(selected = day == index, onClick = { day = index }, label = { Text(weekdays[index]) })
                                    }
                                }
                                Text(weekdays[day], style = MaterialTheme.typography.titleMedium)
                                sampleSchedule[day].forEach { lesson ->
                                    AcademicResult(lesson.subject, lesson.room, lesson.time)
                                }
                            }
                            DemoPage.GRADES -> {
                                Text("Calificaciones", style = MaterialTheme.typography.headlineMedium)
                                val periods = listOf("Primer parcial", "Finales")
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    periods.forEachIndexed { index, label ->
                                        FilterChip(selected = period == index, onClick = { period = index }, label = { Text(label) })
                                    }
                                }
                                sampleGrades[period].forEach { grade ->
                                    AcademicResult(grade.subject, periods[period], grade.score.toString())
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AcademicResult(title: String, detail: String, value: String) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(value, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}
