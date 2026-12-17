package com.example.proyectoapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.proyectoapp.data.Rol
import com.example.proyectoapp.data.Usuario

@Composable
fun UsersScreen(
    usuarioActual: Usuario?,
    usuarios: List<Usuario>,
    onCargar: () -> Unit,
    onCambiarRol: (idUsuario: Int, nuevoRol: Rol, onResultado: (String?) -> Unit) -> Unit
) {
    var mensaje by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { onCargar() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Gestión de usuarios",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        if (mensaje.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(usuarios, key = { it.id }) { u ->
                var menuAbierto by remember { mutableStateOf(false) }
                val esYo = u.id == usuarioActual?.id

                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(u.nombre, fontWeight = FontWeight.Bold)
                            Text(
                                text = "@${u.usuario}" + if (esYo) " (tú)" else "",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Box {
                            TextButton(onClick = { menuAbierto = true }, enabled = !esYo) {
                                Text(u.rol.etiqueta + " ▾")
                            }
                            DropdownMenu(
                                expanded = menuAbierto,
                                onDismissRequest = { menuAbierto = false }
                            ) {
                                Rol.entries.forEach { rol ->
                                    DropdownMenuItem(
                                        text = { Text(rol.etiqueta) },
                                        onClick = {
                                            menuAbierto = false
                                            onCambiarRol(u.id, rol) { err -> mensaje = err ?: "" }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}