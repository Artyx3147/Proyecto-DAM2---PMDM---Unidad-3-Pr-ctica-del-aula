# E4 · Grabadora de notas de voz

Sesión 4 (15/12) · Carpeta `UD3/E4`[cite: 2, 14].

Aplicación de grabación de notas de voz con petición de permiso de micrófono en tiempo de ejecución, almacenamiento en formato `MPEG_4` + `AAC` (`.m4a`), reproducción con `MediaPlayer`, cronómetro, medidor de nivel, descarte de grabaciones cortas y detención al pasar a segundo plano[cite: 14, 15].

## Niveles completados

- **Nivel 1:** Permiso `RECORD_AUDIO` declarado en el manifiesto y solicitado al pulsar **Grabar** con `registerForActivityResult()`, mostrando explicación (`shouldShowRequestPermissionRationale()`) si se denegó antes y sin cerrar la app si se deniega[cite: 14].
- **Nivel 2:** Grabación en `nota_AAAAMMDD_HHMMSS.m4a` (`MPEG_4` y `AAC`) en `getExternalFilesDir(Environment.DIRECTORY_MUSIC)`, alternando el botón a **Parar**, mostrando nombre y tamaño en KB al parar y escuchando la última nota con `MediaPlayer`[cite: 14, 15].
- **Reto:** Cronómetro en marcha y `ProgressBar` con `getMaxAmplitude()` (`0` a `32767`) cada `100 ms`; grabaciones de menos de 1 segundo descartadas (`RuntimeException` en `stop()`, borrado de archivo y aviso) y grabación detenida al pasar a segundo plano (`onStop()`)[cite: 15].

## Ruta en Device Explorer

`View > Tool Windows > Device Explorer > /storage/emulated/0/Android/data/es.prometeo.pmdm.ud3.p4/files/Music/nota_20261217_162046.m4a`[cite: 15, 21]

## Captura

![Captura de E4](captura.png)[cite: 3]

## Fuentes oficiales

- [Android Developers · Solicitar permisos en tiempo de ejecución](https://developer.android.com/training/permissions/requesting)[cite: 15, 21]
- [Android Developers · MediaRecorder overview](https://developer.android.com/guide/topics/media/mediarecorder)[cite: 15]
- [Android Developers · Almacenamiento específico de la app](https://developer.android.com/training/data-storage/app-specific)[cite: 15, 21]
- [Android Developers · Formatos multimedia admitidos](https://developer.android.com/guide/topics/media/media-formats)[cite: 15]

## Importante

A la hora de ejecutar para comprobar que funciona la barra recomendable usar movil propio y no un emulador