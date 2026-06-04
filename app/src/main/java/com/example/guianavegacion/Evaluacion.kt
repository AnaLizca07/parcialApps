package com.example.guianavegacion

val DIMENSIONES = listOf(
    "Dominio de los temas",
    "Metodologias",
    "Puntualizad",
    "Comunicacion",
    "Recursos usados",
    "Trato al estudiante"
)

val PROGRAMAS = listOf(
    "Ingenieria de software",
    "Ingenieria industrial",
    "ingenieria civil",
    "Medicina",
    "psicologia",
    "Marketing",
    "veterinaria"
)

data class Evaluacion(
    val nombre: String,
    val codigo: String,
    val programa: String,
    val puntuaciones: List<Float>,
    val entregaMateriales: Boolean,
    val cumpleProgramaval : Boolean,
    val atiendeDudas: Boolean
)