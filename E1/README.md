# UD3 · E1 · Botonera de sonidos

## Niveles completados
- [x] Nivel 1: tres botones de 80 dp que hacen sonar tres efectos con un único SoundPool y se solapan.
- [x] Nivel 2: botón Play/Pausa de `pista2.mp3` con MediaPlayer en bucle y SeekBar de volumen (0–100) con porcentaje.
- [x] Reto: velocidad de los sonidos e interruptor de silencio

## Captura
![Captura de la app](captura.png)
![Captura del logcat](logcat.png)

## ¿Qué hace setMaxStreams()?
`setMaxStreams()` indica cuántos sonidos puede reproducir a la vez un mismo
SoundPool. En la app es de 4, así que se pueden pulsar muy seguido los botones
y hasta 4 efectos suenan a la vez, solapándose. Si se supera ese número, el
SoundPool corta uno de los que ya suenan para dejar sitio al nuevo.
Con un valor de 1, cada pulsación cortaría el sonido
anterior y no habría solapamiento.