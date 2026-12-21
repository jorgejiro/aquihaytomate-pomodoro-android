# 019 · «Nuevo ciclo» ocupa el hueco de Reiniciar

**Fecha**: 2026-12-21 · **Estado**: aceptada

## Contexto

`REINICIAR` devuelve el slot a su inicio y conserva la posición del ciclo, a propósito. El ciclo solo
volvía a `1/4` al cambiar de día (ADR 015). Un usuario pidió poder empezar de cero el mismo día, tras una
interrupción, sin saltar intervalos a mano.

## Decisión

**Con el temporizador parado y un ciclo empezado, el hueco de `REINICIAR` ofrece `NUEVO CICLO`.** Deja un
enfoque parado en `1/4` y cierra la tanda, igual que la barrida del cambio de día: las dos usan
`TimerTransitions.freshCycle`.

- Se ofrece en `IDLE` si hay pomodoros completados en el ciclo o si lo que espera es un descanso
  (`TimerState.canRestartCycle`). Con el temporizador en marcha, pausado o sonando no hace nada.
- Desde un slot en marcha son dos toques en el mismo sitio. El primero, `REINICIAR`, ya registra el
  parcial si llegó al minuto, así que el histórico no pierde nada.
- No pide confirmación: solo se pierde la posición en el ciclo. A cambio, el ViewModel ignora el toque
  durante los 600 ms siguientes a `REINICIAR`, para que un doble toque no se lleve también el ciclo.

## Alternativas descartadas

- **Un cuarto botón permanente.** Un solo toque, pero carga la pantalla y pone una acción más drástica al
  lado de las habituales.
- **Un icono junto a los puntos del ciclo.** Mete una acción en la línea de estado, que solo contiene
  lecturas, y es fácil de tocar sin querer.
- **Pulsación larga en `REINICIAR`.** Nadie la descubriría.
- **Que `REINICIAR` borre también el ciclo.** Cambia lo que ya hacen la pantalla, la notificación y el
  doble toque del widget, y repetir un pomodoro no es abandonar el ciclo.

## Consecuencias

- El widget y la notificación conservan sus acciones: `NUEVO CICLO` solo está en la pantalla.
- Al cerrar la tanda, la notificación del temporizador parado se retira.
