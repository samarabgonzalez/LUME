package com.samara.lume.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.samara.lume.R
import com.samara.lume.data.local.PrendaEntity
import com.samara.lume.ui.theme.LUMETheme
import com.samara.lume.util.OpcionesPrenda

/*
  PANTALLA MI ROPA (view)

  Muestra un resumen arriba, los chips para filtrar por categoría y la lista
  de prendas guardadas en Room, cada una en una tarjeta con su foto, nombre,
  categoría · color · talla, temporada y el corazón de favorita.
  Si el armario está vacío, enseña un mensaje en lugar de la lista.

  Esta pantalla NO sabe de dónde vienen los datos ni sabe navegar: recibe la
  lista ya hecha y dos funciones para avisar hacia arriba:
  - onFavoritaClick: se ha pulsado el corazón de esta prenda.
  - onPrendaClick: se ha pulsado la tarjeta con este id.
  Quien decide qué hacer es LumeApp (ViewModel y navController).
*/
/*
  PANTALLA MI ROPA (paso 15)

  Ahora decide cómo se reparte la pantalla:
  - En vertical: solo la lista. Pulsar una tarjeta abre el Detalle.
  - En apaisado: lista a la izquierda y ficha a la derecha. Pulsar una
    tarjeta solo la SELECCIONA; no se navega a ningún sitio.
*/
@Composable
fun MiRopaScreen(
    prendas: List<PrendaEntity>,
    onFavoritaClick: (PrendaEntity) -> Unit,
    onPrendaClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    apaisado: Boolean = false
) {
    // Id de la tarjeta elegida en apaisado. Int? porque al principio no hay ninguna.
    // Estado de la interfaz, no un dato de Room: vive aquí y no en el ViewModel.
    var seleccionadaId by rememberSaveable { mutableStateOf<Int?>(null) }

    if (!apaisado) {
        ListaPrendas(
            prendas = prendas,
            onFavoritaClick = onFavoritaClick,
            onPrendaClick = onPrendaClick,
            modifier = modifier
        )
    } else {
        // Busco la elegida en la lista que ya tengo: no hace falta ir a Room.
        val seleccionada = prendas.find { prenda -> prenda.id == seleccionadaId }

        Row(modifier = modifier.fillMaxSize()) {
            ListaPrendas(
                prendas = prendas,
                onFavoritaClick = onFavoritaClick,
                onPrendaClick = { prendaId -> seleccionadaId = prendaId }, // selecciona, no navega
                modifier = Modifier.weight(1f),
                seleccionadaId = seleccionadaId
            )
            VerticalDivider() // la línea entre los dos paneles
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                if (seleccionada == null) {
                    Text(
                        text = stringResource(R.string.apaisado_elige),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    // La misma ficha del Detalle (paso 12), sin botón Eliminar.
                    FichaPrenda(
                        prenda = seleccionada,
                        onFavoritaClick = { onFavoritaClick(seleccionada) }
                    )
                }
            }
        }
    }
}

// Antes se llamaba MiRopaScreen. Ahora es solo la lista y la usan
// los dos modos: vertical y apaisado.
@Composable
fun ListaPrendas(
    prendas: List<PrendaEntity>,
    onFavoritaClick: (PrendaEntity) -> Unit,
    onPrendaClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    seleccionadaId: Int? = null // en apaisado, la tarjeta elegida
) {
    // Categoría elegida en los chips. null significa "Todas".
    // Es estado de la PANTALLA (no un dato de Room): vive aquí, no en el ViewModel.
    var filtro by rememberSaveable { mutableStateOf<String?>(null) }

    // Se recalcula en cada recomposición: al pulsar un chip cambia "filtro"
    // y la lista visible se vuelve a calcular sola.
    val visibles = if (filtro == null) prendas
        else prendas.filter { prenda -> prenda.categoria == filtro }

    if (prendas.isEmpty()) {
        // ESTADO VACÍO: la primera vez que se abre la app.
        ArmarioVacio(modifier = modifier)
    } else {
        // LazyColumn: lista vertical que solo dibuja las filas visibles.
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            // 88 dp abajo para que el botón + no tape la última tarjeta.
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp) // separación entre filas
        ) {
            item { ResumenArmario(prendas) }
            item {
                FiltroCategorias(
                    seleccionada = filtro,
                    onSeleccionar = { categoria -> filtro = categoria }
                )
            }

            // Hay ropa, pero ninguna de la categoría elegida.
            if (visibles.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.filtro_vacio),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Una tarjeta por prenda. La key (el id) ayuda a Compose a saber
            // qué tarjeta ha cambiado sin redibujar toda la lista.
            items(items = visibles, key = { prenda -> prenda.id }) { prenda ->
                TarjetaPrenda(
                    prenda = prenda,
                    seleccionada = prenda.id == seleccionadaId,
                    onClick = { onPrendaClick(prenda.id) },
                    onFavoritaClick = { onFavoritaClick(prenda) }
                )
            }
        }
    }
}

// Lo que se ve cuando no hay ninguna prenda guardada.
@Composable
fun ArmarioVacio(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Checkroom,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = stringResource(R.string.vacio_titulo), style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.vacio_texto),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

// Tarjeta del resumen: cuántas prendas y cuántas favoritas.
@Composable
fun ResumenArmario(prendas: List<PrendaEntity>) {
    val favoritas = prendas.count { prenda -> prenda.favorita }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Círculo blanco translúcido con la percha.
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Checkroom, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Column {
                Text(text = stringResource(R.string.resumen_titulo), style = MaterialTheme.typography.labelMedium)
                Text(
                    text = pluralStringResource(R.plurals.resumen_num, prendas.size, prendas.size),
                    style = MaterialTheme.typography.headlineMedium, // el número grande
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = pluralStringResource(R.plurals.resumen_favoritas, favoritas, favoritas),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// Fila horizontal de chips: "Todas" y una por categoría.
@Composable
fun FiltroCategorias(
    seleccionada: String?,
    onSeleccionar: (String?) -> Unit // null = "Todas"
) {
    // LazyRow: como LazyColumn pero en horizontal. Se desliza con el dedo.
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            FilterChip(
                selected = seleccionada == null,
                onClick = { onSeleccionar(null) },
                leadingIcon = if (seleccionada == null) {
                    // ✓ solo en el chip elegido, como en el mockup.
                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                } else null,
                label = { Text(text = stringResource(R.string.filtro_todas)) }
            )
        }
        items(OpcionesPrenda.categorias) { categoria ->
            FilterChip(
                selected = seleccionada == categoria,
                onClick = { onSeleccionar(categoria) },
                leadingIcon = if (seleccionada == categoria) {
                    // ✓ solo en el chip elegido, como en el mockup.
                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                } else null,
                label = { Text(text = categoria) }
            )
        }
    }
}

// Una tarjeta de la lista.
@Composable
fun TarjetaPrenda(
    prenda: PrendaEntity,
    seleccionada: Boolean = false,
    onClick: () -> Unit,
    onFavoritaClick: () -> Unit
) {
    // OutlinedCard con onClick: toda la tarjeta es pulsable (con borde, como el mockup).
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        // Seleccionada: borde de 2 dp terracota. Si no, el borde normal.
        border = if (seleccionada) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            CardDefaults.outlinedCardBorder()
        }
    ) {
        // Fila: foto | textos | corazón.
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FotoPrenda(fotoUri = prenda.fotoUri, modifier = Modifier.size(60.dp))
            // weight(1f): la columna ocupa todo el ancho que dejan la foto y el corazón.
            Column(modifier = Modifier.weight(1f)) {
                Text(text = prenda.nombre, style = MaterialTheme.typography.titleMedium)
                Text(
                    // strings.xml: "%1$s · %2$s · %3$s"
                    text = stringResource(R.string.tarjeta_detalle, prenda.categoria, prenda.color, prenda.talla),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Etiqueta(texto = prenda.temporada)
            }
            IconButton(onClick = onFavoritaClick) {
                Icon(
                    imageVector = if (prenda.favorita) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = stringResource(
                        if (prenda.favorita) R.string.quitar_favorita else R.string.marcar_favorita
                    ),
                    tint = if (prenda.favorita) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Vista previa en Android Studio (no se ejecuta en la app real).
@Preview(showBackground = true)
@Composable
fun MiRopaScreenPreview() {
    LUMETheme {
        MiRopaScreen(
            prendas = listOf(
                PrendaEntity(
                    id = 1, nombre = "Cazadora vaquera", categoria = "Abrigo", color = "Azul",
                    talla = "M", temporada = "Todo el año", favorita = true, fechaAlta = 1794960000000
                ),
                PrendaEntity(
                    id = 2, nombre = "Camiseta básica", categoria = "Camiseta", color = "Blanco",
                    talla = "M", temporada = "Verano", fechaAlta = 1793180000000
                )
            ),
            onFavoritaClick = {},
            onPrendaClick = {}
        )
    }
}

// Vista previa del modo apaisado: 760 x 360 dp, como el mockup 06.
@Preview(showBackground = true, widthDp = 760, heightDp = 360)
@Composable
fun MiRopaApaisadoPreview() {
    LUMETheme {
        MiRopaScreen(
            prendas = listOf(
                PrendaEntity(
                    id = 1, nombre = "Cazadora vaquera", categoria = "Abrigo", color = "Azul",
                    talla = "M", temporada = "Todo el año", favorita = true, fechaAlta = 1794960000000
                )
            ),
            onFavoritaClick = {},
            onPrendaClick = {},
            apaisado = true
        )
    }
}
