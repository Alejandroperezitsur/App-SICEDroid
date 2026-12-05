package com.example.sicedroid

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.sicedroid.model.MateriaCarga
import com.example.sicedroid.model.MateriaFinal
import com.example.sicedroid.model.MateriaParcial
import com.example.sicedroid.ui.CalificacionesScreen
import com.example.sicedroid.ui.CargaScreen

private enum class DemoPage { HOME, SCHEDULE, GRADES }

private val sampleSchedule = listOf(
    MateriaCarga(nombre = "Programación web", grupo = "DEMO", creditos = 5, lunes = "09:00–10:00", miercoles = "09:00–10:00"),
    MateriaCarga(nombre = "Bases de datos", grupo = "DEMO", creditos = 5, martes = "11:00–12:00", jueves = "11:00–12:00"),
)

@Composable
internal fun AcademicDemo(onExit: () -> Unit) {
    var page by remember { mutableStateOf(DemoPage.HOME) }
    val home = { page = DemoPage.HOME }

    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF1B5E20))) {
        when (page) {
            DemoPage.HOME -> Surface(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("SICEDroid · Datos de ejemplo", style = MaterialTheme.typography.headlineSmall)
                    Text("Horario y calificaciones ficticios.")
                    Button(onClick = { page = DemoPage.SCHEDULE }) { Text("Consultar horario") }
                    Button(onClick = { page = DemoPage.GRADES }) { Text("Consultar calificaciones") }
                    TextButton(onClick = onExit) { Text("Volver a iniciar sesión") }
                }
            }
            DemoPage.SCHEDULE -> CargaScreen(sampleSchedule, isLoading = false, onBack = home)
            DemoPage.GRADES -> CalificacionesScreen(
                parciales = listOf(MateriaParcial("Programación web", listOf("90", "94", "92"))),
                finales = listOf(MateriaFinal("Programación web", 92, "Ordinaria", "DEMO")),
                isLoading = false,
                onBack = home,
            )
        }
    }
}
