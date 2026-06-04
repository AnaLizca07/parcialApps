package com.example.guianavegacion

fun List<Evaluacion>.promedioDimension(index: Int): Double{
    if (isEmpty()) return 0.0
    return map {it.puntuaciones[index].toDouble()}.average()
}

fun List<Evaluacion>.promediosPorDimension(): List<Double>{
    return DIMENSIONES.indices.map { index -> promedioDimension(index) }
}

fun List<Evaluacion>.promedioGeneral(): Double{
    if (isEmpty()) return 0.0

    return map {evaluacion -> evaluacion.puntuaciones.map { it.toDouble() }.average()}.average()
}

fun List<Evaluacion>.porcentajeEntregaMateriales(): Double{
    if (isEmpty()) return 0.0

    return count { it.entregaMateriales } *100.0 / size
}

fun List<Evaluacion>.porcentajeCumplePrograma(): Double{
    if (isEmpty()) return 0.0

    return count { it.cumpleProgramaval } *100.0 / size
}

fun List<Evaluacion>.porcentajeAtiendeDudas(): Double{
    if (isEmpty()) return 0.0

    return count { it.atiendeDudas } *100.0 / size
}

fun List<Evaluacion>.indiceDimensionMayorPuntuacion(): Int {
    if (isEmpty()) return -1
    return promediosPorDimension().indexOf(promediosPorDimension().max())
}

fun List<Evaluacion>.indiceDimensionMenorPuntuacion(): Int {
    if (isEmpty()) return -1
    return promediosPorDimension().indexOf(promediosPorDimension().min())
}

fun List<Evaluacion>.textoResultadoFinal(): String {
    if (isEmpty()) return "No hay nadita"
    return when {
        promedioGeneral() >= 4.0 -> "Docente destacado yeiii"
        promedioGeneral() >= 3.0 -> "Desempeño aceptable mehh"
        else -> "Requiere mejora uuuuuhhhh"
    }
}