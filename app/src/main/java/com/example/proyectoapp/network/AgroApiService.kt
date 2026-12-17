package com.example.proyectoapp.network

import com.example.proyectoapp.data.*
import retrofit2.Response
import retrofit2.http.*

interface AgroApiService {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<Usuario>

    @POST("api/auth/register")
    suspend fun registrar(@Body request: RegisterRequest): Response<ApiMensajeResponse>

    @GET("api/usuarios")
    suspend fun listarUsuarios(): List<Usuario>

    @PUT("api/sensores/{id}")
    suspend fun actualizarSensor(
        @Path("id") id: Int,
        @Body sensor: LecturaSensor
    ): Response<LecturaSensor>

    @PUT("api/usuarios/{id}/rol")
    suspend fun cambiarRol(
        @Path("id") id: Int,
        @Body request: CambioRolRequest
    ): Response<ApiMensajeResponse>

    @GET("api/sensores")
    suspend fun listarSensores(): List<LecturaSensor>

    @PUT("api/sensores/{id}/estado")
    suspend fun actualizarEstadoSensor(
        @Path("id") id: Int,
        @Body request: EstadoSensorRequest
    ): Response<LecturaSensor>

    @GET("api/actuadores")
    suspend fun listarActuadores(): List<Actuador>

    @PUT("api/actuadores/{id}/estado")
    suspend fun cambiarEstadoActuador(
        @Path("id") id: Int,
        @Body request: EstadoActuadorRequest
    ): Response<Actuador>

    @GET("api/alertas")
    suspend fun listarAlertas(): List<Alerta>
}