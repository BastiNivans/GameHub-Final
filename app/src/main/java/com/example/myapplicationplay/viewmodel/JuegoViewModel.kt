package com.example.myapplicationplay.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplicationplay.R
import com.example.myapplicationplay.model.AppDataBase
import com.example.myapplicationplay.model.Juego
import com.example.myapplicationplay.repository.JuegoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class JuegoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: JuegoRepository

    private val _searchText = MutableStateFlow("")
    val searchText = _searchText.asStateFlow()

    val todosLosJuegos: StateFlow<List<Juego>>
    val juegosFiltrados: StateFlow<List<Juego>>
    val juegosEnCarrito: StateFlow<List<Juego>>
    val juegosComprados: StateFlow<List<Juego>>

    val totalCarrito: StateFlow<Double>

    init {
        val juegoDao = AppDataBase.getDatabase(application).juegoDao()
        repository = JuegoRepository(juegoDao)

        todosLosJuegos = repository.getAllJuegos()
            .stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = emptyList())

        juegosFiltrados = combine(todosLosJuegos, _searchText) { juegos, texto ->
            if (texto.isBlank()) juegos else juegos.filter {
                it.nombre.contains(texto, ignoreCase = true) || it.descripcion.contains(texto, ignoreCase = true)
            }
        }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = emptyList())

        juegosEnCarrito = repository.getJuegosEnCarrito()
            .stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = emptyList())

        juegosComprados = todosLosJuegos.map { lista ->
            lista.filter { it.comprado }
        }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = emptyList())

        totalCarrito = juegosEnCarrito.map { juegos ->
            juegos.sumOf { it.precio * it.cantidad }
        }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0.0)
    }

    fun onSearchTextChange(text: String) { _searchText.value = text }

    fun realizarCompra() {
        viewModelScope.launch {
            val itemsAComprar = juegosEnCarrito.value
            itemsAComprar.forEach { juego ->
                val juegoComprado = juego.copy(enCarrito = false, comprado = true, cantidad = 1)
                repository.updateJuego(juegoComprado)
            }
        }
    }

    fun inicializarDatosEjemplo() {
        viewModelScope.launch {
            if (repository.contarJuegos() == 0) {
                val juegosEjemplo = listOf(
                    Juego(
                        nombre = "The Legend of Zelda",
                        descripcion = "Aventura épica",
                        precio = 59.99,
                        categoria = "Aventura",
                        imagenResId = R.drawable.zelda // Coincide con zelda.png
                    ),
                    Juego(
                        nombre = "Mario Kart",
                        descripcion = "Carreras divertidas",
                        precio = 49.99,
                        categoria = "Deportes",
                        imagenResId = R.drawable.mario_kart // Coincide con mario_kart.jpg
                    ),
                    Juego(
                        nombre = "Animal Crossing",
                        descripcion = "Simulación de vida",
                        precio = 54.99,
                        categoria = "Simulación",
                        imagenResId = R.drawable.animal_crossing // Coincide con animal_crossing.png
                    ),
                    Juego(
                        nombre = "Grand Theft Auto V",
                        descripcion = "Acción y aventura",
                        precio = 69.99,
                        categoria = "Acción",
                        imagenResId = R.drawable.gtav // Coincide con gtav.png
                    ),
                    Juego(
                        nombre = "Resident Evil 4",
                        descripcion = "Survival horror",
                        precio = 49.99,
                        categoria = "Terror",
                        imagenResId = R.drawable.resident_evil // Coincide con resident_evil.jpg
                    ),
                    Juego(
                        nombre = "The Witcher 3",
                        descripcion = "RPG de mundo abierto",
                        precio = 39.99,
                        categoria = "RPG",
                        imagenResId = R.drawable.thewitcher3 // Coincide con thewitcher3.png
                    )
                )
                juegosEjemplo.forEach { repository.insertJuego(it) }
            }
        }
    }

    fun agregarJuego(nombre: String, descripcion: String, precio: Double, categoria: String, imagenResId: Int, imagenUri: String? = null) {
        viewModelScope.launch {
            repository.insertJuego(Juego(nombre = nombre, descripcion = descripcion, precio = precio, categoria = categoria, imagenResId = imagenResId, imagenUri = imagenUri))
        }
    }

    fun agregarAlCarrito(juego: Juego) {
        viewModelScope.launch { repository.updateJuego(juego.copy(enCarrito = true, cantidad = 1)) }
    }

    fun removerDelCarrito(juego: Juego) {
        viewModelScope.launch { repository.updateJuego(juego.copy(enCarrito = false, cantidad = 1)) }
    }

    fun aumentarCantidad(juego: Juego) {
        if (juego.cantidad < 99) viewModelScope.launch { repository.updateJuego(juego.copy(cantidad = juego.cantidad + 1)) }
    }

    fun disminuirCantidad(juego: Juego) {
        if (juego.cantidad > 1) viewModelScope.launch { repository.updateJuego(juego.copy(cantidad = juego.cantidad - 1)) }
        else removerDelCarrito(juego)
    }
}