# RickAndMortyApp

Aplicación Android profesional desarrollada en Kotlin utilizando **Clean Architecture**, **Jetpack Compose** y un diseño multimódulo escalable para consumir la API pública de **Rick and Morty**.

---

## 🚀 API Pública Elegida
La aplicación consume la **[Rick and Morty API](https://rickandmortyapi.com/)**, un servicio REST público que proporciona información detallada sobre los personajes, ubicaciones y episodios de la serie.
- **Endpoints utilizados**:
  - `GET /api/character/?name={query}&page={page}`: Búsqueda de personajes con soporte de paginación por página y manejo de HTTP 404 como resultados vacíos.
  - `GET /api/character/{id}`: Obtención del detalle completo de un personaje.

---

## 🛠️ Cómo Ejecutar la App
1. **Clonar el repositorio**:
   ```bash
   git clone https://github.com/bruno-rodriguez-bromadeveloper/RickMortyApp.git
   ```
2. **Abrir en Android Studio** (Ladybug / Jellyfish o superior).
3. **Sincronizar Gradle**: Android Studio resolverá automáticamente el Version Catalog y las dependencias.
4. **Ejecutar**: Selecciona un emulador o dispositivo físico con **Android 10 (API 30) o superior** y pulsa **Run (`Shift + F10`)**.

---

## 🏛️ Decisiones Principales de Arquitectura y Diseño

### 1. Arquitectura Multimódulo y Clean Architecture
El proyecto está desacoplado en **5 módulos Gradle** con flujos de dependencia estrictos:
- **`:core`**: Constantes técnicas (`Constants`) y utilidades puras (`TimeProvider`, `CoroutineDispatcherProvider`, `Resource`).
- **`:domain`**: Kotlin puro sin dependencias de Android ni librerías externas. Contiene los modelos de dominio, la interfaz `CharacterRepository` y los casos de uso (`SearchCharactersUseCase`, `GetCharacterDetailUseCase`).
- **`:data`**: Implementación del repositorio (`CharacterRepositoryImpl`), DTOs, mappers, servicio Retrofit (`RickAndMortyApiService`), caché en memoria y el módulo Koin (`dataModule`).
- **`:presentation`**: Capa de UI implementada con **Jetpack Compose**, patrón **UDF / MVI** (`State`, `Event`, `Effect`), ViewModels con manejo de corrutinas y componentes visuales con **Coil** y esqueletos **Shimmer**.
- **`:app`**: Ensamblaje de la aplicación, inicialización de Koin en la clase `Application`, y grafo de navegación (`NavGraph` con Navigation Compose).

### 2. Caché en Memoria Thread-Safe (`Mutex` + `TTL`)
- La clase `CharacterCache` almacena los resultados de búsqueda en memoria.
- Está protegida por un **`Mutex`** de corrutinas para garantizar seguridad frente a concurrencia (*thread-safety*).
- Implementa un **TTL (Time-To-Live)** de 3 minutos apoyado en la interfaz `TimeProvider`, permitiendo tests unitarios deterministas.
- Sigue el patrón **Cache-Aside**: si existe caché válida para la página 1 de la query, se devuelve al instante sin llamadas de red; si expira o hay fallo, se realiza el *fallback* a red y se actualiza la caché. (Nota: Los códigos HTTP 404 devueltos por la API en búsquedas sin resultados se traducen de forma elegante como páginas vacías).

### 3. Cancelación de Tareas en Búsqueda
- Para evitar *race conditions* y resultados obsoletos al escribir rápidamente en la barra de búsqueda, `SearchViewModel` mantiene una referencia al trabajo activo (`searchJob`).
- Cada vez que el usuario modifica la consulta (`OnQueryChanged`), se invoca `searchJob?.cancel()`, cancelando de inmediato cualquier petición en curso.

### 4. Paginación (Scroll Infinito)
- La pantalla de búsqueda (`SearchScreen`) detecta de forma reactiva cuándo el usuario se aproxima al final de la `LazyColumn` mediante `rememberLazyListState()`.
- Al alcanzar el umbral inferior, emite el evento `OnLoadMore`, disparando la carga acumulativa de páginas adicionales (página 2, 3, etc.) con indicador de carga inferior (*paging loading*).

### 5. Stack de Testing Robusto
- Utiliza **JUnit 5 (Jupiter)** como motor de pruebas.
- Incorpora **MockK** para el aislamiento mediante *mocking* en Kotlin.
- Utiliza **Turbine** para testear las emisiones reactivas de los `StateFlow` en los ViewModels.
- Cobertura completa de tests unitarios pasando al 100% en todos los módulos.
