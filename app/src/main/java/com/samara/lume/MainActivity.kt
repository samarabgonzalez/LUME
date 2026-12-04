package com.samara.lume

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.samara.lume.navigation.Ruta
import com.samara.lume.ui.theme.LUMETheme
import com.samara.lume.view.HoyScreen
import com.samara.lume.view.MiRopaScreen
import com.samara.lume.view.PantallaDetalleScreen
import com.samara.lume.view.NuevaPrendaScreen
import com.samara.lume.viewmodel.DetallePrendaViewModel
import com.samara.lume.viewmodel.DetallePrendaViewModelFactory
import com.samara.lume.viewmodel.HoyUiState
import com.samara.lume.viewmodel.HoyViewModel
import com.samara.lume.viewmodel.HoyViewModelFactory
import com.samara.lume.viewmodel.PrendaViewModel
import com.samara.lume.viewmodel.PrendaViewModelFactory

/*
  PUNTO DE ENTRADA DE LA APP

  MainActivity es la única Activity. Su trabajo es:
  1) Recoger el repositorio de LumeApplication.
  2) Crear la factoría y pedir el ViewModel.
  3) Dibujar la interfaz (LumeApp) dentro del tema.
*/
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as LumeApplication
        val factory = PrendaViewModelFactory(app.repository)
        val hoyFactory = HoyViewModelFactory(app.tiempoRepository)

        enableEdgeToEdge()
        setContent {
            LUMETheme {
                val prendaViewModel: PrendaViewModel = viewModel(factory = factory)
                val hoyViewModel: HoyViewModel = viewModel(factory = hoyFactory)
                LumeApp(viewModel = prendaViewModel, hoyViewModel = hoyViewModel)
            }
        }
    }
}

/*
  ESTRUCTURA PRINCIPAL DE LA INTERFAZ

  Monta el Scaffold (barra superior + barra inferior + contenido) y el NavHost,
  que decide qué pantalla se ve según la ruta activa.

  Las pantallas no conocen el ViewModel ni el navController: aquí les pasamos
  los datos que necesitan y funciones lambda para avisar de las acciones
  (state hoisting).
*/
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LumeApp(viewModel: PrendaViewModel, hoyViewModel: HoyViewModel) {
    // El navController es el que nos permite cambiar de pantalla.
    val navController = rememberNavController()

    // Qué destino está activo en la pila de navegación (para el título y las pestañas).
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = navBackStackEntry?.destination?.route

    // Título de la barra superior según la pantalla.
    val titulo = when (rutaActual) {
        Ruta.HoyScreen.path -> stringResource(R.string.titulo_hoy)
        Ruta.NuevaPrendaScreen.path -> stringResource(R.string.titulo_nueva)
        Ruta.DetalleScreen.path -> stringResource(R.string.titulo_detalle)
        else -> stringResource(R.string.titulo_ropa)
    }

    // Nueva y Detalle son pantallas "hijas" de Mi ropa: llevan flecha atrás
    // y la pestaña Mi ropa sigue marcada.
    val esPantallaHija = rutaActual == Ruta.NuevaPrendaScreen.path ||
        rutaActual == Ruta.DetalleScreen.path
    val enHoy = rutaActual == Ruta.HoyScreen.path

    // La lista viene de Room a través del ViewModel. Cada vez que Room emite
    // una lista nueva, la pantalla se recompone sola.
    val prendas by viewModel.listaPrendas.collectAsStateWithLifecycle()
    // El estado de Hoy se lee aquí arriba porque lo usan la pantalla
    // y, en el paso 14, también el Snackbar.
    val estadoHoy by hoyViewModel.uiState.collectAsStateWithLifecycle()
    val ciudad by hoyViewModel.ciudad.collectAsStateWithLifecycle()

    // SNACKBAR (paso 14)
    // snackbarHostState es el "mando" de los avisos: con él se muestran.
    val snackbarHostState = remember { SnackbarHostState() }
    // stringResource es @Composable: se lee aquí fuera, no dentro del LaunchedEffect.
    val textoReintentar = stringResource(R.string.accion_reintentar)

    // Se relanza cada vez que cambia el estado de Hoy o la pestaña.
    // Al salir de Hoy se cancela y el aviso se cierra solo.
    LaunchedEffect(estadoHoy, enHoy) {
        val estado = estadoHoy // copia local para poder leer estado.mensaje (smart cast)
        if (enHoy && estado is HoyUiState.Error) {
            val resultado = snackbarHostState.showSnackbar(
                message = estado.mensaje,
                actionLabel = textoReintentar
            )
            if (resultado == SnackbarResult.ActionPerformed) {
                hoyViewModel.cargarTiempo() // han pulsado REINTENTAR en el aviso
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = {
                    if (esPantallaHija) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.accion_volver)
                            )
                        }
                    }
                },
                // El hueco derecho de la barra: el botón ⟳ solo en Hoy.
                actions = {
                    if (enHoy) {
                        IconButton(onClick = { hoyViewModel.cargarTiempo() }) {
                            Icon(
                                Icons.Filled.Refresh,
                                contentDescription = stringResource(R.string.accion_actualizar)
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                // El orden de esta lista es el orden de los iconos en la barra.
                listOf(Ruta.MiRopaScreen, Ruta.HoyScreen).forEach { ruta ->
                    val seleccionada = if (ruta == Ruta.HoyScreen) enHoy else !enHoy
                    NavigationBarItem(
                        selected = seleccionada,
                        onClick = {
                            // Solo navego si la pestaña no es la que ya está marcada.
                            if (!seleccionada) {
                                navController.navigate(ruta.path) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(ruta.icon, contentDescription = stringResource(ruta.labelRes)) },
                        label = { Text(stringResource(ruta.labelRes)) }
                    )
                }
            }
        },
        floatingActionButton = {
            // El botón + solo aparece en Mi ropa.
            if (rutaActual == Ruta.MiRopaScreen.path) {
                FloatingActionButton(
                    onClick = { navController.navigate(Ruta.NuevaPrendaScreen.path) },
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.accion_nueva))
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Ruta.MiRopaScreen.path,
            modifier = Modifier.padding(innerPadding)
        ) {
            // RELLENOS: cada Text se sustituye por su pantalla en los pasos 10 a 13.
            composable(Ruta.MiRopaScreen.path) {
                MiRopaScreen(
                    prendas = prendas,
                    onFavoritaClick = { prenda ->
                        // El ViewModel hace el UPDATE y Room emite la lista nueva.
                        viewModel.cambiarFavorita(prenda)
                    },
                    onPrendaClick = { prendaId ->
                        // crearRuta(4) construye "detalle/4".
                        navController.navigate(Ruta.DetalleScreen.crearRuta(prendaId))
                    }
                )
            }
            composable(Ruta.NuevaPrendaScreen.path) {
                NuevaPrendaScreen(
                    onGuardar = { nombre, categoria, color, talla, marca, temporada, fotoUri, favorita ->
                        // El ViewModel hace el INSERT y Room emite la lista nueva.
                        viewModel.agregarPrenda(nombre, categoria, color, talla, marca, temporada, fotoUri, favorita)
                        // Vuelvo a la lista, donde la tarjeta nueva ya aparece.
                        navController.popBackStack()
                    }
                )
            }
            composable(Ruta.HoyScreen.path) {
                HoyScreen(
                    uiState = estadoHoy,
                    ciudad = ciudad,
                    prendas = prendas, // la misma lista de Room que Mi ropa
                    onCiudadClick = { nueva -> hoyViewModel.elegirCiudad(nueva) },
                    onReintentar = { hoyViewModel.cargarTiempo() }
                )
            }
            composable(
                route = Ruta.DetalleScreen.path,
                arguments = listOf(
                    navArgument("prendaId") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                // Leo el argumento del Bundle de la entrada de la pila.
                val id = backStackEntry.arguments?.getInt("prendaId") ?: 0

                // Este ViewModel necesita el repositorio, así que lo creo con su
                // factoría. Queda atado a esta entrada de la pila: al volver a la
                // lista se destruye y al abrir otra prenda se crea uno nuevo.
                val app = LocalContext.current.applicationContext as LumeApplication
                val detalleViewModel: DetallePrendaViewModel = viewModel(
                    factory = DetallePrendaViewModelFactory(app.repository)
                )

                PantallaDetalleScreen(
                    prendaId = id,
                    viewModel = detalleViewModel,
                    onEliminar = { prenda ->
                        viewModel.eliminarPrenda(prenda) // el ViewModel de la lista
                        navController.popBackStack()     // y vuelvo a la lista
                    }
                )
            }
        }
    }
}
