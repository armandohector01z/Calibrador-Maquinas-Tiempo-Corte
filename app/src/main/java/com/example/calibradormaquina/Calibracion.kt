package com.example.calibradormaquina

data class Calibracion(
    val id: Int? = null,
    val identificador: String,
    val largoActual: Double,
    val tiempoActual: Double,
    val largoDeseado: Double,
    val tiempoCalculado: Double,
    val fecha: String
)
