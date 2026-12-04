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
- RadioButton (una fila por opción) para la temporada.
- Color y Talla como texto libre; la fecha de alta se guarda automáticamente.
- Botón Eliminar con diálogo de confirmación en lugar de la papelera de la barra.
- Los chips de ciudad siguen visibles cuando no hay conexión.

## Capturas
Pendientes de añadir en `capturas/` (mockup frente a 2 AVD distintos).
