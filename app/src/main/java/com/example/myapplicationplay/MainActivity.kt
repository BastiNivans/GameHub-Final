package com.example.myapplicationplay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.*
import com.example.myapplicationplay.ui.theme.AgregarJuegoScreen
import com.example.myapplicationplay.ui.theme.CarritoScreen
import com.example.myapplicationplay.ui.theme.Juegos
import com.example.myapplicationplay.ui.theme.LoginScreen
import com.example.myapplicationplay.ui.theme.MyApplicationplayTheme
import com.example.myapplicationplay.viewmodel.JuegoViewModel
import com.example.myapplicationplay.viewmodel.JuegoViewModelFactory
import com.example.myapplicationplay.viewmodel.UserSession

class MainActivity : ComponentActivity() {
    private val viewModel: JuegoViewModel by viewModels {
        JuegoViewModelFactory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        UserSession.init(this)

        setContent {
            MyApplicationplayTheme {
                var currentScreen by remember { mutableStateOf("login") }

                LaunchedEffect(Unit) {
                    // Inicializamos datos de ejemplo si es necesario
                    viewModel.inicializarDatosEjemplo()

                    // Si ya estaba logueado, saltamos al inicio
                    if (UserSession.isLoggedIn()) {
                        currentScreen = "juegos"
                    }
                }

                when (currentScreen) {
                    "login" -> {
                        LoginScreen(onLoginSuccess = {
                            UserSession.setLoggedIn(true)
                            currentScreen = "juegos"
                        })
                    }
                    "juegos" -> {
                        Juegos(
                            viewModel = viewModel,
                            onAgregarJuegoClick = { currentScreen = "agregar" },
                            onCarritoClick = { currentScreen = "carrito" }
                        )
                    }
                    "agregar" -> {
                        AgregarJuegoScreen(
                            viewModel = viewModel,
                            onBack = { currentScreen = "juegos" }
                        )
                    }
                    "carrito" -> {
                        CarritoScreen(
                            viewModel = viewModel,
                            onBack = { currentScreen = "juegos" },
                            onCompraExitosa = { currentScreen = "juegos" }
                        )
                    }
                }
            }
        }
    }
}