# UD3 · E3 · Reproductor de vídeo

## Niveles completados
- [x] Nivel 1: un `PlayerView` que reproduce `video_prueba.mp4` de `res/raw` al abrir la app.
- [x] Nivel 2: lista con el vídeo local y el vídeo en red, botones Anterior/Siguiente y un `TextView` con el título y el estado en español.
- [x] Reto: subtítulos `subtitulos.vtt` en el vídeo local, mensaje de error según `error.errorCode` con botón Reintentar, y el vídeo continúa en el mismo punto al girar la pantalla.

## Captura
![Captura de la app](captura1.png)
![Captura del error en modo avión](captura2.png)
![Captura del logcat](logcat.png)

## Secuencia de estados vista en Logcat
`IDLE › BUFFERING › READY › ENDED` son los cuatro estados de `Player`.
En el logcat se ve `BUFFERING › READY` tres veces, una por cada carga de
vídeo (al abrir la app y al cambiar con los botones). Con el modo avión
activado, al pasar al vídeo en red salta `ERROR_CODE_IO_NETWORK_CONNECTION_FAILED`
y el reproductor vuelve a `IDLE`. Para reintentar hay que llamar otra vez a
`prepare()`, que es lo que hace el botón Reintentar.
El reproductor se crea en `onStart()` y se libera en `onStop()` con `release()`,
guardando antes el índice, la posición y si estaba reproduciendo.