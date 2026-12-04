package com.samara.lume.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

/*
  COMPONENTES REUTILIZABLES (view)

  Piezas pequeñas que salen en más de una pantalla: el recuadro con la foto
  de la prenda (lista, detalle y Hoy) y la etiqueta redondeada (temporada en
  la lista, categoría en el detalle).
  Escribirlas una vez deja las pantallas cortas y fáciles de leer.
*/

// Recuadro redondeado con la foto de la prenda. El tamaño lo decide quien
// lo usa con el modifier: 60 dp en la lista, todo el ancho en el detalle.
@Composable
fun FotoPrenda(fotoUri: String?, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp)) // primero se recortan las esquinas...
            .background(MaterialTheme.colorScheme.surfaceContainerHigh), // ...y luego se pinta
        contentAlignment = Alignment.Center
    ) {
        if (fotoUri != null) {
            // Con foto: Coil la carga desde su dirección y la recorta para
            // llenar el recuadro sin deformarla.
            AsyncImage(
                model = fotoUri,
                contentDescription = null, // el nombre de la prenda ya va al lado
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Sin foto: la percha, ocupando la mitad del recuadro.
            Icon(
                imageVector = Icons.Filled.Checkroom,
                contentDescription = null, // decorativo
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxSize(0.5f)
            )
        }
    }
}

// Pastilla con texto. destacada = true usa el color del chip elegido.
@Composable
fun Etiqueta(texto: String, destacada: Boolean = false) {
    val fondo = if (destacada) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHigh
    Surface(color = fondo, shape = RoundedCornerShape(6.dp)) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
