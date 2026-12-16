# UD3 · E2 · Lista de reproducción

## Niveles completados
- [x] Nivel 1: barra de progreso que avanza mientras suena, salto al moverla con el dedo (`fromUser`) y tiempo en formato `0:12 / 0:20`.
- [x] Nivel 2: lista circular (`lista`) con botones Anterior y Siguiente, indicador `<2/3> Título` y paso automático a la siguiente pista al terminar.
- [x] Reto: pista dañada (`pista_rota`) avisada y saltada sin cerrar la app, disco girando solo mientras suena y pista/posición mantenidas al girar la pantalla.

## Captura
![Captura de la app](captura.png)
![Captura del logcat](logcat.png)

## ¿Qué pasa si onError devuelve false?
En `MediaPlayer.OnErrorListener`, devolver `false` indica que el error **no** ha sido gestionado por el escuchador. Como consecuencia, tras invocar a `onError`, Android llama también a `OnCompletionListener` (y si no se ha gestionado o el reproductor queda en estado de error, puede disparar el comportamiento por defecto o dejar el reproductor sin recuperar según el flujo de estados). Devolver `true` indica que el error ya se ha gestionado aquí y evita que se encadene `onCompletion` como si la pista hubiera terminado normalmente.