package com.example.guianavegacion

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultadoScreen(viewModel: EvaluacionViewModel, navigateBack:()-> Unit){
    val lista = viewModel.evaluaciones.toList()

    val promedioPorDimension = lista.promediosPorDimension()
    val promedioGen = lista.promedioGeneral()
    val porcentajeMateriales = lista.porcentajeEntregaMateriales()
    val porcentajePrograma = lista.porcentajeCumplePrograma()
    val porcentajeDudas = lista.porcentajeAtiendeDudas()
    val idxMayor = lista.indiceDimensionMayorPuntuacion()
    val idxMenor = lista.indiceDimensionMenorPuntuacion()
    val textoFinal = lista.textoResultadoFinal()

    Scaffold (
        topBar = {
            TopAppBar(
                title = {Text("Resultados de la evaluaciooooon")},
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Atrás",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ){
        innerPadding ->
        if (lista.isEmpty()) {
            Column (
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ){
                Text(
                    text = "Todavía no hay evaluaciones hechas amix",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            return@Scaffold
        }
        Column (
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ){
            // ── Resumen general ───────────────────────────────────────────
            Text(
                text = "Resumen General",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total de evaluaciones:")
                        Text(lista.size.toString(), fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Promedio general:")
                        Text("%.2f / 5.00".format(promedioGen), fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = textoFinal,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            promedioGen >= 4.0 -> MaterialTheme.colorScheme.primary
                            promedioGen >= 3.0 -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.error
                        }
                    )
                }
            }

            HorizontalDivider()

// ── Promedios por dimensión ───────────────────────────────────
            Text(
                text = "Promedio por Dimensión",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            DIMENSIONES.forEachIndexed { index, nombre ->
                val promedio = promedioPorDimension[index]
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = nombre, modifier = Modifier.weight(1f))
                            Text(text = "%.2f".format(promedio), fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (promedio / 5.0).toFloat() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            HorizontalDivider()

// ── Dimensiones destacadas ────────────────────────────────────
            Text(
                text = "Dimensiones Destacadas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (idxMayor >= 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("⬆ Mayor puntuación:", modifier = Modifier.weight(1f))
                            Text(
                                text = "${DIMENSIONES[idxMayor]} (%.2f)".format(promedioPorDimension[idxMayor]),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (idxMenor >= 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("⬇ Menor puntuación:", modifier = Modifier.weight(1f))
                            Text(
                                text = "${DIMENSIONES[idxMenor]} (%.2f)".format(promedioPorDimension[idxMenor]),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

// ── Preguntas Sí/No ───────────────────────────────────────────
            Text(
                text = "Preguntas Sí / No",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

                    // Pregunta 1
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("¿Entrega materiales de apoyo?", modifier = Modifier.weight(1f))
                            Text("${porcentajeMateriales.roundToInt()}%", fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = { (porcentajeMateriales / 100.0).toFloat() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Pregunta 2
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("¿Cumple con el programa?", modifier = Modifier.weight(1f))
                            Text("${porcentajePrograma.roundToInt()}%", fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = { (porcentajePrograma / 100.0).toFloat() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Pregunta 3
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("¿Atiende dudas fuera de clase?", modifier = Modifier.weight(1f))
                            Text("${porcentajeDudas.roundToInt()}%", fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = { (porcentajeDudas / 100.0).toFloat() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

        }
        
    }

}