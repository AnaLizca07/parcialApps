package com.example.evaluaciondocente

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.guianavegacion.DIMENSIONES
import com.example.guianavegacion.EvaluacionViewModel
import com.example.guianavegacion.PROGRAMAS
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: EvaluacionViewModel,
    navigateToResultados: () -> Unit
) {
    // ── Estado del formulario ──────────────────────────────────────────────────
    var nombre by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }

    var programaExpanded by remember { mutableStateOf(false) }
    var programaSeleccionado by remember { mutableStateOf("") }

    // 6 sliders — índices alineados con DIMENSIONES
    val puntuaciones = remember { MutableList(DIMENSIONES.size) { mutableFloatStateOf(0f) } }

    var entregaMateriales by remember { mutableStateOf(false) }
    var cumplePrograma by remember { mutableStateOf(false) }
    var atiendeDudas by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // ── UI ────────────────────────────────────────────────────────────────────
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Evaluación Docente") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── Sección: Datos del estudiante ──────────────────────────────
            SectionTitle("Datos del Estudiante")

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del estudiante") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = codigo,
                onValueChange = { codigo = it },
                label = { Text("Código estudiantil") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Dropdown programa académico
            ExposedDropdownMenuBox(
                expanded = programaExpanded,
                onExpandedChange = { programaExpanded = !programaExpanded }
            ) {
                OutlinedTextField(
                    value = programaSeleccionado,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Programa académico") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = programaExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = programaExpanded,
                    onDismissRequest = { programaExpanded = false }
                ) {
                    PROGRAMAS.forEach { programa ->
                        DropdownMenuItem(
                            text = { Text(programa) },
                            onClick = {
                                programaSeleccionado = programa
                                programaExpanded = false
                            }
                        )
                    }
                }
            }

            HorizontalDivider()

            // ── Sección: Dimensiones de evaluación ────────────────────────
            SectionTitle("Dimensiones de Evaluación (0 – 5)")

            DIMENSIONES.forEachIndexed { index, dimension ->
                DimensionSlider(
                    label = dimension,
                    value = puntuaciones[index].floatValue,
                    onValueChange = { puntuaciones[index].floatValue = it }
                )
            }

            HorizontalDivider()

            // ── Sección: Preguntas Sí/No ──────────────────────────────────
            SectionTitle("Preguntas Sí / No")

            PreguntaSwitch(
                pregunta = "¿El docente entrega materiales de apoyo?",
                checked = entregaMateriales,
                onCheckedChange = { entregaMateriales = it }
            )
            PreguntaSwitch(
                pregunta = "¿El docente cumple con el programa?",
                checked = cumplePrograma,
                onCheckedChange = { cumplePrograma = it }
            )
            PreguntaSwitch(
                pregunta = "¿El docente atiende dudas fuera de clase?",
                checked = atiendeDudas,
                onCheckedChange = { atiendeDudas = it }
            )

            HorizontalDivider()

            // ── Botones de acción ─────────────────────────────────────────
            Button(
                onClick = {
                    viewModel.agregarEvaluacion(
                        nombre = nombre,
                        codigo = codigo,
                        programa = programaSeleccionado,
                        puntuaciones = puntuaciones.map { it.floatValue },
                        entregaMateriales = entregaMateriales,
                        cumplePrograma = cumplePrograma,
                        atienteDudas = atiendeDudas
                    )

                    nombre = ""
                    codigo = ""
                    programaSeleccionado = ""
                    puntuaciones.forEach { it.floatValue = 0f }
                    entregaMateriales = false
                    cumplePrograma = false
                    atiendeDudas = false
                    scope.launch {
                        snackbarHostState.showSnackbar("Evaluación enviada correctamente")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enviar evaluación")
            }

            Button(
                onClick = navigateToResultados,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ver resultados (${viewModel.evaluaciones.size})")
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Composables auxiliares privados
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun DimensionSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = value.roundToInt().toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = 0f..5f,
                steps = 4,      // 0,1,2,3,4,5 → 4 pasos intermedios
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("0", style = MaterialTheme.typography.labelSmall)
                Text("5", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun PreguntaSwitch(
    pregunta: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = pregunta,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}
