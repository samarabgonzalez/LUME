package com.samara.lume.view

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.samara.lume.R
import com.samara.lume.ui.theme.LUMETheme
import com.samara.lume.util.OpcionesPrenda

/*
  PANTALLA NUEVA PRENDA (view)

  Formulario para "subir" una prenda al armario. Requisitos que cumple:
  1) Foto con el selector de fotos de Android (Photo Picker), FilterChip para
     la categoría, OutlinedTextField para cada texto, RadioButton para la
     temporada y Checkbox "Marcar como favorita".
  2) El contenido de los campos se guarda con rememberSaveable + mutableStateOf,
     así sobrevive al giro de pantalla.
  3) Validación dinámica: Guardar está deshabilitado si falta el nombre, la
     categoría, el color o la talla. La foto y la marca son opcionales.

  El formulario no guarda nada por sí mismo: al pulsar Guardar llama a
  onGuardar(...). LumeApp conecta esa función con el ViewModel.
*/
@Composable
fun NuevaPrendaScreen(
    modifier: Modifier = Modifier,
    // Función que me pasa quien me usa; la llamo al pulsar Guardar.
    // Recibe: nombre, categoría, color, talla, marca, temporada, fotoUri y favorita.
    onGuardar: (String, String, String, String, String, String, String?, Boolean) -> Unit
) {
    // ESTADO DE LOS CAMPOS
    // rememberSaveable: como remember, pero además sobrevive al giro de pantalla.
    // "by" + mutableStateOf: cuando la variable cambia, Compose redibuja la pantalla.
    var fotoUri by rememberSaveable { mutableStateOf<String?>(null) } // sin foto al principio
    var nombre by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf("") }   // "" = ninguna elegida
    var color by rememberSaveable { mutableStateOf("") }
    var talla by rememberSaveable { mutableStateOf("") }
    var marca by rememberSaveable { mutableStateOf("") }
    var temporada by rememberSaveable { mutableStateOf(OpcionesPrenda.TODO_ANIO) } // marcada por defecto
    var favorita by rememberSaveable { mutableStateOf(false) }

    // VALIDACIÓN: se recalcula en cada recomposición, es decir, cada vez que se escribe.
    val formularioValido = nombre.isNotBlank() && categoria.isNotBlank() &&
        color.isNotBlank() && talla.isNotBlank()

    // El Toast y el permiso de la foto necesitan el contexto de Android.
    val context = LocalContext.current
    // stringResource solo se puede usar en el cuerpo del composable, no en el onClick.
    val mensajeGuardada = stringResource(R.string.form_msg_guardada, nombre)

    // SELECTOR DE FOTOS
    // Prepara el "lanzador" de la pantalla de Android que elige una foto.
    // Cuando el usuario elige (o cancela), se ejecuta el bloque con el resultado.
    val selectorFoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        // uri es null si el usuario ha cancelado sin elegir nada.
        if (uri != null) {
            // Sin esto, el permiso para leer la foto caduca al cerrar la app
            // y al volver a abrirla Coil no podría dibujarla. Algunos selectores
            // no ofrecen permiso persistente: en ese caso se ignora el error.
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                // La foto se verá mientras el permiso temporal siga vivo.
            }
            fotoUri = uri.toString() // Room guarda texto: "content://..."
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp) // 12 dp entre campos
    ) {
        // RECUADRO DE LA FOTO: entero pulsable.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable {
                    // Abre el selector y le pido que enseñe solo imágenes.
                    // launch: abre la galería de Android.
                    selectorFoto.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (fotoUri == null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.AddAPhoto,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = stringResource(R.string.form_anadir_foto), color = MaterialTheme.colorScheme.primary)
                }
            } else {
                AsyncImage(
                    model = fotoUri,
                    contentDescription = stringResource(R.string.form_foto_elegida),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Pastilla "Cambiar foto" en la esquina de abajo a la derecha.
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.form_cambiar_foto),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text(text = stringResource(R.string.form_label_nombre)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // CATEGORÍA: los mismos chips que la lista, pero aquí eligen el dato.
        Text(
            text = stringResource(R.string.form_categoria),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(OpcionesPrenda.categorias) { opcion ->
                FilterChip(
                    selected = categoria == opcion,
                    onClick = { categoria = opcion },
                    leadingIcon = if (categoria == opcion) {
                        // ✓ solo en el chip elegido, como en el mockup.
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    label = { Text(text = opcion) }
                )
            }
        }

        // Color y Talla, uno al lado del otro y a partes iguales.
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = color,
                onValueChange = { color = it },
                label = { Text(text = stringResource(R.string.form_label_color)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = talla,
                onValueChange = { talla = it.uppercase() }, // "m" -> "M" mientras escribes
                label = { Text(text = stringResource(R.string.form_label_talla)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = marca,
            onValueChange = { marca = it },
            label = { Text(text = stringResource(R.string.form_label_marca)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // TEMPORADA: los tres RadioButton leen la MISMA variable,
        // por eso solo uno puede estar marcado.
        Text(
            text = stringResource(R.string.form_temporada),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column {
            OpcionesPrenda.temporadas.forEach { opcion ->
                // selectable en toda la fila: se marca al pulsar el círculo o el texto.
                Row(
                    modifier = Modifier.selectable(
                        selected = temporada == opcion,
                        onClick = { temporada = opcion },
                        role = Role.RadioButton
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = temporada == opcion, onClick = null)
                    Text(text = opcion)
                }
            }
        }

        // Fila con el checkbox y su texto, centrados en vertical.
        // toggleable en toda la fila: se marca al pulsar la casilla o el texto.
        Row(
            modifier = Modifier.toggleable(
                value = favorita,
                onValueChange = { favorita = it },
                role = Role.Checkbox
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = favorita,
                onCheckedChange = null
            )
            Text(text = stringResource(R.string.form_check_favorita))
        }

        Button(
            onClick = {
                // 1) Avisamos hacia arriba con los datos (LumeApp -> ViewModel -> Room).
                onGuardar(
                    nombre.trim(),
                    categoria,
                    color.trim(),
                    talla.trim(),
                    marca.trim(),
                    temporada,
                    fotoUri,
                    favorita
                )
                // 2) Mensaje breve de confirmación.
                Toast.makeText(context, mensajeGuardada, Toast.LENGTH_SHORT).show()
                // No hace falta limpiar los campos: LumeApp vuelve a la lista.
            },
            enabled = formularioValido, // validación dinámica
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.form_btn_guardar))
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// Vista previa. onGuardar es obligatorio: función vacía que ignora los 8 parámetros.
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun NuevaPrendaScreenPreview() {
    LUMETheme {
        NuevaPrendaScreen(onGuardar = { _, _, _, _, _, _, _, _ -> })
    }
}
