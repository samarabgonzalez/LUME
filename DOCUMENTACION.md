# LUME · Documentación del proyecto y uso de IA

App Android (Kotlin + Jetpack Compose) para guardar mi armario con fotos y
recibir sugerencias de ropa según el tiempo.

## 1. Cómo y para qué he usado la IA

| Fase | Quién | Qué se hizo |
| Diseño y guía | IA (Claude)| Guía paso a paso de 15 pasos con el diseño de las 6 pantallas (mockup). |
| Pasos 1–15 | Yo siguiendo la guía | Room + KSP, `PrendaEntity`, `PrendaDao`, `AppDatabase`, `PrendaRepository`.
Application, ViewModels, tema, navegación, pantallas, Retrofit, sin conexión y apaisado. |
| Revisión | IA | Corregir fallos de la guía (ver sección 4) |


| GITHUB |
Un commit por paso, con el mismo orden que la guía (ver el historial de GitHub).

## 2. Arquitectura (MVVM)

```
Entity -> DAO -> AppDatabase (Room) -> Repository -> ViewModel -> Pantalla (Compose)
```

- **Vista (`view/`)**: solo dibuja. Recibe datos y lambdas; no sabe de Room ni navega.
- **ViewModel (`viewmodel/`)**: guarda el estado y la lógica. Sobrevive al giro de pantalla.
- **Repositorio (`data/repository/`)**: único punto de acceso a los datos (Room o internet).
- **Datos (`data/local`, `data/remote`)**: Room para las prendas, Retrofit para el tiempo.
- **`LumeApplication`**: crea la base de datos y los repositorios una sola vez (`by lazy`).
- **Factory**: cada ViewModel recibe su repositorio por constructor y Android no sabe
  crearlo solo; la Factory le explica cómo (inyección de dependencias a mano, sin Hilt).

## 3. Qué se hizo en cada paso y por qué

| Paso | Qué | Por qué / idea clave |
|---|---|---|
| 1 | Room y KSP en Gradle | KSP lee las anotaciones y genera el código de Room al compilar. |
| 2 | `PrendaEntity` | Una fila de la tabla. La foto no se guarda: solo su dirección (`fotoUri`, texto). |
| 3 | `PrendaDao` | Operaciones sobre la tabla; `Flow` para que la lista se actualice sola. |
| 4 | `AppDatabase` | Singleton con `@Volatile` + `synchronized` para no crear dos bases de datos. |
| 5 | `PrendaRepository` | Intermediario entre el DAO y el ViewModel. |
| 6 | `LumeApplication` | Se crea antes que cualquier pantalla y no se recrea al girar. Registrada en el Manifest. |
| 7 | `PrendaViewModel` + Factory | `stateIn(WhileSubscribed(5000))` convierte el `Flow` en `StateFlow` observable. |
| 8 | Colores y tema | Paleta terracota; `dynamicColor = false` para que Android 12+ no ignore mis colores. |
| 9 | `Ruta` y navegación | `sealed class` con path, texto e icono; `NavHost`, barra inferior y flecha atrás. |
| 10 | Mi ropa | `LazyColumn`, `FilterChip` para filtrar, estado vacío y FAB. Pulsar el corazón llama a `cambiarFavorita`. |
| 11 | Nueva prenda | Photo Picker (sin pedir permisos), Coil para dibujar la foto, `rememberSaveable` para no perder lo escrito al girar, validación del botón Guardar. |
| 12 | Detalle | Su propio ViewModel con `DetalleUiState` (Cargando / Exito / Error), `obtenerPorId` en el DAO y diálogo de confirmación al eliminar. |
| 13 | Hoy | Retrofit + Gson contra Open-Meteo (sin clave). Con la temperatura se filtran las prendas por temporada. |
| 14 | Sin conexión | No es otra ruta: es la pantalla Hoy cuando el estado es `Error`. Snackbar con Reintentar. |
| 15 | Apaisado | `LocalConfiguration` detecta la orientación: `NavigationRail` y lista + ficha a la vez. |

## 4. Errores de la guía que se corrigieron

La guía traía condiciones invertidas que habrían roto la app:
- Selector de foto: guardaba la foto cuando `uri == null` (debe ser `!= null`).
- `FotoPrenda`: dibujaba la imagen cuando no había foto.
- Detalle: marcaba "Exito" cuando la prenda era `null`, y el botón Eliminar salía cuando no había acción.
- `temporadaPara`: `temperatura == 22` en vez de `> 22`.
- `takePersistableUriPermission` se envolvió en `try/catch` por si el selector no da permiso persistente.
- Los mensajes de error de los ViewModels se pasaron a `strings.xml`.

## 5. Flujo de un dato (ejemplo: pulsar el corazón)

1. La tarjeta llama a `onFavoritaClick(prenda)`.
2. `LumeApp` llama a `viewModel.cambiarFavorita(prenda)`.
3. El ViewModel hace `repository.actualizar(prenda.copy(favorita = !favorita))` dentro de `viewModelScope.launch`.
4. El DAO ejecuta el `@Update` en Room.
5. Room emite la lista nueva por el `Flow` de `obtenerTodas()`.
6. `stateIn` actualiza `listaPrendas` y `collectAsStateWithLifecycle` la lee.
7. Compose redibuja y el corazón sale relleno.


## 6. Pruebas realizadas
Probado en dos emuladores (Pixel 9 y móvil pequeño 720x1280), sin cierres inesperados:
alta de prenda con foto (Photo Picker), favoritos, filtro por categoría, detalle,
eliminar con diálogo, pestaña Hoy con datos reales de Open-Meteo, estado "Sin conexión"
con modo avión y modo apaisado con NavigationRail y lista + ficha.

Mejoras detectadas al probar: la fila entera del RadioButton y del Checkbox es pulsable
y el resumen usa plurales ("1 prenda" / "2 prendas").

## 7. Diferencias con el mockup
- El chip seleccionado no lleva ✓ (solo cambia de color); se podría añadir con `leadingIcon`.
- La temporada usa un `RadioButton` por fila en lugar de una sola fila.
- Color y Talla son texto libre; la fecha de alta se guarda automáticamente.
- El botón Eliminar lleva diálogo de confirmación y está en el detalle.
- Los chips de ciudad se ven también sin conexión.
- En apaisado se reutiliza la ficha del detalle sin botón Eliminar.

## 8. Mejoras añadidas tras las pruebas
- Fila completa pulsable en `RadioButton` y `Checkbox` (`selectable` / `toggleable`).
- Plurales en el resumen del armario (`<plurals>` en `strings.xml`).
- Mensajes de error de los ViewModels en `strings.xml`, resueltos en la pantalla con `stringResource`.
- Comentarios explicativos en el código.
