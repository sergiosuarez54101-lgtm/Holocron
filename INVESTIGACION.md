# Investigación Técnica — Holocrón Galáctico

## 1. Arquitectura MVVM y separación de responsabilidades en Android
La arquitectura MVVM organiza una aplicación Android separando la interfaz de usuario, la lógica de presentación y el acceso a datos. En este proyecto, la capa de UI (Composables) se encarga únicamente de observar un estado inmutable y notificar eventos del usuario, sin realizar peticiones de red ni manipular modelos crudos de respuesta. El `ViewModel` mantiene y transforma el estado de la pantalla mediante `StateFlow` y coordina las operaciones a través del repositorio, sobreviviendo a cambios de configuración como la rotación del dispositivo. Por su parte, la capa de datos (`StarWarsRepository`, mappers y `StarWarsApiService`) abstrae el origen remoto y convierte los DTOs de la API en modelos de dominio limpios para la interfaz. Separar estas responsabilidades facilita leer el código, aislar errores en cada capa y mantener la aplicación sin necesidad de base de datos local ni lógica de negocio dentro de los Composables.

* Fuentes oficiales:
    * Guía de arquitectura de apps en Android Developers: https://developer.android.com/topic/architecture
    * Documentación de `ViewModel` en Android Developers: https://developer.android.com/topic/libraries/architecture/viewmodel

## 2. Consumo de APIs REST con Retrofit y serialización JSON
Retrofit permite declarar clientes HTTP en Kotlin mediante interfaces con anotaciones como `@GET`, `@Path` y `@Query`, generando la implementación de red de forma limpia y tipada. En Holocrón Galáctico, `StarWarsApiService` define las rutas de SWAPI (`people/`, `planets/`, `films/`) y las funciones `suspend` que se ejecutan de manera asíncrona sin bloquear el hilo principal. Para transformar las respuestas JSON en objetos Kotlin se utiliza un convertidor como Gson junto con clases DTO que representan la estructura exacta del servicio, incluyendo `@SerializedName` cuando los nombres de campos en JSON usan *snake_case* y las propiedades en Kotlin siguen *camelCase*. Esta separación entre DTOs externos y modelos de dominio protege a la UI frente a cambios en el formato de la API y evita que valores nulos o atípicos rompan la presentación.

* Fuentes oficiales:
    * Documentación oficial de Retrofit: https://square.github.io/retrofit/
    * Documentación de Gson en GitHub: https://github.com/google/gson

## 3. Coroutines en Kotlin y ejecución paralela (`async` / `awaitAll`)
Las coroutines en Kotlin permiten escribir código asíncrono secuencial y legible sobre hilos gestionados de forma eficiente, evitando callbacks anidados y bloqueos de la interfaz. En un `ViewModel`, `viewModelScope` vincula el ciclo de vida de las coroutines al propio `ViewModel`, cancelando automáticamente el trabajo pendiente cuando este se destruye. Cuando se necesita consultar varios recursos independientes al cargar el detalle de un personaje (como su planeta natal y las películas en las que aparece), lanzar cada llamada con `async` dentro de un `coroutineScope` y esperar los resultados con `awaitAll` permite que las peticiones corran en paralelo en lugar de sumarse una tras otra. Además, `coroutineScope` garantiza estructuración concurrente: si alguna tarea falla o se cancela, se propaga correctamente sin dejar coroutines huérfanas, cuidando siempre de no capturar `CancellationException` como si fuera un error de red común.

* Fuentes oficiales:
    * Guía de coroutines en Kotlin (Android Developers): https://kotlinlang.org/docs/coroutines-overview.html
    * Coroutines en Android y `viewModelScope`: https://developer.android.com/topic/libraries/architecture/coroutines

## 4. Modelado de estados de UI con `sealed interface` y `StateFlow`
Representar el estado de una pantalla mediante una `sealed interface` (con variantes como `Loading`, `Success`, `Empty` y `Error`) hace que los distintos momentos de la interfaz sean explícitos y mutuamente excluyentes. Al usar `when` sobre una `sealed interface` en Compose, el compilador obliga a manejar todos los casos posibles, reduciendo estados inconsistentes como mostrar una lista vacía encima de un cargando o un error sin mensaje. El `ViewModel` conserva un `MutableStateFlow` privado para actualizar el estado de forma controlada y expone un `StateFlow` público de solo lectura para que la UI no modifique el estado directamente. En Compose, observar ese flujo con `collectAsStateWithLifecycle` conecta la recolección con el ciclo de vida de la pantalla y redibuja solo los Composables que dependen del estado actual.

* Fuentes oficiales:
    * Interfaces selladas en la documentación de Kotlin: https://kotlinlang.org/docs/interfaces.html#sealed-interfaces
    * `StateFlow` y flujos en Android Developers: https://developer.android.com/kotlin/flow/stateflow-and-sharedflow

## 5. Paginación, búsqueda y manejo de errores HTTP / de red
Al consumir APIs paginadas como SWAPI, la respuesta incluye la lista de resultados de la página actual y un campo `next` que indica si existen más páginas disponibles. Cargar páginas incrementales al pulsar un botón o avanzar en la lista permite traer datos bajo demanda, conservando los elementos ya cargados y mostrando indicadores o avisos específicos si falla una página adicional. En la búsqueda, enviar el texto ingresado mediante `@Query("search")` delega el filtrado al servidor y permite distinguir entre una consulta sin coincidencias (`Empty`) y un fallo técnico. Frente a errores, distinguir entre `IOException` (problemas de conexión o red) y `HttpException` (códigos de estado HTTP como `404` cuando un recurso no existe) permite traducir excepciones técnicas a mensajes claros para el usuario y ofrecer una acción de reintento segura.

* Fuentes oficiales:
    * Documentación de `HttpException` en Retrofit: https://square.github.io/retrofit/2.x/retrofit/retrofit2/HttpException.html
    * Documentación estándar de `IOException` en Java/Android: https://developer.android.com/reference/java/io/IOException

## 6. Navegación en Jetpack Compose y paso seguro de argumentos
En Jetpack Compose, `NavHost` junto con `NavController` organiza las rutas de la aplicación y gestiona la pila de navegación (*back stack*) de forma declarativa. Para abrir la pantalla de detalle de un personaje, es buena práctica pasar únicamente su identificador primitivo (`Int`) en la ruta (`detalle/{id}`) en lugar de serializar objetos completos o pasar entidades complejas por navegación. De este modo, `DetalleScreen` recibe el `id` tipado como `NavType.IntType` y solicita al `ViewModel` que cargue los datos actualizados desde el repositorio. Volver atrás con `popBackStack()` o mediante el botón superior desapila la pantalla actual de forma predecible, manteniendo cada destino desacoplado y facilitando el manejo del estado ante cambios de configuración o reentradas.

* Fuentes oficiales:
    * Navegación con Compose en Android Developers: https://developer.android.com/develop/ui/compose/navigation
    * Uso de argumentos en rutas de Compose Navigation: https://developer.android.com/develop/ui/compose/navigation#nav-with-args