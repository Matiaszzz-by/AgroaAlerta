package com.example.proyectoapp.data

data class Alerta(
    val id: Int,
    val cuartel: String,
    val tipo: String,        // "Helada", "Fuga / Obstrucción", "Nivel Crítico de Agua"
    val severidad: String,   // "Alta", "Media", "Baja"
    val descripcion: String,
    val hora: String
)