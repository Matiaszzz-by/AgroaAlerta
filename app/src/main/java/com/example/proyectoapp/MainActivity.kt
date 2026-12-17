package com.example.proyectoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.example.proyectoapp.ui.screens.LoginScreen
import com.example.proyectoapp.ui.screens.MainScreen
import com.example.proyectoapp.ui.screens.RegisterScreen
import com.example.proyectoapp.ui.theme.ProyectoAppTheme
import com.example.proyectoapp.viewmodel.AgroViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProyectoAppTheme {
                val viewModel = remember { AgroViewModel(application) }
                val usuarioActual by viewModel.usuarioActual.collectAsState()
                var mostrarRegistro by remember { mutableStateOf(false) }
                var registroOk by remember { mutableStateOf(false) }

                when {
                    usuarioActual != null -> MainScreen(viewModel = viewModel)

                    mostrarRegistro -> RegisterScreen(
                        onRegistrar = { u, n, p, c, r, callback ->
                            viewModel.registrar(u, n, p, c, r, callback)
                        },
                        onRegistroExitoso = {
                            registroOk = true
                            mostrarRegistro = false
                        },
                        onVolver = { mostrarRegistro = false }
                    )

                    else -> LoginScreen(
                        onValidarLogin = { user, pass, callback ->
                            viewModel.autenticar(user, pass, callback)
                        },
                        onIrARegistro = {
                            registroOk = false
                            mostrarRegistro = true
                        },
                        mensajeInfo = if (registroOk) "Cuenta creada en el servidor. Ya puedes iniciar sesión." else ""
                    )
                }
            }
        }
    }
}