package com.example.guianavegacion

import androidx.lifecycle.ViewModel

class EvaluacionViewModel: ViewModel() {
    val evaluaciones = mutableListOf<Evaluacion>()

    fun agregarEvaluacion(
        nombre: String,
        codigo: String,
        programa: String,
        puntuaciones: List<Float>,
        entregaMateriales: Boolean,
        cumplePrograma: Boolean,
        atienteDudas: Boolean
    ){
        evaluaciones.add(
            Evaluacion(
                nombre = nombre,
                codigo = codigo,
                programa = programa,
                puntuaciones = puntuaciones,
                entregaMateriales = entregaMateriales,
                cumpleProgramaval = cumplePrograma,
                atiendeDudas = atienteDudas
            )
        )

    }
}