package com.example.proyectoapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.proyectoapp.data.*
import com.example.proyectoapp.ui.theme.AmarilloAgro
import com.example.proyectoapp.ui.theme.ErrorAgro

private class CampoConfig(val clave: String, val etiqueta: String, val valor: Double)

@Composable
private fun colorNivel(nivel: Nivel): Color = when (nivel) {
    Nivel.CRITICO -> ErrorAgro
    Nivel.ADVERTENCIA -> AmarilloAgro
    Nivel.NORMAL -> MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
private fun FilaDiagnostico(titulo: String, valor: String, diag: Diagnostico) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valor, fontWeight = FontWeight.Bold)
        }
        Text(
            text = diag.mensaje,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (diag.nivel == Nivel.NORMAL) FontWeight.Normal else FontWeight.Bold,
            color = colorNivel(diag.nivel)
        )
    }
}

@Composable
private fun DialogoConfiguracion(
    titulo: String,
    campos: List<CampoConfig>,
    validar: (Map<String, Double>) -> String?,
    onGuardar: (Map<String, Double>) -> Unit,
    onCerrar: () -> Unit
) {
    val textos = remember {
        mutableStateMapOf<String, String>().apply { campos.forEach { put(it.clave, it.valor.toString()) } }
    }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(titulo) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                campos.forEach { c ->
                    OutlinedTextField(
                        value = textos[c.clave] ?: "",
                        onValueChange = { textos[c.clave] = it },
                        label = { Text(c.etiqueta) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                error?.let { Text(it, color = ErrorAgro, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val valores = campos.associate { c ->
                    c.clave to textos[c.clave]?.replace(',', '.')?.trim()?.toDoubleOrNull()
                }
                if (valores.values.any { it == null }) {
                    error = "Todos los valores deben ser números"
                } else {
                    val limpios = valores.mapValues { it.value!! }
                    val mensaje = validar(limpios)
                    if (mensaje != null) {
                        error = mensaje
                    } else {
                        onGuardar(limpios)
                        onCerrar()
                    }
                }
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}

@Composable
private fun DialogoRepararCuartel(
    sensor: LecturaSensor,
    umbrales: Umbrales,
    onGuardar: (LecturaSensor) -> Unit,
    onCerrar: () -> Unit
) {
    var tempText by remember(sensor.id) { mutableStateOf(sensor.temperatura.toString()) }
    var caudalText by remember(sensor.id) { mutableStateOf(sensor.caudal.toString()) }
    var estanqueText by remember(sensor.id) { mutableStateOf(sensor.nivelEstanque.toString()) }
    var humSueloText by remember(sensor.id) { mutableStateOf(sensor.humedadSuelo.toString()) }
    var humRelText by remember(sensor.id) { mutableStateOf(sensor.humedadRelativa.toString()) }
    var radiacionText by remember(sensor.id) { mutableStateOf(sensor.radiacionSolar.toString()) }
    var estadoSeleccionado by remember(sensor.id) { mutableStateOf(sensor.estado) }
    var error by remember { mutableStateOf<String?>(null) }

    val diagTemp = umbrales.evaluarTemperatura(sensor.temperatura)
    val diagCaudal = umbrales.evaluarCaudal(sensor.caudal)
    val diagEstanque = umbrales.evaluarEstanque(sensor.nivelEstanque)

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Reparar ${sensor.cuartel}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (diagTemp.nivel != Nivel.NORMAL) {
                    Text("• Temperatura: ${diagTemp.mensaje}", color = colorNivel(diagTemp.nivel), style = MaterialTheme.typography.bodySmall)
                }
                if (diagCaudal.nivel != Nivel.NORMAL) {
                    Text("• Tubería: ${diagCaudal.mensaje}", color = colorNivel(diagCaudal.nivel), style = MaterialTheme.typography.bodySmall)
                }
                if (diagEstanque.nivel != Nivel.NORMAL) {
                    Text("• Estanque: ${diagEstanque.mensaje}", color = colorNivel(diagEstanque.nivel), style = MaterialTheme.typography.bodySmall)
                }

                OutlinedTextField(
                    value = tempText,
                    onValueChange = { tempText = it },
                    label = { Text("Temperatura (°C)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = caudalText,
                    onValueChange = { caudalText = it },
                    label = { Text("Caudal (L/s) · Normal: ${umbrales.caudalMin}–${umbrales.caudalMax}") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = estanqueText,
                    onValueChange = { estanqueText = it },
                    label = { Text("Nivel estanque (%) · Mín: ${umbrales.nivelMinEstanque}%") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = humSueloText,
                    onValueChange = { humSueloText = it },
                    label = { Text("Humedad suelo (%)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = humRelText,
                    onValueChange = { humRelText = it },
                    label = { Text("Humedad relativa (%)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = radiacionText,
                    onValueChange = { radiacionText = it },
                    label = { Text("Radiación solar (W/m²)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Estado del sensor:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("OK", "En mantención", "Error").forEach { opcion ->
                        FilterChip(
                            selected = estadoSeleccionado == opcion,
                            onClick = { estadoSeleccionado = opcion },
                            label = { Text(opcion, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        val tempNormal = ((umbrales.heladaC + umbrales.calorC) / 2.0)
                        val caudalNormal = ((umbrales.caudalMin + umbrales.caudalMax) / 2.0)
                        val estanqueNormal = maxOf(80.0, umbrales.nivelMinEstanque + 15.0).coerceAtMost(100.0)
                        tempText = "%.1f".format(tempNormal).replace(',', '.')
                        caudalText = "%.1f".format(caudalNormal).replace(',', '.')
                        estanqueText = "%.1f".format(estanqueNormal).replace(',', '.')
                        estadoSeleccionado = "OK"
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reparación rápida (Normalizar a OK)")
                }

                error?.let { Text(it, color = ErrorAgro, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val temp = tempText.replace(',', '.').trim().toDoubleOrNull()
                    val caudal = caudalText.replace(',', '.').trim().toDoubleOrNull()
                    val estanque = estanqueText.replace(',', '.').trim().toDoubleOrNull()
                    val humSuelo = humSueloText.replace(',', '.').trim().toDoubleOrNull()
                    val humRel = humRelText.replace(',', '.').trim().toDoubleOrNull()
                    val rad = radiacionText.replace(',', '.').trim().toDoubleOrNull()

                    if (listOf(temp, caudal, estanque, humSuelo, humRel, rad).any { it == null }) {
                        error = "Todos los valores deben ser números válidos"
                    } else {
                        onGuardar(
                            sensor.copy(
                                temperatura = temp!!,
                                caudal = caudal!!,
                                nivelEstanque = estanque!!,
                                humedadSuelo = humSuelo!!,
                                humedadRelativa = humRel!!,
                                radiacionSolar = rad!!,
                                estado = estadoSeleccionado
                            )
                        )
                        onCerrar()
                    }
                }
            ) {
                Text("Guardar cambios")
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) { Text("Cancelar") }
        }
    )
}

@Composable
fun DashboardScreen(
    rol: Rol,
    listaSensores: List<LecturaSensor>,
    listaActuadores: List<Actuador>,
    umbrales: Umbrales,
    onGuardarUmbrales: (Umbrales) -> Unit,
    onToggleActuador: (Int, Boolean) -> Unit,
    onCambiarEstadoSensor: (Int, String) -> Unit,
    onActualizarSensor: (LecturaSensor) -> Unit = {}
) {
    var dialogoClima by remember { mutableStateOf(false) }
    var dialogoTuberias by remember { mutableStateOf(false) }
    var sensorAEditar by remember { mutableStateOf<LecturaSensor?>(null) }

    val puedeReparar = rol == Rol.TECNICO || rol == Rol.SUPERVISOR

    val tempCriticas = listaSensores.count { umbrales.evaluarTemperatura(it.temperatura).nivel == Nivel.CRITICO }
    val tuberiasCriticas = listaSensores.count { umbrales.evaluarCaudal(it.caudal).nivel == Nivel.CRITICO }
    val estanquesCriticos = listaSensores.count { umbrales.evaluarEstanque(it.nivelEstanque).nivel == Nivel.CRITICO }

    sensorAEditar?.let { sensor ->
        DialogoRepararCuartel(
            sensor = sensor,
            umbrales = umbrales,
            onGuardar = { actualizado -> onActualizarSensor(actualizado) },
            onCerrar = { sensorAEditar = null }
        )
    }

    if (dialogoClima) {
        DialogoConfiguracion(
            titulo = "Umbrales de clima y estanque",
            campos = listOf(
                CampoConfig("heladaC", "Alerta de helada (≤ °C)", umbrales.heladaC),
                CampoConfig("calorC", "Alerta de calor (≥ °C)", umbrales.calorC),
                CampoConfig("nivelMin", "Nivel mínimo de estanque (%)", umbrales.nivelMinEstanque)
            ),
            validar = { v ->
                when {
                    v.getValue("heladaC") >= v.getValue("calorC") -> "La temperatura de helada debe ser menor que la de calor"
                    v.getValue("nivelMin") !in 0.0..100.0 -> "El nivel mínimo debe estar entre 0 y 100"
                    else -> null
                }
            },
            onGuardar = { v ->
                onGuardarUmbrales(
                    umbrales.copy(
                        heladaC = v.getValue("heladaC"),
                        calorC = v.getValue("calorC"),
                        nivelMinEstanque = v.getValue("nivelMin")
                    )
                )
            },
            onCerrar = { dialogoClima = false }
        )
    }

    if (dialogoTuberias) {
        DialogoConfiguracion(
            titulo = "Tuberías y calibración",
            campos = listOf(
                CampoConfig("caudalMin", "Caudal mínimo esperado (L/s)", umbrales.caudalMin),
                CampoConfig("caudalMax", "Caudal máximo esperado (L/s)", umbrales.caudalMax),
                CampoConfig("offsetTemp", "Calibración de temperatura (°C)", umbrales.offsetTemperatura)
            ),
            validar = { v ->
                when {
                    v.getValue("caudalMin") < 0 -> "El caudal mínimo no puede ser negativo"
                    v.getValue("caudalMin") >= v.getValue("caudalMax") -> "El caudal mínimo debe ser menor que el máximo"
                    v.getValue("offsetTemp") !in -10.0..10.0 -> "La calibración debe estar entre -10 y 10 °C"
                    else -> null
                }
            },
            onGuardar = { v ->
                onGuardarUmbrales(
                    umbrales.copy(
                        caudalMin = v.getValue("caudalMin"),
                        caudalMax = v.getValue("caudalMax"),
                        offsetTemperatura = v.getValue("offsetTemp")
                    )
                )
            },
            onCerrar = { dialogoTuberias = false }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = when (rol) {
                    Rol.GERENCIA -> "Resumen Ejecutivo del Predio"
                    Rol.TECNICO -> "Diagnóstico y Mantención de Sensores"
                    else -> "Monitoreo Climático e Hídrico"
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Predio Agrícola FRUTIS - Buin",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (rol.puedeConfigurarClima) {
            item {
                OutlinedButton(onClick = { dialogoClima = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Configurar umbrales de clima y estanque")
                }
            }
        }
        if (rol.puedeConfigurarTuberias) {
            item {
                OutlinedButton(onClick = { dialogoTuberias = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Configurar tuberías y calibración")
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (rol == Rol.GERENCIA) {
                        val tempProm = if (listaSensores.isNotEmpty())
                            listaSensores.map { umbrales.temperaturaCalibrada(it.temperatura) }.average() else 0.0
                        val humProm = if (listaSensores.isNotEmpty()) listaSensores.map { it.humedadSuelo }.average() else 0.0
                        val operativos = listaSensores.count { it.estado == "OK" }
                        val activos = listaActuadores.count { it.activo }
                        val maxT = listaSensores.maxByOrNull { umbrales.temperaturaCalibrada(it.temperatura) }
                        val minT = listaSensores.minByOrNull { umbrales.temperaturaCalibrada(it.temperatura) }

                        Text("Indicadores Consolidados", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("Temperatura promedio: ${"%.1f".format(tempProm)} °C")
                        maxT?.let { Text("Más cálido: ${it.cuartel} (${"%.1f".format(umbrales.temperaturaCalibrada(it.temperatura))} °C)") }
                        minT?.let { Text("Más frío: ${it.cuartel} (${"%.1f".format(umbrales.temperaturaCalibrada(it.temperatura))} °C)") }
                        Text("Humedad de suelo promedio: ${"%.1f".format(humProm)} %")
                        Text("Sensores operativos: $operativos de ${listaSensores.size}")
                        Text("Actuadores encendidos: $activos de ${listaActuadores.size}")
                    } else {
                        Text("Estado del predio", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        "Cuarteles críticos → temperatura: $tempCriticas · tuberías: $tuberiasCriticas · estanque: $estanquesCriticos",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (tempCriticas + tuberiasCriticas + estanquesCriticos > 0) ErrorAgro
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Umbrales: helada ≤ ${umbrales.heladaC} °C · calor ≥ ${umbrales.calorC} °C · " +
                                "caudal ${umbrales.caudalMin}–${umbrales.caudalMax} L/s · estanque mín. ${umbrales.nivelMinEstanque} %",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(listaSensores, key = { "sensor_${it.id}" }) { sensor ->
            var menuEstado by remember { mutableStateOf(false) }
            val tieneProblema =
                umbrales.evaluarTemperatura(sensor.temperatura).nivel != Nivel.NORMAL ||
                        umbrales.evaluarCaudal(sensor.caudal).nivel != Nivel.NORMAL ||
                        umbrales.evaluarEstanque(sensor.nivelEstanque).nivel != Nivel.NORMAL ||
                        sensor.estado != "OK"

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = puedeReparar) { sensorAEditar = sensor },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sensor.cuartel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (rol == Rol.TECNICO) {
                            Box {
                                OutlinedButton(onClick = { menuEstado = true }) {
                                    Text("Estado: ${sensor.estado} ▾")
                                }
                                DropdownMenu(expanded = menuEstado, onDismissRequest = { menuEstado = false }) {
                                    listOf("OK", "En mantención", "Error").forEach { opcion ->
                                        DropdownMenuItem(
                                            text = { Text(opcion) },
                                            onClick = {
                                                menuEstado = false
                                                onCambiarEstadoSensor(sensor.id, opcion)
                                            }
                                        )
                                    }
                                }
                            }
                        } else {
                            AssistChip(onClick = {}, label = { Text(sensor.estado) })
                        }
                    }

                    HorizontalDivider()

                    FilaDiagnostico(
                        titulo = "Temperatura del aire",
                        valor = "${"%.1f".format(umbrales.temperaturaCalibrada(sensor.temperatura))} °C",
                        diag = umbrales.evaluarTemperatura(sensor.temperatura)
                    )
                    if (rol == Rol.TECNICO) {
                        Text(
                            "Lectura cruda: ${sensor.temperatura} °C · Calibración: ${"%+.1f".format(umbrales.offsetTemperatura)} °C",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (rol == Rol.SUPERVISOR) {
                        Text(
                            "Rango seguro: ${umbrales.heladaC} a ${umbrales.calorC} °C",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FilaDiagnostico(
                        titulo = "Tubería (caudal)",
                        valor = "${sensor.caudal} L/s",
                        diag = umbrales.evaluarCaudal(sensor.caudal)
                    )
                    if (rol != Rol.GERENCIA) {
                        Text(
                            "Rango esperado: ${umbrales.caudalMin} – ${umbrales.caudalMax} L/s",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FilaDiagnostico(
                        titulo = "Estanque",
                        valor = "${sensor.nivelEstanque} %",
                        diag = umbrales.evaluarEstanque(sensor.nivelEstanque)
                    )

                    Text(
                        "Hum. relativa: ${sensor.humedadRelativa} % · Hum. suelo: ${sensor.humedadSuelo} % · Radiación: ${sensor.radiacionSolar} W/m²",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (puedeReparar) {
                        OutlinedButton(
                            onClick = { sensorAEditar = sensor },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (tieneProblema) "Reparar / Ajustar problemas" else "Editar parámetros del cuartel")
                        }
                    }
                }
            }
        }

        if (rol == Rol.SUPERVISOR || rol == Rol.TECNICO) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Control de Actuadores (Válvulas y Bombas)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(listaActuadores, key = { "actuador_${it.id}" }) { actuador ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(actuador.nombre, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${actuador.cuartel} • ${if (actuador.activo) "Encendido" else "Apagado"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = actuador.activo,
                            enabled = (rol == Rol.SUPERVISOR),
                            onCheckedChange = { nuevoEstado ->
                                onToggleActuador(actuador.id, nuevoEstado)
                            }
                        )
                    }
                }
            }
        }
    }
}