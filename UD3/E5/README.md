# E5 · Editor de fotos

Sesión 5 (18/12) · Carpeta `UD3/E5`.

Editor de imágenes con selector del sistema (`PickVisualMedia`), carga reducida con `inSampleSize`, escala de grises, ajuste de brillo y contraste con `ColorMatrix`, rotación de 90° con `Matrix`, comparativa de formatos (`JPEG`, `PNG` y `WebP`) y guardado en `Pictures/UD3` mediante `MediaStore`.

## Niveles completados

- **Nivel 1:** Selector de fotos del sistema (`PickVisualMedia` con `ImageOnly.INSTANCE`), carga reducida en dos pasadas para mantener el lado mayor por debajo de `1080 px` (mostrando `inSampleSize` en Logcat) e interruptor de escala de grises.
- **Nivel 2:** Controles deslizantes (`SeekBar`) de brillo y contraste aplicando la matriz combinada junto con la escala de grises, además de rotación de 90° con `Matrix` y `postRotate(90f)`.
- **Reto:** Barra de calidad (`5`–`100`), botón **Comparar** con tamaño en KB y tiempo en ms de `JPEG`, `PNG` y `WebP`, y guardado en la galería (`Pictures/UD3`) usando `MediaStore` en Android 10 o superior.

## Comparativa de formatos (KB y ms)

| Formato | Tamaño (KB) | Tiempo (ms) | Notas de calidad |
| :--- | :---: | :---: | :--- |
| **JPEG** | _XX KB_ | _X ms_ | Con pérdida según calidad elegida |
| **PNG** | _XX KB_ | _X ms_ | Sin pérdida; ignora el parámetro de calidad |
| **WebP** | _XX KB_ | _X ms_ | Con pérdida (`WEBP_LOSSY` en Android 11+); menor peso a igual calidad |

## Preguntas del enunciado

- **¿Qué formato usarías para una galería de fotos y por qué?** **WebP** (o **JPEG** como alternativa compatible): **WebP** ofrece mejor compresión para fotografías manteniendo buena calidad visual con menor tamaño en KB, lo que ahorra espacio y ancho de banda.
- **¿Qué formato usarías para un icono con transparencia y por qué?** **PNG** (o **WebP**): **PNG** admite canal alfa (transparencia) sin pérdida de calidad en bordes ni zonas planas, evitando artefactos alrededor del icono.

## Captura

![Captura de E5](captura.png)

## Fuentes oficiales

- [Android Developers · Selector de fotos (Photo Picker)](https://developer.android.com/training/data-storage/shared/photopicker)
- [Android Developers · Cargar mapas de bits grandes de forma eficiente](https://developer.android.com/topic/performance/graphics/load-bitmap)
- [Android Developers · ColorMatrix (referencia)](https://developer.android.com/reference/android/graphics/ColorMatrix)
- [Android Developers · Bitmap.CompressFormat (referencia)](https://developer.android.com/reference/android/graphics/Bitmap.CompressFormat)
- [Android Developers · Acceder a archivos multimedia (MediaStore)](https://developer.android.com/training/data-storage/shared/media)[cite: 2, 3, 16, 17, 22]