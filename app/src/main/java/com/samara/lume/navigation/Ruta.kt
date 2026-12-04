package com.samara.lume.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import com.samara.lume.R

/*
  NAVEGACIÓN · RUTAS DE LA APP

  Define las pantallas a las que se puede navegar. Cada ruta tiene:
  - path: la "dirección" interna que usa el NavHost (no la ve el usuario).
  - labelRes: el id del texto en strings.xml. @StringRes avisa de que es un id.
  - icon: el icono de la barra inferior.

  Es una sealed class: solo existen las rutas declaradas aquí dentro.
  MainActivity usa estas rutas tanto en el NavHost como en la NavigationBar.
*/
sealed class Ruta(val path: String, @StringRes val labelRes: Int, val icon: ImageVector) {

    // Pestaña 1 y pantalla de inicio.
    object MiRopaScreen : Ruta(
        path = "ropa",
        labelRes = R.string.nav_ropa,
        icon = Icons.Filled.Checkroom
    )

    // Pestaña 2: el tiempo y las sugerencias.
    object HoyScreen : Ruta(
        path = "hoy",
        labelRes = R.string.nav_hoy,
        icon = Icons.Filled.WbSunny
    )

    // No está en la barra inferior: se llega con el botón + flotante.
    object NuevaPrendaScreen : Ruta(
        path = "nueva",
        labelRes = R.string.nav_nueva,
        icon = Icons.Filled.Add
    )

    /*
      Ruta DINÁMICA con parámetro.
      "{prendaId}" es un marcador de posición: el NavHost lo rellena con el
      valor real al navegar. El nombre tiene que ser idéntico en la ruta, en el
      navArgument del NavHost y en el getInt() que lo lee.
     */
    object DetalleScreen : Ruta(
        path = "detalle/{prendaId}",
        labelRes = R.string.nav_detalle,
        icon = Icons.Filled.Info
    ) {
        // Construye la ruta real: crearRuta(4) -> "detalle/4".
        fun crearRuta(prendaId: Int) = "detalle/$prendaId"
    }
}
