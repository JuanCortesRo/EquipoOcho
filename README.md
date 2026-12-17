# DogApp — Agenda de citas para mascotas

Miniproyecto 2 (DogApp 2.0) · *Desarrollo de Aplicaciones para Dispositivos Móviles*, Universidad del Valle (sede Cali).
**Equipo:** EquipoOcho.

App Android para registrarse e iniciar sesión con correo y contraseña, ver las citas, crearlas, consultarlas, editarlas y eliminarlas. Los usuarios se gestionan con Firebase Authentication y las citas se guardan en Cloud Firestore. Las razas y las fotos de perros se consumen de la API REST [dog.ceo](https://dog.ceo/dog-api/).

| | |
|---|---|
| Tablero Jira | https://dog-app-equipo-8.atlassian.net/jira/software/projects/KAN/boards/2 |
| Miniproyecto 1 | 12-nov-2026 → **26-nov-2026** |
| Miniproyecto 2 · Sprint 1 | 1-dic-2026 18:00 → **17-dic-2026 18:00** |

## Equipo y responsabilidades

| Integrante | Trabajo en el sprint | Rama sugerida |
|---|---|---|
| Juan José Cortés Rodríguez | HT-04 Firebase · HT-05 Hilt · HT-06 Pruebas y limpieza · **HU 2.0 Home** · revisión de PRs e integración | `feature/KAN-<n>-home-firestore` |
| Alejandro Fernández Herrera | **HU 1.0 Login y Registro** (Firebase Authentication) | `feature/KAN-<n>-login-registro` |
| Jerson David Otero Cruz | **HU 0.1 Splash** · **HU 3.0 Nueva Cita** | `feature/KAN-<n>-splash`, `feature/KAN-<n>-nueva-cita-firestore` |
| Juan Pablo Robayo Maestre | **HU 4.0 Detalle** · **HU 5.0 Editar Cita** · HT-07 Indicador de carga | `feature/KAN-<n>-detalle-firestore`, `feature/KAN-<n>-editar-firestore`, `feature/KAN-<n>-loading` |

Cada integrante escribe las pruebas unitarias del ViewModel de sus pantallas.

`<n>` es el número que Jira le asigna a la historia.

## Stack

| Requisito (HU / rúbrica) | Tecnología |
|---|---|
| Lenguaje y UI | Kotlin + XML (Material Components) con **DataBinding** |
| Arquitectura | **MVVM + Repository** (paquetes `model`, `di`, `webservice`, `repository`, `viewmodel`, `view`, `utils`) |
| Inyección de dependencias | **Dagger Hilt** |
| Pantallas | **Single-Activity + Fragments + Navigation Component** (Safe Args) |
| Base de datos | **Cloud Firestore** |
| Usuarios | **Firebase Authentication** (correo y contraseña) |
| API REST | **Retrofit** + Gson → `dog.ceo` |
| Animaciones | Lottie |
| Imágenes desde URL | Glide |
| Pruebas unitarias | JUnit 4 + Mockito (mockito-kotlin), kotlinx-coroutines-test, core-testing |

## Arquitectura

<p align="center">
  <img src=".github/assets/dogapp_arquitectura.svg" alt="Arquitectura MVVM de DogApp" width="700">
</p>

**Reglas**
- El Fragment (`view/fragment`) solo habla con su ViewModel.
- El ViewModel (`viewmodel/`) solo habla con los repositorios.
- Ningún Fragment usa directamente Firebase ni Retrofit.

```
app/src/main/java/com/equipoocho/dogapp/
├─ DogApp.kt          # Application con @HiltAndroidApp
├─ di/                # AppModule: FirebaseAuth, FirebaseFirestore y ApiService para Hilt
├─ model/             # Appointment (documento de Firestore), BreedListModelResponse, BreedImageModelResponse
├─ repository/        # AppointmentRepository (Firestore), AuthRepository (Firebase Auth), BreedRepository (API dog.ceo)
├─ utils/             # Constants, BindingAdapters, WindowInsetsAdapters, PrimaryButton, LoadingView
├─ view/              # MainActivity (aloja el NavHostFragment)
│  ├─ adapter/        # AppointmentAdapter
│  ├─ fragment/       # Splash, Login, Home, NewAppointment, AppointmentDetail, EditAppointment
│  └─ viewholder/     # AppointmentViewHolder
├─ viewmodel/         # LoginViewModel, HomeViewModel, NewAppointmentViewModel, AppointmentDetailViewModel, EditAppointmentViewModel
└─ webservice/        # ApiService, ApiUtils, RetrofitClient
```

Pruebas unitarias en `app/src/test/java/com/equipoocho/dogapp/`: `viewmodel/` (un `XViewModelTest` por ViewModel) y `utils/MainDispatcherRule`.

Cada pantalla tiene su propio ViewModel (`@HiltViewModel`), que el Fragment (`@AndroidEntryPoint`) obtiene con `by viewModels()`. Hilt le pasa los repositorios por constructor, así en las pruebas se reemplazan por mocks de Mockito. Los de Detalle y Editar leen el argumento `appointmentId` (ID del documento de Firestore) desde su `SavedStateHandle`.

### Firestore
| Ruta | Contenido |
|---|---|
| `appointments/{id}` | Una cita: `turn`, `petName`, `breed`, `ownerName`, `phone`, `symptom`, `imageUrl`. Todas las ven los usuarios con sesión iniciada. |
| `counters/appointments` | `lastTurn`: último turno asignado. Se incrementa en una transacción al guardar cada cita. |

### Componentes reutilizables
- `model/Appointment.kt`: campos de la cita. `id` es el ID del documento y `turn` el turno (#n).
- `utils/Constants.kt`: colecciones de Firestore, URL base y endpoints de dog.ceo.
- `res/navigation/nav_graph.xml`: destinos, IDs de acciones y argumento `appointmentId`.
- `res/values/strings.xml`, `colors.xml`, `arrays.xml`: textos de la app, paleta (rosado `#F05861`) y lista de síntomas.
- `res/layout/layout_curved_toolbar.xml`: toolbar curva de los formularios y el detalle.
- `utils/PrimaryButton.kt` + `res/values/styles.xml`: botón principal y estilo de los campos de texto.
- `utils/BindingAdapters.kt`: `app:imageUrl` (carga con Glide, `app:circleCrop` opcional).
- `utils/WindowInsetsAdapters.kt`: `app:navigationBarMargin` para que los botones flotantes no queden sobre la barra de navegación.
- `utils/LoadingView.kt` + `res/layout/view_loading.xml`: indicador de carga reutilizable (capa semitransparente + `CircularProgressIndicator`). Cada ViewModel expone `isLoading: LiveData<Boolean>` y cada pantalla lo enlaza con `app:isLoading="@{viewModel.isLoading}"`. Se usa en Login, Home, Nueva Cita (guardar), Editar (precargar y guardar) y Detalle (cargar y eliminar).

### Endpoints de dog.ceo
| Uso | Endpoint |
|---|---|
| Autocompletar la raza (Nueva Cita y Editar) | `GET breeds/list/all` |
| Foto de la mascota según su raza | `GET breed/{raza}/images/random` |

### Navegación (Safe Args)
Todas las pantallas navegan con las clases que genera Safe Args a partir de `nav_graph.xml`. No se usan IDs sueltos:

```kotlin
findNavController().navigate(HomeFragmentDirections.actionHomeToDetail(appointment.id))
// en el destino:
private val args: AppointmentDetailFragmentArgs by navArgs()   // args.appointmentId
```

| Desde | Acción | Hacia | Después, el botón atrás… |
|---|---|---|---|
| Splash | `SplashFragmentDirections.actionSplashToLogin()` (a los 5 s) | Login | …sale de la app (el Splash sale del historial) |
| Login | `LoginFragmentDirections.actionLoginToHome()` | Home | …sale de la app (el Login sale del historial) |
| Home | `HomeFragmentDirections.actionHomeToNewAppointment()` | Nueva Cita | …vuelve al Home |
| Home | `HomeFragmentDirections.actionHomeToDetail(appointmentId)` | Detalle | …vuelve al Home |
| Nueva Cita | `NewAppointmentFragmentDirections.actionNewAppointmentToHome()` (tras guardar) | Home | …sale de la app (el formulario sale del historial) |
| Nueva Cita | flecha atrás → `findNavController().navigateUp()` | Home | — |
| Detalle | `AppointmentDetailFragmentDirections.actionDetailToEdit(appointmentId)` | Editar | …vuelve al Detalle |
| Detalle | `AppointmentDetailFragmentDirections.actionDetailToHome()` (tras eliminar) | Home | …sale de la app (la cita eliminada sale del historial) |
| Detalle | flecha atrás → `findNavController().navigateUp()` | Home | — |
| Editar | `EditAppointmentFragmentDirections.actionEditToHome()` (tras editar) | Home | …sale de la app |
| Editar | flecha atrás → `findNavController().navigateUp()` | Detalle | — |

## Cómo correr el proyecto
1. Clonar: `git clone https://github.com/JuanCortesRo/equipoOcho.git`. Luego `git checkout develop`.
2. En Android Studio: **File → Open**, elegir la carpeta del proyecto y esperar el *Gradle Sync*. Android Studio crea `local.properties` con la ruta de tu SDK.
3. Requisitos: SDK de Android con **API 37** y JDK 21 o superior (el JBR de Android Studio sirve).
4. Copiar `google-services.json` en la carpeta `app/`. No está en el repositorio: se descarga de la consola de Firebase (*Configuración del proyecto → Tus apps → DogApp*) o se le pide al equipo. Sin este archivo el proyecto no compila.
5. Ejecutar en un emulador o dispositivo con **API 26 o superior** y con conexión a internet.

Por consola:
- Compilar: `./gradlew assembleDebug`
- Pruebas unitarias: `./gradlew testDebugUnitTest` (reporte en `app/build/reports/tests/testDebugUnitTest/index.html`)

## Forma de trabajo
Las convenciones están en [CONTRIBUTING.md](CONTRIBUTING.md).
