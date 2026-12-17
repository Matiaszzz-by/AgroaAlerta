package com.example.proyectoapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.proyectoapp.data.Alerta
import com.example.proyectoapp.data.LecturaSensor

private enum class TipoEvento(val etiqueta: String) {
    ALERTA("Alerta"),
    ACCION("Acción"),
    LECTURA("Lectura")
}

private enum class FiltroHistorial(val etiqueta: String, val tipo: TipoEvento?) {
    TODO("Todo", null),
    ALERTAS("Alertas", TipoEvento.ALERTA),
    ACCIONES("Acciones", TipoEvento.ACCION),
    LECTURAS("Lecturas", TipoEvento.LECTURA)
}

private data class EventoHistorial(
    val tipo: TipoEvento,
    val titulo: String,
    val detalle: String
)

private val FormaCuadrada = RoundedCornerShape(2.dp)

@Composable
fun RecordsScreen(
    listaAlertas: List<Alerta>,
    listaSensores: List<LecturaSensor> = emptyList()
) {
    var filtroActual by remember { mutableStateOf(FiltroHistorial.TODO) }

    val eventos = remember(listaAlertas, listaSensores) {
        listaAlertas.map { alerta ->
            EventoHistorial(
                tipo = TipoEvento.ALERTA,
                titulo = "${alerta.hora} · ${alerta.tipo}",
                detalle = "${alerta.cuartel} · ${alerta.descripcion}"
            )
        } + listaSensores.map { sensor ->
            EventoHistorial(
                tipo = TipoEvento.LECTURA,
                titulo = "Lectura guardada",
                detalle = "${sensor.cuartel} · ${sensor.temperatura} °C"
            )
        }
    }

    val visibles = remember(eventos, filtroActual) {
        val tipo = filtroActual.tipo
        if (tipo == null) eventos else eventos.filter { it.tipo == tipo }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Encabezado: título amarillo + rango de tiempo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "Historial",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Últimas 24 h",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(12.dp))

        // Filtros
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FiltroHistorial.entries.forEach { filtro ->
                FiltroChip(
                    texto = filtro.etiqueta,
                    seleccionado = filtro == filtroActual,
                    onClick = { filtroActual = filtro }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Lista de eventos
        if (visibles.isEmpty()) {
            Text(
                text = "Sin registros en esta categoría.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(visibles) { evento ->
                    TarjetaEvento(evento = evento)
                }
            }
        }
    }
}

@Composable
private fun FiltroChip(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    val colores = MaterialTheme.colorScheme
    val colorBorde = if (seleccionado) colores.primary else colores.onSurface

    Box(
        modifier = Modifier
            .clip(FormaCuadrada)
            .background(if (seleccionado) colores.primary else Color.Transparent)
            .border(1.dp, colorBorde, FormaCuadrada)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal,
            color = if (seleccionado) colores.onPrimary else colores.onSurface
        )
    }
}

@Composable
private fun TarjetaEvento(evento: EventoHistorial) {
    val colores = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FormaCuadrada,
        color = colores.surfaceVariant,
        border = BorderStroke(1.dp, colores.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = evento.titulo,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colores.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = evento.detalle,
                    style = MaterialTheme.typography.labelMedium,
                    color = colores.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))
            EtiquetaTipo(tipo = evento.tipo)
        }
    }
}

// Alerta = relleno amarillo; Acción / Lectura = solo borde blanco
@Composable
private fun EtiquetaTipo(tipo: TipoEvento) {
    val colores = MaterialTheme.colorScheme
    val esAlerta = tipo == TipoEvento.ALERTA

    Text(
        text = tipo.etiqueta,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = if (esAlerta) colores.onPrimary else colores.onSurface,
        modifier = Modifier
            .background(if (esAlerta) colores.primary else Color.Transparent, FormaCuadrada)
            .border(1.dp, if (esAlerta) colores.primary else colores.onSurface, FormaCuadrada)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}