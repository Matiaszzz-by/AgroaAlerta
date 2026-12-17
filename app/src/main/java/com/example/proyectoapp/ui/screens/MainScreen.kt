package com.example.proyectoapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.proyectoapp.data.Rol
import com.example.proyectoapp.viewmodel.AgroViewModel

private enum class Pestana(val titulo: String, val icono: String) {
    TELEMETRIA("Panel", "\uD81A\uDCD8"),
    ALERTAS("Alertas", "☏"),
    HISTORIAL("Historial", "⏱"),
    USUARIOS("Usuarios", "\uD81A\uDC4C")
}

private fun pestanasPara(rol: Rol): List<Pestana> = when (rol) {
    Rol.SUPERVISOR -> listOf(Pestana.TELEMETRIA, Pestana.ALERTAS, Pestana.HISTORIAL)
    Rol.TECNICO -> listOf(Pestana.TELEMETRIA, Pestana.ALERTAS)
    Rol.GERENCIA -> listOf(Pestana.TELEMETRIA, Pestana.ALERTAS, Pestana.HISTORIAL, Pestana.USUARIOS)
}

@Composable
fun MainScreen(viewModel: AgroViewModel) {
    val listaSensores by viewModel.sensores.collectAsState()
    val listaActuadores by viewModel.actuadores.collectAsState()
    val listaAlertas by viewModel.alertas.collectAsState()
    val usuario by viewModel.usuarioActual.collectAsState()
    val listaUsuarios by viewModel.usuarios.collectAsState()
    val umbrales by viewModel.umbrales.collectAsState()

    val rolActual = usuario?.rol ?: Rol.SUPERVISOR
    val pestanas = pestanasPara(rolActual)
    var seleccion by remember(pestanas) { mutableStateOf(pestanas.first()) }

    Scaffold(
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(usuario?.nombre ?: "", fontWeight = FontWeight.Bold)
                        Text(
                            text = rolActual.etiqueta,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = { viewModel.recargarDatosDesdeServidor() }) {
                        Text("↻")
                    }
                    TextButton(onClick = { viewModel.cerrarSesion() }) {
                        Text("Salir")
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                pestanas.forEach { p ->
                    NavigationBarItem(
                        selected = seleccion == p,
                        onClick = { seleccion = p },
                        icon = { Text(text = p.icono) },
                        label = {
                            Text(
                                text = p.titulo,
                                fontWeight = if (seleccion == p) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }
        }
    ) { paddingValues ->
        Surface(modifier = Modifier.padding(paddingValues)) {
            when (seleccion) {
                Pestana.TELEMETRIA -> DashboardScreen(
                    rol = rolActual,
                    listaSensores = listaSensores,
                    listaActuadores = listaActuadores,
                    umbrales = umbrales,
                    onGuardarUmbrales = { viewModel.actualizarUmbrales(it) },
                    onToggleActuador = { id, activo -> viewModel.cambiarEstadoActuador(id, activo) },
                    onCambiarEstadoSensor = { id, estado -> viewModel.cambiarEstadoSensor(id, estado) },
                    onActualizarSensor = { sensor -> viewModel.actualizarSensor(sensor) }
                )
                Pestana.ALERTAS -> AlertsScreen(listaAlertas = listaAlertas)
                Pestana.HISTORIAL -> RecordsScreen(
                    listaAlertas = listaAlertas,
                    listaSensores = listaSensores
                )
                Pestana.USUARIOS -> UsersScreen(
                    usuarioActual = usuario,
                    usuarios = listaUsuarios,
                    onCargar = { viewModel.cargarUsuarios() },
                    onCambiarRol = { id, rol, callback -> viewModel.cambiarRol(id, rol, callback) }
                )
            }
        }
    }
}