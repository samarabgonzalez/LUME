package com.samara.lume.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.samara.lume.R
import com.samara.lume.data.local.PrendaEntity
import com.samara.lume.data.remote.CIUDADES
import com.samara.lume.data.remote.Ciudad
import com.samara.lume.data.remote.TiempoActual
import com.samara.lume.ui.theme.LUMETheme
import com.samara.lume.ui.theme.TiempoFondo
import com.samara.lume.ui.theme.TiempoIcono
import com.samara.lume.ui.theme.TiempoTexto
import com.samara.lume.util.OpcionesPrenda
import com.samara.lume.viewmodel.HoyUiState
import kotlin.math.roundToInt

/*
  PANTALLA HOY (view)

  Junta las DOS fuentes de datos de la app:
  - el tiempo de la ciudad elegida, que llega de internet (HoyUiState), y
  - tus prendas, que llegan de Room, para sugerir las que encajan.

  Como la petición puede tardar o fallar, no recibe el tiempo directamente:
  recibe el ESTADO y dibuja una cosa distinta en cada caso.
  El título y el botón de refrescar están en la TopAppBar de LumeApp.
*/
@Composable
fun HoyScreen(
    uiState: HoyUiState,
    ciudad: Ciudad,
    prendas: List<PrendaEntity>,
    onCiudadClick: (Ciudad) -> Unit,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Los chips de ciudad se ven siempre, también mientras carga.
        FilaCiudades(seleccionada = ciudad, onCiudadClick = onCiudadClick)

        // when sobre la interfaz sellada: una rama por cada estado posible.
        when (uiState) {
            is HoyUiState.Cargando -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            is HoyUiState.Exito -> {
                ContenidoHoy(tiempo = uiState.tiempo, ciudad = ciudad, prendas = prendas)
            }

            is HoyUiState.Error -> {
                SinConexion(onReintentar = onReintentar)
            }
        }
    }
}

// Chips con las ciudades de CIUDADES. Marcada, la que dice el ViewModel.
@Composable
fun FilaCiudades(seleccionada: Ciudad, onCiudadClick: (Ciudad) -> Unit) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        items(CIUDADES) { ciudad ->
            FilterChip(
                selected = ciudad == seleccionada,
                onClick = { onCiudadClick(ciudad) },
                leadingIcon = if (ciudad == seleccionada) {
                    // ✓ solo en el chip elegido, como en el mockup.
                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                } else null,
                label = { Text(text = ciudad.nombre) }
            )
        }
    }
}

// Lo que se ve cuando el tiempo ha llegado bien.
@Composable
fun ContenidoHoy(tiempo: TiempoActual, ciudad: Ciudad, prendas: List<PrendaEntity>) {
    // Qué temporada toca y qué prendas tuyas encajan.
    val temporada = OpcionesPrenda.temporadaPara(tiempo.temperatura)
    // filter: me quedo solo con las prendas que sirven para el tiempo de hoy
    // (las de "Todo el año" valen siempre).
    val sugeridas = prendas.filter { prenda ->
        prenda.temporada == OpcionesPrenda.TODO_ANIO || prenda.temporada == temporada
    }
    val subtitulo = when (temporada) {
        OpcionesPrenda.INVIERNO -> stringResource(R.string.hoy_sub_invierno)
        OpcionesPrenda.VERANO -> stringResource(R.string.hoy_sub_verano)
        else -> stringResource(R.string.hoy_sub_entretiempo)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()), // en apaisado no cabe todo
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TarjetaTiempo(tiempo = tiempo, ciudad = ciudad)

        Column {
            Text(text = stringResource(R.string.hoy_sugerencias), style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (sugeridas.isEmpty()) {
            Text(
                text = stringResource(R.string.hoy_sin_sugerencias),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items = sugeridas, key = { prenda -> prenda.id }) { prenda ->
                    MiniPrenda(prenda)
                }
            }
        }

        AvisoOutfits()
    }
}

// Tarjeta amarilla con el tiempo.
@Composable
fun TarjetaTiempo(tiempo: TiempoActual, ciudad: Ciudad) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = TiempoFondo, contentColor = TiempoTexto)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = iconoDelTiempo(tiempo.codigo),
                contentDescription = null, // el texto de al lado ya lo dice
                tint = TiempoIcono,
                modifier = Modifier.size(64.dp)
            )
            Column {
                Text(
                    // roundToInt: 12.4 -> 12 (el texto pide un número entero)
                    text = stringResource(R.string.hoy_temperatura, tiempo.temperatura.roundToInt()),
                    style = MaterialTheme.typography.displaySmall
                )
                Text(text = stringResource(textoDelTiempo(tiempo.codigo)), style = MaterialTheme.typography.bodyLarge)
                Text(text = stringResource(R.string.hoy_fuente, ciudad.nombre), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

// Tarjeta pequeña: foto + nombre.
@Composable
fun MiniPrenda(prenda: PrendaEntity) {
    OutlinedCard(modifier = Modifier.width(100.dp)) {
        FotoPrenda( // la misma pieza de la lista y del detalle
            fotoUri = prenda.fotoUri,
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
        )
        Text(
            text = prenda.nombre,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 2, // nombres largos: como mucho dos líneas
            modifier = Modifier.padding(8.dp)
        )
    }
}

// Hueco para la siguiente versión de la app (apéndice C).
@Composable
fun AvisoOutfits() {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column {
                Text(text = stringResource(R.string.outfits_titulo), style = MaterialTheme.typography.titleSmall)
                Text(
                    text = stringResource(R.string.outfits_texto),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Código WMO -> id del texto en strings.xml. No es @Composable: solo elige.
@StringRes
fun textoDelTiempo(codigo: Int): Int = when (codigo) {
    0 -> R.string.tiempo_despejado
    1, 2 -> R.string.tiempo_poco_nuboso
    3 -> R.string.tiempo_nublado
    45, 48 -> R.string.tiempo_niebla
    in 51..67, in 80..82 -> R.string.tiempo_lluvia
    in 71..77, 85, 86 -> R.string.tiempo_nieve
    in 95..99 -> R.string.tiempo_tormenta
    else -> R.string.tiempo_variable
}

// Código WMO -> icono.
fun iconoDelTiempo(codigo: Int): ImageVector = when (codigo) {
    0, 1 -> Icons.Filled.WbSunny
    in 51..67, in 80..82 -> Icons.Filled.Umbrella
    in 71..77, 85, 86 -> Icons.Filled.AcUnit
    in 95..99 -> Icons.Filled.FlashOn
    else -> Icons.Filled.Cloud
}

@Preview(showBackground = true)
@Composable
fun HoyScreenPreview() {
    LUMETheme {
        HoyScreen(
            uiState = HoyUiState.Exito(TiempoActual(temperatura = 12.4, codigo = 3)),
            ciudad = CIUDADES.first(),
            prendas = listOf(
                PrendaEntity(
                    id = 1, nombre = "Jersey de punto", categoria = "Jersey", color = "Camel",
                    talla = "L", temporada = "Invierno", fechaAlta = 1794960000000
                )
            ),
            onCiudadClick = {},
            onReintentar = {}
        )
    }
}
