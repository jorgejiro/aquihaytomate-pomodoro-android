# AGENTS.md — ¡Aquí hay tomate!

Instrucciones compartidas del repositorio. La app es un Pomodoro Android nativo: el widget
**1×1** es su diferencial y el temporizador debe ser fiable con la pantalla apagada, tras cerrar
la app desde recientes y tras reiniciar. Solo tema oscuro, sin cuentas, nube ni seguimiento.

## Antes de cambiar nada

- Revisar `git status` y el último commit para no pisar trabajo ajeno. Si el encargo contradice
  una regla del repo, aclarar el conflicto antes de cambiarla.
- Si se retoma el proyecto después de un tiempo, leer primero el [estado del proyecto](docs/estado-del-proyecto.md).
- Consultar el contexto que corresponda antes de editar. La [guía del proyecto](docs/guia-del-proyecto.md)
  conserva el detalle de producto, stack, arquitectura y roadmap.

| Área | Leer antes de editar |
|---|---|
| UI y widget | [Diseño](docs/design-spec.md), tema en `app/src/main/java/com/jjrapps/aquihaytomate/ui/theme/` y, para el widget, [ADR 001](docs/decisions/001-widget-con-remoteviews-y-chronometer.md). |
| Temporizador, servicio, alertas y notificaciones | [Motor del temporizador](docs/guia-del-proyecto.md#6-el-motor-del-temporizador-resumen-técnico) y [ADR 002](docs/decisions/002-motor-del-temporizador-hibrido.md). |
| Historial y estadísticas | [Base de datos y agregaciones](docs/guia-del-proyecto.md#5-base-de-datos-room). |
| Versiones y publicación | [Proceso de publicación](docs/release-process.md) (incluye los cinco lugares del changelog). |

## Convenciones de código

- **Idioma del código y comentarios técnicos**: inglés. Strings de UI: recursos i18n.
- **Package raíz**: `com.jjrapps.aquihaytomate`.
- **Nomenclatura Compose**: `TimerScreen.kt`, `TimerViewModel.kt`, `TimerUiState.kt`. Una pantalla = tres ficheros.
- **Estado de pantalla**: `sealed interface XxxUiState` con `Loading` / `Success(data)` / `Error(message)`. Eventos de una vez vía `Channel<XxxEvent>(Channel.BUFFERED).receiveAsFlow()`.
- **Screens**: `fun XxxScreen(vm: XxxViewModel = hiltViewModel())` con `collectAsStateWithLifecycle()`, más un `private fun XxxContent(state, callbacks)` stateless debajo.
- **Inyección**: constructor injection siempre. La **única excepción** permitida es donde el framework instancia la clase: `BroadcastReceiver` y `Service` con `@AndroidEntryPoint` + `@Inject lateinit var`.
- **Receivers**: siempre con el esqueleto `goAsync()` + `CoroutineScope(SupervisorJob() + Dispatchers.IO)` + `try / catch { Timber.e } / finally { pendingResult.finish() }`.
- **Lógica compartida entre entrypoints → función pura top-level** en `domain/usecase/` o `domain/render/`. Es lo que impide que la app, el widget, el servicio y el receiver diverjan. `TimerMath`, `SlotPlanner`, `AlertPolicy`, `TomatoGeometry` existen por esto.
- **Toda lógica que dependa del tiempo recibe `java.time.Clock` inyectado**, nunca `System.currentTimeMillis()` directo. Para eso está `ClockModule`.
- **No usar `LiveData`** ni `RxJava`. Solo Flow/StateFlow.
- **No usar XML para UI de la app.** Todo Compose. Excepciones: el splash con `androidx.core.splashscreen` y el **layout del widget**, que por diseño es RemoteViews.
- **Previews**: cada Composable público con al menos un `@Preview`. Como solo hay tema oscuro, basta `@Preview(showBackground = true, backgroundColor = 0xFF000000)`.

## Cambios y comprobaciones

- Poner el texto de UI en recursos en inglés base y añadir la traducción en `values-es/` en el
  mismo cambio. No incrustar texto en Composables; `StringsParityTest` comprueba la paridad.
- Al cambiar `versionCode` o `versionName`, actualizar los cinco lugares indicados en el proceso
  de publicación. Todo cambio de esquema de Room requiere incrementar su versión, una migración
  y su prueba.
- Justificar las nuevas dependencias y actualizar `gradle/libs.versions.toml`.
- Para cambios en la app, ejecutar `./gradlew lint test` con el JDK del proyecto. En macOS con
  Android Studio en la ubicación habitual:

  ```bash
  JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew lint test
  ```

- Al tocar notificaciones, servicio o alarmas, pasar la [checklist de resiliencia](docs/guia-del-proyecto.md#10-checklists-de-verificación-manual)
  en Android 12, 14 y 16. Al tocar el widget, usar la checklist de widget en Nova Launcher,
  Pixel Launcher y One UI. Indicar qué verificaciones quedaron pendientes si no se pudieron ejecutar.
- Documentar decisiones técnicas no triviales en `docs/decisions/NNN-titulo.md`: Contexto,
  Decisión, Alternativas descartadas y Consecuencias.
- Si se autoriza un commit, usar Conventional Commits en español y con scope (`fix(timer): …`).

## Límites del proyecto

- Mantener el stack de la guía salvo decisión justificada: Kotlin/Compose, Room para el historial
  y DataStore para ajustes y estado del temporizador. El widget usa RemoteViews con
  `Chronometer`, no Glance; las gráficas se dibujan con Compose Canvas, sin librerías de gráficos.
- **No declarar `USE_EXACT_ALARM`** ni `USE_FULL_SCREEN_INTENT`.
- **No declarar ningún otro `foregroundServiceType`** que no sea `specialUse`.
- **No repintar la notificación ni el widget cada segundo.** Para eso están `setUsesChronometer` y el `Chronometer` de RemoteViews.
- **No usar `VibrationEffect` con `repeat >= 0`.** Un patrón repetitivo cuyo `cancel()` se pierda al morir el proceso deja el móvil vibrando indefinidamente. Siempre waveform finito.
- **No poner el estado del temporizador en memoria** (un `StateFlow` del servicio, un singleton, un `object`). La verdad está en DataStore, punto.
- **No quitar el índice `UNIQUE(session_id, slot_index)`.**
- No usar WebView, Cordova, Capacitor, React Native, Flutter ni KMP. Esto es Android nativo en Compose.
- No escribir lógica de negocio en Composables ni en `Activity`. Va en `ViewModel` o en `UseCase`.
- No usar `runBlocking` fuera de tests.
- No subir secretos, claves de Play Console ni `keystore` al repo.
- No añadir analítica, crash reporting con telemetría ni SDKs de marketing.
- No añadir un tema claro «porque es lo normal». Es una decisión de producto tomada.
