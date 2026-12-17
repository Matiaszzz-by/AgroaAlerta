package com.example.proyectoapp.data

data class LecturaSensor(
    val id: Int,
    val cuartel: String,
    val temperatura: Double,
    val humedadSuelo: Double,
    val humedadRelativa: Double,
    val radiacionSolar: Double,
    val nivelEstanque: Double,
    val caudal: Double,
    val estado: String = "OK"
)