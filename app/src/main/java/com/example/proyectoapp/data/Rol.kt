package com.example.proyectoapp.data

enum class Rol(val etiqueta: String) {
    SUPERVISOR("Supervisor agrícola"),
    TECNICO("Técnico de mantenimiento"),
    GERENCIA("Gerencia");

    val puedeConfigurarClima: Boolean get() = this == SUPERVISOR
    val puedeConfigurarTuberias: Boolean get() = this == TECNICO

    companion object {
        fun desde(valor: String?): Rol = entries.firstOrNull { it.name == valor } ?: SUPERVISOR
    }
}