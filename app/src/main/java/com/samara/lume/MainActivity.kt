package com.samara.lume

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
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
import androidx.compose.ui.platform.LocalConfiguration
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
import com.samara.lume.view.NuevaPrendaScreen
import com.samara.lume.view.PantallaDetalleScreen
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
  1) Recoger los repositorios de LumeApplication.
  2) Crear las factorías y pedir los ViewModels.
  3) Dibujar la interfaz (LumeApp) dentro del tema.
*/
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // "application" es un Application genérico; con "as" lo convierto en el mío
        // para poder leer sus repositorios (funciona porque está en el Manifest).
        val app = application as LumeApplication
        val factory = PrendaViewModelFactory(app.repository)
        val hoyFactory = HoyViewModelFactory(app.tiempoRepository)

        // Dibuja la app hasta los bordes de la pantalla (detrás de la barra de estado).
        enableEdgeToEdge()
        // setContent: aquí empieza la interfaz hecha con Compose (sin XML).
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
  ESTRUCTURA PRINCIPAL DE LA INTERFAZ (versión final)

  Un solo Scaffold y un solo NavHost para toda la app:
  - topBar: título según la ruta, flecha atrás en las pantallas hijas y
    botón de refrescar en Hoy.
  - En vertical: NavigationBar abajo y FAB en Mi ropa.
  - En apaisado: NavigationRail a la izquierda con el FAB arriba.
  - snackbarHost: el aviso de error de Hoy.

  Las pantallas no conocen el navController: reciben datos y lambdas.
*/
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LumeApp(viewModel: PrendaViewModel, hoyViewModel: HoyViewModel) {
    // rememberNavController: objeto que recuerda en qué pantalla estoy y me deja cambiar de pantalla.
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    // "?." significa: si es null, no sigas (evita que la app se cierre por un null).
    val rutaActual = navBackStackEntry?.destination?.route

    // Paso 15: ¿está el móvil girado? Al girar, Android recrea la Activity y
    // esta línea se vuelve a evaluar con el valor nuevo.
    val apaisado = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val titulo = when (rutaActual) {
        Ruta.HoyScreen.path -> stringResource(R.string.titulo_hoy)
        Ruta.NuevaPrendaScreen.path -> stringResource(R.string.titulo_nueva)
        Ruta.DetalleScreen.path -> stringResource(R.string.titulo_detalle)
        else -> stringResource(R.string.titulo_ropa)
    }
    val esPantallaHija = rutaActual == Ruta.NuevaPrendaScreen.path ||
        rutaActual == Ruta.DetalleScreen.path
    val enHoy = rutaActual == Ruta.HoyScreen.path

    // Datos que observan las pantallas.
    val prendas by viewModel.listaPrendas.collectAsStateWithLifecycle()
    val estadoHoy by hoyViewModel.uiState.collectAsStateWithLifecycle()
    val ciudad by hoyViewModel.ciudad.collectAsStateWithLifecycle()

    // Snackbar de Hoy (paso 14).
    val snackbarHostState = remember { SnackbarHostState() }
    val textoReintentar = stringResource(R.string.accion_reintentar)
    // getString necesita el contexto: dentro del LaunchedEffect no puedo usar stringResource.
    val contexto = LocalContext.current
    LaunchedEffect(estadoHoy, enHoy) {
        val estado = estadoHoy
        if (enHoy && estado is HoyUiState.Error) {
            val resultado = snackbarHostState.showSnackbar(
                message = if (estado.codigo != null) contexto.getString(estado.mensajeRes, estado.codigo)
                    else contexto.getString(estado.mensajeRes),
                actionLabel = textoReintentar
            )
            if (resultado == SnackbarResult.ActionPerformed) {
                hoyViewModel.cargarTiempo()
            }
        }
    }

    // PESTAÑAS. Ahora hay dos barras que hacen lo mismo (la de abajo y la
    // lateral), así que la lógica va en dos funciones locales y no se repite.
    // Las dos pestañas de abajo (o del lateral en apaisado).
    val pestanas = listOf(Ruta.MiRopaScreen, Ruta.HoyScreen)

    fun estaSeleccionada(ruta: Ruta): Boolean =
        if (ruta == Ruta.HoyScreen) enHoy else !enHoy

    fun irAPestana(ruta: Ruta) {
        // Solo navego si la pestaña no es la que ya está marcada.
        if (!estaSeleccionada(ruta)) {
            navController.navigate(ruta.path) {
                // popUpTo: al cambiar de pestaña quito de la pila las pantallas intermedias,
                // para que el botón atrás no vaya acumulando pantallas.
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true // no abre dos copias de la misma pantalla
                restoreState = true    // al volver a la pestaña, recupera cómo estaba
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
            // En apaisado no hay barra de abajo: la sustituye el rail.
            if (!apaisado) {
                NavigationBar {
                    pestanas.forEach { ruta ->
                        NavigationBarItem(
                            selected = estaSeleccionada(ruta),
                            onClick = { irAPestana(ruta) },
                            icon = { Icon(ruta.icon, contentDescription = stringResource(ruta.labelRes)) },
                            label = { Text(stringResource(ruta.labelRes)) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            // En apaisado el botón + está en el rail.
            if (!apaisado && rutaActual == Ruta.MiRopaScreen.path) {
                BotonNuevaPrenda(onClick = { navController.navigate(Ruta.NuevaPrendaScreen.path) })
            }
        },
        // Aquí es donde el Scaffold dibuja los avisos (Snackbar).
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        // Una fila: [rail si está apaisado] + [NavHost con el resto del ancho].
        // En vertical la fila solo tiene el NavHost, que ocupa todo.
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            if (apaisado) {
                NavigationRail(
                    header = {
                        BotonNuevaPrenda(onClick = { navController.navigate(Ruta.NuevaPrendaScreen.path) })
                    }
                ) {
                    pestanas.forEach { ruta ->
                        NavigationRailItem(
                            selected = estaSeleccionada(ruta),
                            onClick = { irAPestana(ruta) },
                            icon = { Icon(ruta.icon, contentDescription = stringResource(ruta.labelRes)) },
                            label = { Text(stringResource(ruta.labelRes)) }
                        )
                    }
                }
            }

            // NavHost: el "hueco" donde se pinta la pantalla que toque según la ruta.
            NavHost(
                navController = navController,
                startDestination = Ruta.MiRopaScreen.path,
                modifier = Modifier.weight(1f)
            ) {
                composable(Ruta.MiRopaScreen.path) {
                    MiRopaScreen(
                        prendas = prendas,
                        onFavoritaClick = { prenda ->
                            viewModel.cambiarFavorita(prenda)
                        },
                        onPrendaClick = { prendaId ->
                            navController.navigate(Ruta.DetalleScreen.crearRuta(prendaId))
                        },
                        apaisado = apaisado
                    )
                }
                composable(Ruta.NuevaPrendaScreen.path) {
                    NuevaPrendaScreen(
                        onGuardar = { nombre, categoria, color, talla, marca, temporada, fotoUri, favorita ->
                            viewModel.agregarPrenda(nombre, categoria, color, talla, marca, temporada, fotoUri, favorita)
                            navController.popBackStack()
                        }
                    )
                }
                composable(Ruta.HoyScreen.path) {
                    HoyScreen(
                        uiState = estadoHoy,
                        ciudad = ciudad,
                        prendas = prendas,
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
                    // Saco el número que viajaba en la ruta "detalle/4" (si no hay, uso 0).
                    val id = backStackEntry.arguments?.getInt("prendaId") ?: 0
                    val app = LocalContext.current.applicationContext as LumeApplication
                    val detalleViewModel: DetallePrendaViewModel = viewModel(
                        factory = DetallePrendaViewModelFactory(app.repository)
                    )
                    PantallaDetalleScreen(
                        prendaId = id,
                        viewModel = detalleViewModel,
                        onEliminar = { prenda ->
                            viewModel.eliminarPrenda(prenda)
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}

// Paso 15: el botón + sale en dos sitios (FAB en vertical, cabecera del rail
// en apaisado). Se escribe una vez y se usa en los dos.
@Composable
fun BotonNuevaPrenda(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.primaryContainer
    ) {
        Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.accion_nueva))
    }
}
