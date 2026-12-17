package com.example.proyectoapp.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectoapp.data.*
import com.example.proyectoapp.network.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AgroViewModel(application: Application) : AndroidViewModel(application) {

    private val api = RetrofitClient.api

    private val prefs = application.getSharedPreferences("agro_config", Context.MODE_PRIVATE)

    private val _umbrales = MutableStateFlow(leerUmbrales())
    val umbrales: StateFlow<Umbrales> = _umbrales.asStateFlow()

    private fun leerUmbrales(): Umbrales {
        val d = Umbrales()
        fun num(k: String, def: Double) = prefs.getString(k, null)?.toDoubleOrNull() ?: def
        return Umbrales(
            heladaC = num("heladaC", d.heladaC),
            calorC = num("calorC", d.calorC),
            nivelMinEstanque = num("nivelMin", d.nivelMinEstanque),
            caudalMin = num("caudalMin", d.caudalMin),
            caudalMax = num("caudalMax", d.caudalMax),
            offsetTemperatura = num("offsetTemp", d.offsetTemperatura)
        )
    }

    /** Solo Supervisor (clima/estanque) y Técnico (tuberías/calibración) pueden guardar. */
    fun actualizarUmbrales(nuevo: Umbrales) {
        val rol = _usuarioActual.value?.rol
        if (rol == null || rol == Rol.GERENCIA) return
        _umbrales.value = nuevo
        prefs.edit()
            .putString("heladaC", nuevo.heladaC.toString())
            .putString("calorC", nuevo.calorC.toString())
            .putString("nivelMin", nuevo.nivelMinEstanque.toString())
            .putString("caudalMin", nuevo.caudalMin.toString())
            .putString("caudalMax", nuevo.caudalMax.toString())
            .putString("offsetTemp", nuevo.offsetTemperatura.toString())
            .apply()
    }

    private val _sensores = MutableStateFlow<List<LecturaSensor>>(emptyList())
    val sensores: StateFlow<List<LecturaSensor>> = _sensores.asStateFlow()

    private val _actuadores = MutableStateFlow<List<Actuador>>(emptyList())
    val actuadores: StateFlow<List<Actuador>> = _actuadores.asStateFlow()

    private val _alertas = MutableStateFlow<List<Alerta>>(emptyList())
    val alertas: StateFlow<List<Alerta>> = _alertas.asStateFlow()

    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    private val _usuarios = MutableStateFlow<List<Usuario>>(emptyList())
    val usuarios: StateFlow<List<Usuario>> = _usuarios.asStateFlow()

    fun recargarDatosDesdeServidor() {
        viewModelScope.launch {
            try {
                _sensores.value = api.listarSensores()
                _actuadores.value = api.listarActuadores()
                _alertas.value = api.listarAlertas()
            } catch (_: Exception) {
            }
        }
    }

    fun autenticar(usuario: String, pass: String, onResultado: (Boolean, String) -> Unit) {
        if (usuario.isBlank() || pass.isBlank()) {
            onResultado(false, "Ingresa usuario y contraseña")
            return
        }
        viewModelScope.launch {
            try {
                val resp = api.login(LoginRequest(usuario.trim(), pass))
                if (resp.isSuccessful && resp.body() != null) {
                    _usuarioActual.value = resp.body()
                    recargarDatosDesdeServidor()
                    onResultado(true, "")
                } else {
                    onResultado(false, "Usuario o contraseña incorrectos")
                }
            } catch (e: Exception) {
                onResultado(false, "No se pudo conectar al servidor (${e.localizedMessage})")
            }
        }
    }

    fun cerrarSesion() {
        _usuarioActual.value = null
        _usuarios.value = emptyList()
    }

    fun registrar(
        usuario: String,
        nombre: String,
        pass: String,
        confirmar: String,
        rol: Rol,
        onResultado: (String?) -> Unit
    ) {
        when {
            usuario.isBlank() || nombre.isBlank() || pass.isBlank() -> {
                onResultado("Completa todos los campos")
                return
            }
            pass.length < 4 -> {
                onResultado("La contraseña debe tener al menos 4 caracteres")
                return
            }
            pass != confirmar -> {
                onResultado("Las contraseñas no coinciden")
                return
            }
        }

        viewModelScope.launch {
            try {
                val resp = api.registrar(
                    RegisterRequest(
                        usuario = usuario.trim(),
                        nombre = nombre.trim(),
                        password = pass,
                        rol = rol.name
                    )
                )
                if (resp.isSuccessful && resp.body()?.ok == true) {
                    onResultado(null)
                } else {
                    onResultado(resp.body()?.mensaje ?: "Ese usuario ya existe o no se pudo registrar")
                }
            } catch (e: Exception) {
                onResultado("Error de red al registrar: ${e.localizedMessage}")
            }
        }
    }

    fun cargarUsuarios() {
        if (_usuarioActual.value?.rol == Rol.GERENCIA) {
            viewModelScope.launch {
                try {
                    _usuarios.value = api.listarUsuarios()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun cambiarRol(idUsuario: Int, nuevoRol: Rol, onResultado: (String?) -> Unit) {
        val actual = _usuarioActual.value
        when {
            actual == null || actual.rol != Rol.GERENCIA -> {
                onResultado("No tienes permisos para cambiar roles")
                return
            }
            actual.id == idUsuario -> {
                onResultado("No puedes cambiar tu propio rol")
                return
            }
        }
        viewModelScope.launch {
            try {
                val resp = api.cambiarRol(idUsuario, CambioRolRequest(nuevoRol.name))
                if (resp.isSuccessful) {
                    cargarUsuarios()
                    onResultado(null)
                } else {
                    onResultado("No se pudo cambiar el rol en el servidor")
                }
            } catch (e: Exception) {
                onResultado("Error de conexión: ${e.localizedMessage}")
            }
        }
    }

    fun cambiarEstadoActuador(idActuador: Int, activo: Boolean) {
        viewModelScope.launch {
            try {
                val resp = api.cambiarEstadoActuador(idActuador, EstadoActuadorRequest(activo))
                if (resp.isSuccessful) {
                    _actuadores.value = api.listarActuadores()
                }
            } catch (_: Exception) {
            }
        }
    }

    fun cambiarEstadoSensor(idSensor: Int, nuevoEstado: String) {
        viewModelScope.launch {
            try {
                val resp = api.actualizarEstadoSensor(idSensor, EstadoSensorRequest(nuevoEstado))
                if (resp.isSuccessful) {
                    _sensores.value = api.listarSensores()
                }
            } catch (_: Exception) {
            }
        }
    }

    fun actualizarSensor(sensor: LecturaSensor, onResultado: (Boolean) -> Unit = {}) {
        // 1. Actualiza la pantalla AL INSTANTE (quita el rojo y recalcula el contador)
        _sensores.value = _sensores.value.map { actual ->
            if (actual.id == sensor.id) sensor else actual
        }

        // 2. Envía los cambios al backend y MySQL
        viewModelScope.launch {
            try {
                val id = sensor.id ?: run {
                    onResultado(false)
                    return@launch
                }
                val resp = api.actualizarSensor(id, sensor)
                if (resp.isSuccessful) {
                    _sensores.value = api.listarSensores()
                    onResultado(true)
                } else {
                    onResultado(false)
                }
            } catch (_: Exception) {
                onResultado(false)
            }
        }
    }
}