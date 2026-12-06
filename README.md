# LUME

App Android para tener mi armario en el móvil: registro mis prendas con foto
y la app me sugiere qué ponerme según el tiempo. Actividad UT2 · PGL · 2º DAM.

## Alcance (MVP)
- Mi ropa: lista de prendas con foto, resumen y filtro por categoría.
- Alta de prenda con foto de la galería (Photo Picker), detalle y borrado.
- Marcar una prenda como favorita (corazón en la lista, Checkbox en el detalle).
- Hoy: tiempo actual de la ciudad elegida desde la API de Open-Meteo
  (Retrofit + Gson) y prendas de mi armario que encajan con esa temperatura.
- Estado "Sin conexión" con botón Reintentar y Snackbar.
- Modo apaisado: NavigationRail y lista + detalle a la vez.

Fuera de alcance (siguiente versión): crear y guardar outfits combinando
prendas, editar prendas y hacer la foto con la cámara.

## Arquitectura
MVVM sin Hilt, Koin ni Firebase:

Entity => DAO => AppDatabase (Room 2.8.5) => Repository => ViewModel => UI (Compose)

- `LumeApplication` crea la base de datos y los repositorios con `by lazy`.
- Cada ViewModel tiene su Factory propia (`PrendaViewModel`,
  `DetallePrendaViewModel` y `HoyViewModel`).
- Ningún Composable accede al DAO: las pantallas reciben datos y lambdas.
- Las fotos se guardan como URI (texto) en Room y se dibujan con Coil.
- Todos los textos de la interfaz están en `strings.xml`.

## Navegación
`sealed class Ruta` (path, labelRes, icon): `ropa`, `nueva`,
`detalle/{prendaId}` (argumento Int) y `hoy`.
NavigationBar con 2 destinos; NavigationRail en apaisado.

## Estructura (`com.samara.lume`)
```
data/local       PrendaEntity, PrendaDao, AppDatabase (Room)
data/remote      Ciudad, RespuestaTiempo, OpenMeteoApi, RetrofitClient
data/repository  PrendaRepository, TiempoRepository
navigation       Ruta
util             OpcionesPrenda, Formato
view             MiRopaScreen, NuevaPrendaScreen, DetalleScreen, HoyScreen, SinConexion, Componentes
viewmodel        PrendaViewModel, DetallePrendaViewModel, HoyViewModel (+ Factory y UiState)
```

## Diferencias respecto al mockup
- Chip de filtro seleccionado: en el mockup lleva un ✓; en la app solo cambia de color
  (el `FilterChip` de Material 3 no pone el ✓ por sí solo; se podría añadir con `leadingIcon`).
- Temporada con `RadioButton` y una fila por opción (en el mockup van en una sola fila): en móviles
  pequeños no caben, y cada opción ocupa 48 dp para que sea fácil de pulsar.
- Color y Talla son texto libre y la fecha de alta se guarda automáticamente (el mockup no tiene campo de fecha).
- Botón Eliminar con diálogo de confirmación en el detalle, en lugar de la papelera de la barra.
- Los chips de ciudad siguen visibles cuando no hay conexión (en el mockup 05 no salen).
- Modo apaisado: se mantiene la barra superior de siempre y la ficha del detalle se reutiliza
  tal cual, sin botón Eliminar (se elimina desde el Detalle en vertical).
- La barra de estado y el marco del móvil son los del emulador, no los del mockup.

## Mejoras añadidas al probar la app
- La fila entera del `RadioButton` y del `Checkbox` es pulsable (antes solo lo era el círculo).
- El resumen usa plurales ("1 prenda" / "2 prendas", "1 favorita" / "2 favoritas").
- Los mensajes de error de los ViewModels están en `strings.xml`.

## Capturas: mockup UT1 frente a la app real

Probada en dos emuladores: **AVD 1** Pixel 9 (1080x2424) y **AVD 2** móvil pequeño (720x1280).

| Pantalla | Mockup UT1 | AVD 1 | AVD 2 |
|---|---|---|---|
| Mi ropa | ![](capturas/mock_01.png) | ![](capturas/avd1_01.png) | ![](capturas/avd2_01.png) |
| Nueva prenda | ![](capturas/mock_02.png) | ![](capturas/avd1_02.png) | ![](capturas/avd2_02.png) |
| Detalle | ![](capturas/mock_03.png) | ![](capturas/avd1_03.png) | ![](capturas/avd2_03.png) |
| Hoy | ![](capturas/mock_04.png) | ![](capturas/avd1_04.png) | ![](capturas/avd2_04.png) |
| Sin conexión | ![](capturas/mock_05.png) | ![](capturas/avd1_05.png) | ![](capturas/avd2_05.png) |
| Apaisado | ![](capturas/mock_06.png) | ![](capturas/avd1_06.png) | ![](capturas/avd2_06.png) |

## Uso de IA
Herramienta: Claude. El detalle completo, paso a paso, está en DOCUMENTACION.md
