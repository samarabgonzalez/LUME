package com.samara.lume

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.samara.lume.ui.theme.LUMETheme
import com.samara.lume.viewmodel.PrendaViewModel
import com.samara.lume.viewmodel.PrendaViewModelFactory

/*
  PUNTO DE ENTRADA DE LA APP

  MainActivity es la única Activity. Su trabajo es:
  1) Recoger el repositorio de LumeApplication.
  2) Crear la factoría y pedir el ViewModel.
  3) Dibujar la interfaz dentro del tema.
*/
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Recupero la Application (registrada en el Manifest) y su repositorio.
        val app = application as LumeApplication
        val factory = PrendaViewModelFactory(app.repository)

        enableEdgeToEdge()
        setContent {
            LUMETheme {
                // viewModel() devuelve el ViewModel gestionado por Android.
                // Solo la primera vez lo crea, usando nuestra factoría.
                val prendaViewModel: PrendaViewModel = viewModel(factory = factory)

                // PRUEBA TEMPORAL (se sustituye en el paso 9)
                val prendas by prendaViewModel.listaPrendas.collectAsStateWithLifecycle()
                Text(
                    text = "Prendas en Room: ${prendas.size}",
                    modifier = Modifier.padding(48.dp)
                )
            }
        }
    }
}
