package com.example.proyectoapp.network

data class LoginRequest(
    val usuario: String,
    val password: String
)

data class RegisterRequest(
    val usuario: String,
    val nombre: String,
    val password: String,
    val rol: String
)

data class CambioRolRequest(
    val rol: String
)

data class EstadoActuadorRequest(
    val activo: Boolean
)

data class EstadoSensorRequest(
    val estado: String
)

data class ApiMensajeResponse(
    val ok: Boolean,
    val mensaje: String? = null
)