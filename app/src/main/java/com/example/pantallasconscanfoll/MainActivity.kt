package com.example.pantallasconscanfoll

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pantallasconscanfoll.data.Receta
import com.example.pantallasconscanfoll.ui.RecetarioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: RecetarioViewModel = viewModel(factory = RecetarioViewModel.Factory)
            AppRecetario(viewModel)
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Inicio : Screen("inicio", "Pantalla de inicio", Icons.Filled.Home)
    object Categorias : Screen("categorias", "Categorías", Icons.Filled.List)
    object Perfil : Screen("perfil", "Mi Perfil", Icons.Filled.Settings)
}

data class CategoriaItem(val titulo: String, val imagenRes: Int)

val items = listOf(Screen.Inicio, Screen.Categorias, Screen.Perfil)

@Composable
fun AppRecetario(viewModel: RecetarioViewModel) {
    val navController = rememberNavController()
    Scaffold(
        topBar = { RecetarioTopBar(navController = navController) },
        content = { padding ->
            NavHostRecetario(
                navController = navController,
                modifier = Modifier.padding(padding),
                viewModel = viewModel
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecetarioTopBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val currentScreen = items.find { it.route == currentRoute } ?: Screen.Inicio

    TopAppBar(
        title = { Text(currentScreen.title) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xFF8B4513),
            titleContentColor = Color.White,
            actionIconContentColor = Color.White
        ),
        actions = {
            items.forEach { screen ->
                IconButton(onClick = {
                    if (currentRoute != screen.route) {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }) {
                    Icon(
                        imageVector = screen.icon,
                        contentDescription = screen.title
                    )
                }
            }
        }
    )
}

@Composable
fun NavHostRecetario(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    viewModel: RecetarioViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Inicio.route,
        modifier = modifier
    ) {
        composable(Screen.Inicio.route) {
            InicioScreen(viewModel)
        }
        composable(Screen.Categorias.route) {
            CategoriasScreen()
        }
        composable(Screen.Perfil.route) {
            PerfilScreen()
        }
    }
}

@Composable
fun InicioScreen(viewModel: RecetarioViewModel) {
    val listaRecetas by viewModel.listaRecetas.collectAsState()
    var mostrarDialogoAgregar by remember { mutableStateOf(false) }
    var recetaSeleccionada by remember { mutableStateOf<Receta?>(null) }
    var mostrarDialogoDetalle by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostrarDialogoAgregar = true },
                containerColor = Color(0xFF8B4513),
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar Receta")
            }
        }
    ) { paddingInterno ->

        if (mostrarDialogoAgregar) {
            DialogoAgregarReceta(
                onDismiss = { mostrarDialogoAgregar = false },
                onConfirm = { nombre, tiempo, ingredientes, procedimiento ->
                    viewModel.agregarReceta(nombre, tiempo, ingredientes, procedimiento)
                    mostrarDialogoAgregar = false
                }
            )
        }

        if (mostrarDialogoDetalle && recetaSeleccionada != null) {
            DialogoDetalleReceta(
                receta = recetaSeleccionada!!,
                onDismiss = { mostrarDialogoDetalle = false },
                onEliminar = {
                    viewModel.eliminarReceta(it)
                    mostrarDialogoDetalle = false
                }
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFFF0F5))
                .padding(paddingInterno),
            contentPadding = PaddingValues(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    contentAlignment = Alignment.Center 
                ) {
                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .border(1.dp, Color(0xFF8B4513), RoundedCornerShape(100.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img), // Asegúrate de que R.drawable.img exista
                            contentDescription = "Imagen Decorativa",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
            // --- FIN DE MODIFICACIÓN ---

            item {
                Text(
                    text = "Tus recetas guardadas:",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF8B4513),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
            }

            if (listaRecetas.isEmpty()) {
                item {
                    Text("No hay recetas aún. ¡Agrega una con el botón +!")
                }
            } else {
                items(listaRecetas, key = { it.id }) { receta ->
                    RecetaCard(
                        receta = receta,
                        onClick = {
                            recetaSeleccionada = receta
                            mostrarDialogoDetalle = true
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DialogoAgregarReceta(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var tiempo by remember { mutableStateOf("") }
    var ingredientes by remember { mutableStateOf("") }
    var procedimiento by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva Receta") },
        text = {
            Column(modifier = Modifier.verticalScroll(scrollState).padding(end = 8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del Platillo") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = tiempo,
                    onValueChange = { tiempo = it },
                    label = { Text("Tiempo de Preparación (ej: 30 min)") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = ingredientes,
                    onValueChange = { ingredientes = it },
                    label = { Text("Ingredientes (separados por coma o línea)") },
                    modifier = Modifier.fillMaxWidth().height(100.dp).padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = procedimiento,
                    onValueChange = { procedimiento = it },
                    label = { Text("Procedimiento (pasos)") },
                    modifier = Modifier.fillMaxWidth().height(150.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombre.isNotBlank() && tiempo.isNotBlank())
                        onConfirm(nombre, tiempo, ingredientes, procedimiento)
                },
                enabled = nombre.isNotBlank()
            ) {
                Text("Guardar Receta")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun DialogoDetalleReceta(
    receta: Receta,
    onDismiss: () -> Unit,
    onEliminar: (Receta) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(receta.nombre, fontWeight = FontWeight.Bold) },
        text = {
            val scrollState = rememberScrollState()
            Column(modifier = Modifier.verticalScroll(scrollState).padding(end = 8.dp)) {
                Text("Tiempo de Preparación: ${receta.tiempoPreparacion}", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))

                Text("Ingredientes:", fontWeight = FontWeight.Bold)
                Text(receta.ingredientes, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))

                Text("Procedimiento:", fontWeight = FontWeight.Bold)
                Text(receta.procedimiento, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B4513))
            ) {
                Text("Cerrar")
            }
        },
        dismissButton = {
            Button(
                onClick = { onEliminar(receta) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB00020))
            ) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar", modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Eliminar")
            }
        }
    )
}

@Composable
fun RecetaCard(receta: Receta, onClick: () -> Unit) {
    val esRecetaEstatica = receta.id == 0

    Card(
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .height(if (esRecetaEstatica) 200.dp else 100.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = receta.nombre,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF8B4513),
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )

            if (esRecetaEstatica) {
                Image(
                    painter = painterResource(id = receta.tiempoPreparacion.toIntOrNull() ?: R.drawable.postres),
                    contentDescription = receta.nombre,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp)
                        .padding(bottom = 8.dp)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Tiempo: ${receta.tiempoPreparacion}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                    Text(
                        text = "(Receta guardada por usuario)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray
                    )
                }
            }
        }
    }
}

@Composable
fun CategoriasScreen() {
    val listaCategorias = listOf(
        CategoriaItem("Postres", R.drawable.postres),
        CategoriaItem("Plato fuerte", R.drawable.platofuerte),
        CategoriaItem("Entradas", R.drawable.platilloentrada),
        CategoriaItem("Bebidas", R.drawable.postres),
        CategoriaItem("Ensaladas", R.drawable.platofuerte),
        CategoriaItem("Sopas", R.drawable.platilloentrada)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE6E6FA))
    ) {
        Text(
            text = "Explorar Categorías",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF4B0082),
            modifier = Modifier.padding(16.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(listaCategorias) { categoria ->
                RecetaCard(
                    receta = Receta(
                        id = 0,
                        nombre = categoria.titulo,
                        tiempoPreparacion = categoria.imagenRes.toString(),
                        ingredientes = "N/A",
                        procedimiento = "Receta de la categoría ${categoria.titulo}",
                    ),
                    onClick = {}
                )
            }
        }
    }
}

@Composable
fun PerfilScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFAF0))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Mi Perfil",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF2E8B57),
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text(text = "Nombre de Usuario: NOMBRE X", style = MaterialTheme.typography.bodyLarge)
        Text(text = "Recetas Guardadas: 5", style = MaterialTheme.typography.bodyLarge)
    }
}