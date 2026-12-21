# Publicación en F-Droid

F-Droid no admite subir APK: compila la app desde este repositorio con una **receta** que vive en
[`fdroiddata`](https://gitlab.com/fdroid/fdroiddata), y la firma con su propia clave. Publicar es
abrir un merge request allí con la receta.

| Pieza | Dónde |
|---|---|
| Receta, validada con `fdroid lint` y en el formato de `fdroid rewritemeta` | [`com.jjrapps.aquihaytomate.yml`](com.jjrapps.aquihaytomate.yml) |
| Ficha: título, descripciones, changelog, icono, gráfico y capturas | `fastlane/metadata/android/{en-US,es-ES}/` — F-Droid la lee del repositorio |

## Enviar la app

1. Crear una cuenta en [GitLab](https://gitlab.com/users/sign_up), si no la hay.
2. Hacer fork de [`fdroid/fdroiddata`](https://gitlab.com/fdroid/fdroiddata).
3. En el fork, crear una rama `com.jjrapps.aquihaytomate` y añadir la receta como
   `metadata/com.jjrapps.aquihaytomate.yml`. Se puede hacer desde la web de GitLab, sin clonar: el
   repo pesa varios GB.
4. Commit: `New app: ¡Aquí hay tomate!`.
5. Abrir el merge request contra `fdroid/fdroiddata:master` y rellenar la checklist de la plantilla.
   La CI del merge request compila la app: si falla, el log dice por qué.
6. Contestar a los revisores. La revisión la hacen voluntarios y puede tardar semanas.

## Lo que hay que saber

- **La firma es la de F-Droid, no la tuya.** Quien instala desde Play no puede actualizar desde
  F-Droid, ni al revés, sin desinstalar antes. Para firmar con la clave propia hacen falta builds
  reproducibles, y es un trabajo aparte.
- **La receta de la 1.4.0 apunta a un commit, no al tag `v1.4.0`.** El tag es anterior a quitar dos
  cosas que F-Droid rechaza: el bloque de dependencias cifrado para Google (`dependenciesInfo`) y el
  plugin foojay. La app es la misma: solo cambia la configuración del build.
- **Ese commit tiene que contener ya `fastlane/`.** F-Droid lee la ficha del mismo commit que compila.
  La primera receta apuntaba a `28598aa`, el del plugin foojay, que es anterior a la ficha, y el
  revisor contestó «Fastlane/Triple-T is not found». Ahora apunta a `cfac7a2`, que solo añade
  `fastlane/` sobre `28598aa`.
- **Las versiones siguientes se publican solas.** Con `UpdateCheckMode: Tags` y
  `AutoUpdateMode: Version`, F-Droid detecta cada tag `vX.Y.Z` nuevo, lee `versionCode` y
  `versionName` de `app/build.gradle.kts` y añade el build. Basta con seguir etiquetando las releases.
- **El changelog de cada versión** va en `fastlane/metadata/android/<idioma>/changelogs/<versionCode>.txt`,
  con un máximo de 500 caracteres. Sirve el mismo texto que las notas de Play. Ver docs/guia-del-proyecto.md §2.7.
- **La ficha de fastlane es una copia de la de Play.** Si cambian los textos de
  `docs/play-store-publication-texts.md` o `docs/play-release-notes.md`, o las capturas de
  `docs/store-assets/`, hay que volver a copiarlos aquí.
- **Nada en el build puede descargar herramientas por su cuenta.** El escáner de F-Droid rechaza el
  plugin `foojay-resolver` y borra `gradle-daemon-jvm.properties` antes de compilar. Su servidor
  (Debian trixie) ya trae JDK 21, así que no hace falta pedirlo.
