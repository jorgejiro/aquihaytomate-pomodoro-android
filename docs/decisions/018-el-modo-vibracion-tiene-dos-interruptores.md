# 018 — El modo vibración tiene dos interruptores

## Contexto

Se pidió poder silenciar los sonidos de fin de fase y dejar solo la vibración, de dos maneras: desde
el temporizador, para la sesión en curso («hasta que mates la app y arranques de nuevo»), y desde
Ajustes, de forma permanente hasta apagarlo allí.

## Decisión

- Dos booleanos en `TimerSettings`, persistidos en DataStore: `vibrationOnly` (Ajustes) y
  `vibrationOnlySession` (temporizador). El modo está activo si cualquiera de los dos lo está.
- `CompleteSlotUseCase` pide a `AlertPlayer` el sonido `alertSoundToPlay()` —`SILENT` en modo
  vibración— y `alertVibrationSeconds`, que cae a los 5 s por defecto si la vibración está en 0: en
  este modo la vibración es todo el aviso.
- El de sesión se borra en `MainActivity.onCreate` cuando `savedInstanceState == null`, es decir, en
  un arranque desde cero. Rotar, cambiar de idioma o volver a una app cuyo proceso mató Android lo
  conservan.
- Si está activo desde Ajustes, el botón del temporizador lo muestra encendido y no lo apaga.

## Alternativas descartadas

- **Flag de sesión en memoria** (singleton del proceso). Android mata el proceso en segundo plano sin
  que el usuario cierre nada, y la alarma de respaldo lo resucita para cerrar el slot: el aviso habría
  sonado aunque el usuario hubiera pedido silencio. Además, AGENTS.md prohíbe estado en memoria para
  lo que deben ver el servicio y los receivers.
- **Borrarlo en `Application.onCreate`**: por la misma razón, un proceso arrancado por la alarma no es
  el usuario abriendo la app.

## Consecuencias

- Salir con el botón Atrás y volver a abrir también cuenta como arranque desde cero y apaga el modo de
  sesión. Es coherente con «cerrar la app».
- El aviso respeta igualmente el modo silencio y No molestar del sistema (`AlertPolicy`).
