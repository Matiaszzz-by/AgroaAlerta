package com.example.proyectoapp.data

enum class Nivel { NORMAL, ADVERTENCIA, CRITICO }

data class Diagnostico(val nivel: Nivel, val mensaje: String)

/** Configuración de umbrales. Supervisor: clima y estanque. Técnico: tuberías y calibración. */
data class Umbrales(
    val heladaC: Double = 2.0,
    val calorC: Double = 35.0,
    val nivelMinEstanque: Double = 20.0,
    val caudalMin: Double = 0.5,
    val caudalMax: Double = 5.0,
    val offsetTemperatura: Double = 0.0
)

fun Umbrales.temperaturaCalibrada(cruda: Double): Double = cruda + offsetTemperatura

fun Umbrales.evaluarTemperatura(cruda: Double): Diagnostico {
    val t = temperaturaCalibrada(cruda)
    return when {
        t <= heladaC -> Diagnostico(Nivel.CRITICO, "Riesgo de helada")
        t <= heladaC + 2 -> Diagnostico(Nivel.ADVERTENCIA, "Cerca del umbral de helada")
        t >= calorC -> Diagnostico(Nivel.CRITICO, "Calor extremo")
        t >= calorC - 3 -> Diagnostico(Nivel.ADVERTENCIA, "Cerca del umbral de calor")
        else -> Diagnostico(Nivel.NORMAL, "Temperatura normal")
    }
}

fun Umbrales.evaluarCaudal(caudal: Double): Diagnostico {
    val margen = (caudalMax - caudalMin) * 0.1
    return when {
        caudal < caudalMin -> Diagnostico(Nivel.CRITICO, "Caudal bajo: posible obstrucción")
        caudal > caudalMax -> Diagnostico(Nivel.CRITICO, "Caudal alto: posible fuga")
        caudal <= caudalMin + margen -> Diagnostico(Nivel.ADVERTENCIA, "Cerca del caudal mínimo")
        caudal >= caudalMax - margen -> Diagnostico(Nivel.ADVERTENCIA, "Cerca del caudal máximo")
        else -> Diagnostico(Nivel.NORMAL, "Caudal dentro de rango")
    }
}

fun Umbrales.evaluarEstanque(nivel: Double): Diagnostico = when {
    nivel < nivelMinEstanque -> Diagnostico(Nivel.CRITICO, "Nivel crítico de agua")
    nivel < nivelMinEstanque + 10 -> Diagnostico(Nivel.ADVERTENCIA, "Nivel de agua bajo")
    else -> Diagnostico(Nivel.NORMAL, "Nivel de agua normal")
}
