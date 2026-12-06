package com.samara.lume.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.samara.lume.R
import com.samara.lume.data.local.PrendaEntity
import com.samara.lume.ui.theme.LUMETheme
import com.samara.lume.util.formatearFecha
import com.samara.lume.viewmodel.DetallePrendaViewModel
import com.samara.lume.viewmodel.DetalleUiState

/*
  PANTALLA DETALLE (view) · parte "Detalle" del patrón Maestro-Detalle

  Muestra la ficha completa de UNA prenda. Recibe solo el prendaId (lo que
  viajó por la ruta "detalle/{prendaId}") y el ViewModel que carga los datos.
  No recibe el navController: para eliminar avisa con onEliminar y es
  LumeApp quien borra y vuelve atrás.

  Flujo: la pantalla entra -> LaunchedEffect pide la carga -> el ViewModel lee
  Room en segundo plano -> el estado cambia (Cargando -> Exito/Error) -> la
  pantalla se recompone sola con el "when".
*/
@Composable
fun PantallaDetalleScreen(
    prendaId: Int,
    viewModel: DetallePrendaViewModel,
    onEliminar: (PrendaEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    // LaunchedEffect lanza una corrutina al ENTRAR en la composición. Solo se
    // relanza si cambia la clave (prendaId), no en cada recomposición.
    LaunchedEffect(prendaId) {
        viewModel.cargarDetallePrenda(prendaId)
    }

    // collectAsStateWithLifecycle: convierte el estado del ViewModel en estado de
    // Compose; cada vez que cambia, la pantalla se redibuja.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Estado local: ¿se ve el diálogo de confirmación?
    var mostrarDialogo by remember { mutableStateOf(false) }

    // when sobre la interfaz sellada: una rama por cada estado posible.
    when (val state = uiState) {
        is DetalleUiState.Cargando -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = stringResource(R.string.detalle_cargando))
                }
            }
        }

        // Smart cast: aquí "state" ya es Exito y puedo usar state.prenda.
        is DetalleUiState.Exito -> {
            FichaPrenda(
                prenda = state.prenda,
                onFavoritaClick = { viewModel.cambiarFavorita(state.prenda) },
                onEliminarClick = { mostrarDialogo = true },
                modifier = modifier
            )

            // Un diálogo en Compose se muestra con un simple if.
            if (mostrarDialogo) {
                AlertDialog(
                    onDismissRequest = { mostrarDialogo = false }, // tocar fuera lo cierra
                    title = { Text(text = stringResource(R.string.dialogo_titulo)) },
                    text = { Text(text = stringResource(R.string.dialogo_texto)) },
                    confirmButton = {
                        TextButton(onClick = {
                            mostrarDialogo = false
                            onEliminar(state.prenda) // LumeApp borra y vuelve a la lista
                        }) {
                            Text(text = stringResource(R.string.detalle_btn_eliminar))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { mostrarDialogo = false }) {
                            Text(text = stringResource(R.string.dialogo_cancelar))
                        }
                    }
                )
            }
        }

        is DetalleUiState.Error -> {
            Text(
                text = stringResource(state.mensajeRes),
                color = MaterialTheme.colorScheme.error,
                modifier = modifier.padding(16.dp)
            )
        }
    }
}

/*
  FICHA DE UNA PRENDA
  Separada de la pantalla para reutilizarla en el panel derecho del modo
  apaisado (paso 15). Allí no hay botón Eliminar: por eso onEliminarClick
  puede ser null.
*/
@Composable
fun FichaPrenda(
    prenda: PrendaEntity,
    onFavoritaClick: () -> Unit,
    modifier: Modifier = Modifier,
    onEliminarClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // La misma FotoPrenda de la lista, ahora a todo el ancho.
        FotoPrenda(
            fotoUri = prenda.fotoUri,
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = prenda.nombre, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(6.dp))
        Etiqueta(texto = prenda.categoria, destacada = true)
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                FilaDato(stringResource(R.string.detalle_color), prenda.color)
                HorizontalDivider()
                FilaDato(stringResource(R.string.detalle_talla), prenda.talla)
                HorizontalDivider()
                FilaDato(stringResource(R.string.detalle_marca), prenda.marca.ifBlank { "—" })
                HorizontalDivider()
                FilaDato(stringResource(R.string.detalle_temporada), prenda.temporada)
                HorizontalDivider()
                FilaDato(stringResource(R.string.detalle_alta), formatearFecha(prenda.fechaAlta))
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = prenda.favorita, onCheckedChange = { onFavoritaClick() })
            Text(text = stringResource(R.string.detalle_favorita))
        }

        if (onEliminarClick != null) {
            Spacer(modifier = Modifier.height(8.dp))
            // Botón rojo: acción peligrosa.
            OutlinedButton(
                onClick = onEliminarClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null) // el texto ya lo describe
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.detalle_btn_eliminar))
            }
        }
    }
}

// Una fila etiqueta | valor. Se repite 5 veces: por eso es un composable.
@Composable
fun FilaDato(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween // etiqueta a la izquierda, valor a la derecha
    ) {
        Text(text = etiqueta, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = valor, fontWeight = FontWeight.Medium)
    }
}

@Preview(showBackground = true)
@Composable
fun FichaPrendaPreview() {
    LUMETheme {
        FichaPrenda(
            prenda = PrendaEntity(
                id = 1, nombre = "Cazadora vaquera", categoria = "Abrigo", color = "Azul",
                talla = "M", temporada = "Todo el año", favorita = true, fechaAlta = 1794960000000
            ),
            onFavoritaClick = {},
            onEliminarClick = {}
        )
    }
}
