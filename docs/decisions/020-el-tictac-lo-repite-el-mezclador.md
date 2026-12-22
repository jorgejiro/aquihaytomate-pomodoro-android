# 020 · El tictac lo repite el mezclador de audio

**Fecha**: 2026-12-22 · **Estado**: aceptada

## Contexto

Un usuario pidió un tictac de reloj mientras corre el temporizador, con varios sonidos a elegir. Es un
sonido continuo de 25 minutos, con la pantalla apagada, en una app que no se despierta cada segundo.

## Decisión

**Un `AudioTrack` estático con un bucle de dos segundos, que arranca y para `PomodoroTimerService`.** El
ritmo lo marca el hardware de audio; el proceso solo interviene al empezar y al parar.

- **Desactivado por defecto.** Suena solo durante el enfoque: el descanso es descanso.
- **El bucle va contado, nunca es infinito**: cubre lo que queda del slot y se acaba solo.
- **Los sonidos se sintetizan en `TickSynth`**, sin ficheros. Cada bucle dura dos segundos exactos, con un
  golpe por segundo, y arranca en un segundo entero de la cuenta atrás.
- **`USAGE_MEDIA` y sin pedir foco de audio.** Sigue el volumen multimedia, sale por los auriculares y se
  mezcla con la música en vez de pausarla.
- **`TickPolicy` lo calla** en silencio, en vibración, en «solo vibración» y durante una llamada. Se
  reevalúa en caliente, igual que al cambiar el ajuste con el pomodoro en marcha.
- El servicio y la preescucha de Ajustes tienen cada uno su `TickPlayer`: cerrar el selector no puede
  parar el tictac del pomodoro. Con uno sonando no hay preescucha, porque el servicio ya cambia de sonido.

## Alternativas descartadas

- **`SoundPool` con un `delay` por segundo.** Despierta el proceso 1.500 veces por pomodoro y el ritmo
  tiembla con la carga del móvil.
- **`MediaPlayer` en bucle.** No garantiza una unión sin hueco, y en un tictac cualquier hueco se oye.
- **`USAGE_ALARM`, como la alerta.** Sonaría también por el altavoz con los auriculares puestos.

## Consecuencias

- Con el tictac activado la salida de audio no descansa, así que gasta más batería. Desactivado no cuesta
  nada.
- Sin servicio en primer plano no hay tictac: si Android rechaza su arranque, el slot termina a su hora
  pero en silencio hasta entonces.
- Android 17 silencia el audio en segundo plano sin un servicio en primer plano. Al subir a
  `targetSdk 37`, el servicio tendrá que haber arrancado además por una acción del usuario; tras un
  reinicio del móvil, el tictac no sonaría.
- Al desconectar los auriculares, el tictac pasa al altavoz.
