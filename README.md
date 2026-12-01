# Holocrón Galáctico

Aplicación Android desarrollada en **Kotlin**, **Jetpack Compose** y **MVVM** (sin base de datos local) para consultar información del universo de Star Wars a través de **SWAPI** (`https://swapi.dev/api/`).

## Pantallas y capturas

* **Inicio (`HomeScreen`)**: acceso rápido a las secciones de **Personajes** y **Películas**.
  ![Pantalla de inicio](screenshots/pantalla_home.png)
* **Personajes (`PersonajesScreen`)**: listado paginado de personajes con búsqueda por nombre y estados de carga, vacío, error y error de paginación.
  ![Pantalla de personajes](screenshots/pantalla_personajes.png)
* **Detalle de personaje (`DetalleScreen`)**: muestra atributos físicos y datos del personaje, consultando en paralelo su planeta natal y las películas en las que participa.
  ![Pantalla de detalle](screenshots/pantalla_detalle.png)
* **Películas (`PeliculasScreen`)**: listado de películas de la saga ordenado por número de episodio.
  ![Pantalla de películas](screenshots/pantalla_peliculas.png)

## Contrato de la API (SWAPI)

| Endpoint / Parámetro | Propósito en la app | Respuesta esperada |
|---|---|---|
| `GET people/?page={page}` | Obtener listado paginado de personajes | Objeto paginado (`count`, `next`, `previous`, `results`) con personajes |
| `GET people/?search={texto}` | Buscar personajes por nombre en la API | Objeto paginado con los personajes que coinciden con la consulta |
| `GET people/{id}/` | Obtener los datos detallados de un personaje por su ID | Objeto de personaje con `homeworld` (URL) y `films` (lista de URLs) |
| `GET planets/{id}/` | Consultar el planeta natal a partir del ID extraído de `homeworld` | Objeto de planeta con su `name` |
| `GET films/` | Obtener el catálogo de películas de Star Wars | Objeto paginado con `results` de películas (`episode_id`, `title`, `director`, `release_date`) |
| `GET films/{id}/` | Consultar una película específica a partir del ID extraído de cada URL en `films` | Objeto de película con su `title` y demás metadatos |

## Decisiones clave de funcionamiento

* **Extracción de IDs y valores desconocidos**: los identificadores numéricos se obtienen a partir de las URLs devueltas por SWAPI (`url.idDesdeUrl()`). Los campos numéricos inválidos o no disponibles se convierten de forma segura a `null` (`toIntOrNull()` / `aDoubleONull()`), y los valores como `"unknown"`, `"n/a"`, vacíos o nulos se muestran como `"Desconocido"` en la interfaz.
* **Paginación y búsqueda**: `PaginaPersonajes` determina `hayMas = next != null` para permitir cargar páginas adicionales conservando los personajes ya cargados; si falla una página extra, se conserva la lista actual y se muestra el error de paginación. La búsqueda consulta `people/?search=...` y muestra `EmptyView` cuando no hay resultados.
* **Manejo de 404 y errores de red**: los errores de conexión (`IOException`) y respuestas HTTP como `404` (`HttpException` con código `404`) se traducen a mensajes comprensibles para el usuario mediante `aMensajeUsuario()` sin provocar crashes.
* **Orden de películas**: las películas se ordenan ascendentemente por número de episodio (`sortedBy { it.episodio }`) en el repositorio.

## Evidencias adicionales de pruebas

Las evidencias de las pruebas de robustez (E1 a E5) se encuentran en `screenshots/` (`e1_sin_internet.png`, `e2_error_paginacion.png`, `e3_busqueda_vacia.png`, `e4_detalle_17.png` y `e5_rotacion.png`), y el detalle completo junto con el experimento secuencial vs. paralelo (E6) está documentado en `ANALISIS.md`.