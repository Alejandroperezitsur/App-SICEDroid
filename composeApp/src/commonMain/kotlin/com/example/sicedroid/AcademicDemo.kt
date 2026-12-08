package com.example.sicedroid

import androidx.compose.foundation.layout.*
import kotlin.math.roundToInt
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

private data class Course(val name: String, val room: String, val marks: List<Int>) {
    fun grade(period: Int) = marks.getOrElse(period) { marks.average().roundToInt() }
}
private data class Lesson(val course: Course, val start: Int) {
    val time get() = "${start.toString().padStart(2, '0')}:00–${(start + 1).toString().padStart(2, '0')}:00"
}
private val weekdays = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes")
private val periods = listOf("Parcial 1", "Parcial 2", "Parcial 3", "Finales")
private val courses = listOf(
    Course("Programación web", "Lab. 2", listOf(88, 92, 96)),
    Course("Bases de datos", "Lab. 1", listOf(84, 89, 94)),
    Course("Redes", "Lab. 3", listOf(93, 96, 99)),
    Course("Ingeniería de software", "Aula B12", listOf(90, 88, 94)),
    Course("Sistemas operativos", "Lab. 4", listOf(82, 90, 92)),
    Course("Métodos numéricos", "Aula A04", listOf(85, 87, 95))
)
private val sampleSchedule = listOf(
    listOf(0, 3, 4, 1), listOf(1, 2, 5), listOf(3, 0, 5, 4),
    listOf(1, 4, 2), listOf(5, 2, 3, 0)
).map { day -> day.mapIndexed { index, course -> Lesson(courses[course], listOf(8, 9, 11, 12)[index]) } }
private const val referenceDay = 1
private const val referenceHour = 10

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AcademicDemo(onExit: () -> Unit) {
    var page by rememberSaveable { mutableStateOf(DemoPage.HOME.name) }
    var day by rememberSaveable { mutableIntStateOf(0) }
    var period by rememberSaveable { mutableIntStateOf(0) }
    val current = DemoPage.valueOf(page)
    val goHome = { page = DemoPage.HOME.name }
    val next = sampleSchedule[referenceDay].first { it.start >= referenceHour }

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
                                        Text(next.course.name, style = MaterialTheme.typography.titleLarge)
                                        Text("${weekdays[referenceDay]} · ${next.time} · ${next.course.room}")
                                        Text("Referencia de muestra · martes, 10:00", style = MaterialTheme.typography.bodySmall)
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
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    weekdays.indices.forEach { index ->
                                        FilterChip(selected = day == index, onClick = { day = index }, label = { Text(weekdays[index]) })
                                    }
                                }
                                Text(weekdays[day], style = MaterialTheme.typography.titleMedium)
                                sampleSchedule[day].forEach { lesson ->
                                    AcademicResult(lesson.course.name, lesson.course.room, lesson.time)
                                }
                            }
                            DemoPage.GRADES -> {
                                Text("Calificaciones", style = MaterialTheme.typography.headlineMedium)
                                Text("Promedio del periodo · ${courses.map { it.grade(period) }.average().roundToInt()}")
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    periods.forEachIndexed { index, label ->
                                        FilterChip(selected = period == index, onClick = { period = index }, label = { Text(label) })
                                    }
                                }
                                courses.forEach { course ->
                                    AcademicResult(course.name, periods[period], course.grade(period).toString())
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
