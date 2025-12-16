package com.example.myapplicationplay.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.myapplicationplay.model.Juego
import com.example.myapplicationplay.viewmodel.JuegoViewModel


fun String.toCategoryColor(): Color {
    return when (this.lowercase()) {
        "acción" -> Color(0xFFE50914) // Rojo Intenso
        "terror" -> Color(0xFF000000) // Negro
        "aventura" -> Color(0xFF008000) // Verde Bosque
        "deportes" -> Color(0xFF00439C) // Azul PS
        "rpg" -> Color(0xFF800080) // Púrpura
        "simulación" -> Color(0xFFFFA500) // Naranja
        else -> Color.Gray // Color por defecto
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Juegos(
    viewModel: JuegoViewModel,
    onAgregarJuegoClick: () -> Unit,
    onCarritoClick: () -> Unit
) {
    val todosLosJuegos by viewModel.todosLosJuegos.collectAsState()
    val juegosFiltrados by viewModel.juegosFiltrados.collectAsState()
    val juegosEnCarrito by viewModel.juegosEnCarrito.collectAsState()
    val juegosComprados by viewModel.juegosComprados.collectAsState()
    val textoBusqueda by viewModel.searchText.collectAsState()

    var selectedItem by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (selectedItem == 2) Icons.Default.LibraryBooks else Icons.Default.SportsEsports,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 8.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = when(selectedItem) {
                                1 -> "Buscar Juego"
                                2 -> "Mi Biblioteca"
                                else -> "GameHub"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onCarritoClick) {
                        BadgedBox(
                            badge = {
                                if (juegosEnCarrito.isNotEmpty()) {
                                    Badge { Text(juegosEnCarrito.size.toString()) }
                                }
                            }
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Carrito")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                    label = { Text("Inicio") },
                    selected = selectedItem == 0,
                    onClick = { selectedItem = 0; viewModel.onSearchTextChange("") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                    label = { Text("Buscar") },
                    selected = selectedItem == 1,
                    onClick = { selectedItem = 1 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.LibraryBooks, contentDescription = "Biblioteca") },
                    label = { Text("Biblioteca") },
                    selected = selectedItem == 2,
                    onClick = { selectedItem = 2; viewModel.onSearchTextChange("") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Add, contentDescription = "Agregar") },
                    label = { Text("Agregar") },
                    selected = selectedItem == 3,
                    onClick = {
                        selectedItem = 3
                        onAgregarJuegoClick()
                        selectedItem = 0
                    }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (selectedItem == 0) {
                if (todosLosJuegos.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No hay juegos disponibles") }
                } else {
                    LazyColumn(contentPadding = PaddingValues(16.dp)) {
                        items(todosLosJuegos) { juego ->
                            ItemJuego(
                                juego = juego,
                                onAgregarAlCarrito = { viewModel.agregarAlCarrito(juego) },
                                onRemoverDelCarrito = { viewModel.removerDelCarrito(juego) }
                            )
                        }
                    }
                }
            }

            if (selectedItem == 1) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = textoBusqueda,
                        onValueChange = { viewModel.onSearchTextChange(it) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Buscar...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    if (juegosFiltrados.isEmpty() && textoBusqueda.isNotEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No disponible por el momento", color = Color.Gray)
                        }
                    } else {
                        LazyColumn {
                            items(juegosFiltrados) { juego ->
                                ItemJuego(
                                    juego = juego,
                                    onAgregarAlCarrito = { viewModel.agregarAlCarrito(juego) },
                                    onRemoverDelCarrito = { viewModel.removerDelCarrito(juego) }
                                )
                            }
                        }
                    }
                }
            }

            if (selectedItem == 2) {
                if (juegosComprados.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.SportsEsports, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Aún no has comprado juegos", color = Color.Gray)
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(juegosComprados) { juego ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Box(modifier = Modifier.height(180.dp)) {
                                    val imagen = if (!juego.imagenUri.isNullOrEmpty()) rememberAsyncImagePainter(juego.imagenUri) else painterResource(id = juego.imagenResId)
                                    Image(
                                        painter = imagen,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(Color.Transparent, Color.Black),
                                                    startY = 100f
                                                )
                                            ),
                                        contentAlignment = Alignment.BottomStart
                                    ) {
                                        Text(
                                            text = juego.nombre,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(12.dp),
                                            maxLines = 2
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
}

@Composable
fun ItemJuego(juego: Juego, onAgregarAlCarrito: () -> Unit, onRemoverDelCarrito: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            val imagen = if (!juego.imagenUri.isNullOrEmpty()) rememberAsyncImagePainter(juego.imagenUri) else painterResource(id = juego.imagenResId)
            Image(painter = imagen, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(100.dp).clip(RoundedCornerShape(8.dp)))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = juego.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = juego.categoria.toCategoryColor(),
                    modifier = Modifier.padding(bottom = 4.dp, top = 4.dp)
                ) {
                    Text(
                        text = juego.categoria,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Text(text = juego.descripcion, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "$${String.format("%.2f", juego.precio)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    if (juego.comprado) {
                        Text("Comprado", color = Color.Green, fontWeight = FontWeight.Bold)
                    } else if (juego.enCarrito) {
                        IconButton(onClick = onRemoverDelCarrito) { Icon(Icons.Default.RemoveShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.error) }
                    } else {
                        FilledTonalButton(onClick = onAgregarAlCarrito) { Icon(Icons.Default.AddShoppingCart, null); Spacer(Modifier.width(4.dp)); Text("Agregar") }
                    }
                }
            }
        }
    }
}