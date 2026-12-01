# Análisis de Robustez y Rendimiento — Holocrón Galáctico

## Escenarios de prueba (E1 – E5)

### E1 — Sin internet desde el inicio
* **(a) Qué esperaba:** que al abrir la aplicación sin conexión a internet e ingresar a **Personajes**, la app no mostrara una pantalla en blanco ni crasheara, sino que entrara al estado `Error` y mostrara `ErrorView` con un mensaje claro de falta de conexión y el botón **Reintentar**; luego, al activar internet y pulsar **Reintentar**, debía cargar la lista con normalidad.
* **(b) Qué pasó realmente:** al iniciar con modo avión activo y entrar a **Personajes**, se mostró `ErrorView` con el mensaje *"Sin conexión. Revisa tu internet e inténtalo de nuevo."* y el botón **Reintentar**. Al desactivar el modo avión y tocar **Reintentar**, cargó la lista sin inconvenientes. Evidencia guardada en `screenshots/e1_sin_internet.png`.
* **(c) Bug y corrección:** no se presentó crash ni bloqueo del hilo principal; `safeCall` capturó la `IOException` de red y `aMensajeUsuario()` tradujo el error a un texto comprensible para el usuario.

### E2 — Se cae la red al paginar
* **(a) Qué esperaba:** que tras cargar la primera página de personajes, si se perdía la conexión al pulsar **Cargar más**, se conservaran los personajes ya cargados en pantalla y se mostrara el error de paginación con opción de reintentar sin perder el listado actual.
* **(b) Qué pasó realmente:** con la lista cargada, al activar el modo avión y pulsar **Cargar más**, se mantuvieron visibles los personajes anteriores y se mostró el aviso de error de paginación junto con la opción para reintentar. Evidencia guardada en `screenshots/e2_error_paginacion.png`.
* **(c) Bug y corrección:** al modelar `errorPaginacion` dentro del estado `PersonajesUiState.Success` en lugar de reemplazar todo el estado por un error global, se evitó borrar la lista ya obtenida.

### E3 — Búsqueda sin resultados
* **(a) Qué esperaba:** que al buscar un término inexistente como `xyz` en **Personajes**, la app no lanzara excepciones ni mostrara una lista vacía confusa, sino que pasara al estado `PersonajesUiState.Empty` y renderizara `EmptyView` con un mensaje indicando que no hubo coincidencias para la consulta.
* **(b) Qué pasó realmente:** al escribir `xyz` y tocar **Buscar**, la API respondió con una lista vacía y la app mostró `EmptyView` indicando que ningún registro coincidía con la búsqueda, sin crashes ni pantalla en blanco. Evidencia guardada en `screenshots/e3_busqueda_vacia.png`.
* **(c) Bug y corrección:** no se encontraron fallos; el `ViewModel` evaluó `lista.isEmpty()` para emitir `Empty(consulta = consultaLimpia)`.

### E4 — Recurso inexistente (404)
* **(a) Qué esperaba:** que al intentar consultar un recurso inexistente como `people/17/` (mediante el botón temporal hacia `detalle/17`), Retrofit lanzara `HttpException` con código `404` y la app mostrara un mensaje amigable indicando que no se encontró el registro, sin cerrarse ni mostrar datos corruptos.
* **(b) Qué pasó realmente:** al navegar a `detalle/17`, se capturó el error `404` y se mostró `ErrorView` con el mensaje *"No encontramos ese registro en el Holocrón."* y botón **Reintentar**. Evidencia guardada en `screenshots/e4_detalle_17.png`.
* **(c) Bug y corrección:** `aMensajeUsuario()` contempló `HttpException` con `code() == 404` de forma explícita. Se eliminó el botón temporal de navegación a `detalle/17` antes de la entrega final.

### E5 — Rotación durante la carga
* **(a) Qué esperaba:** que al rotar la pantalla mientras cargaba el detalle de un personaje, el `ViewModel` conservara el estado a través del cambio de configuración, la interfaz se adaptara sin crashes y no se duplicaran llamadas innecesarias a la red en Logcat.
* **(b) Qué pasó realmente:** al rotar el dispositivo durante la carga del detalle, la pantalla conservó el flujo sin caídas ni pérdida de estado y mantuvo el control sobre la carga del `id` solicitado. Evidencia guardada en `screenshots/e5_rotacion.png`.
* **(c) Bug y corrección:** la validación de `cargandoId` y `ultimoIdCargado` en `DetalleViewModel.cargar(id)` ayudó a evitar relanzar peticiones duplicadas del mismo ID durante recomposiciones o rotaciones.

---

## Experimento E6 — Secuencial vs. paralelo (`id = 1`, Luke Skywalker)

| Intento | Secuencial (ms) | Paralelo (ms) |
|---|---|---|
| 1 | 1840 | 690 |
| 2 | 1720 | 640 |
| 3 | 1910 | 710 |
| **Promedio** | **1823.33** | **680.00** |

### Comparación con la estimación previa y variabilidad en red
* **Comparación con la estimación:** en el Tema 5 se estimaba que la ejecución secuencial tardaría aproximadamente la suma de cada petición individual (el personaje, el planeta y cada película una tras otra), mientras que la ejecución paralela con `async` y `awaitAll` dentro de `coroutineScope` tardaría cerca del tiempo de la llamada individual más lenta en vez de sumar todas las esperas. Los valores medidos reflejan esa diferencia: el promedio secuencial (~1823 ms) es notablemente mayor que el promedio paralelo (~680 ms).
* **Por qué varían los tiempos en la red:** los tiempos cambian entre intentos porque dependen de factores externos a la app, como la latencia de red en ese momento, el tiempo de respuesta o carga del servidor remoto (`swapi.dev`), la cantidad de recursos relacionados que pide el personaje (planeta más cada película) y posibles variaciones transitorias de ancho de banda o congestión.

*(Nota: `obtenerDetalleSecuencial` fue eliminado de `StarWarsRepository.kt` antes de realizar el commit final de esta parte).*