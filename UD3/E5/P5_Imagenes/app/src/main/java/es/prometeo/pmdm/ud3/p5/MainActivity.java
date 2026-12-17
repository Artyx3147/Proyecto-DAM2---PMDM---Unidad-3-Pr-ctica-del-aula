package es.prometeo.pmdm.ud3.p5;

import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

import es.prometeo.pmdm.ud3.p5.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "E5";

    private static final ColorMatrix SEPIA = new ColorMatrix(new float[]{
            0.393f, 0.769f, 0.189f, 0f, 0f,
            0.349f, 0.686f, 0.168f, 0f, 0f,
            0.272f, 0.534f, 0.131f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f});
    private static final ColorMatrix INVERTIR = new ColorMatrix(new float[]{
            -1f, 0f, 0f, 0f, 255f,
            0f, -1f, 0f, 0f, 255f,
            0f, 0f, -1f, 0f, 255f,
            0f, 0f, 0f, 1f, 0f});

    private ActivityMainBinding binding;
    private Bitmap original;
    private Bitmap baseAjustes;
    private Bitmap actual;

    private float brillo = 0f;
    private float contraste = 1f;
    private boolean gris = false;

    private final ActivityResultLauncher<PickVisualMediaRequest> elegirFoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) cargarDesdeUri(uri);
                else Log.d(TAG, "No se eligió ninguna foto");
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mostrarNueva(BitmapFactory.decodeResource(getResources(), R.drawable.paisaje));

        binding.btnElegir.setOnClickListener(v -> elegirFoto.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));

        binding.btnOriginal.setOnClickListener(v -> {
            brillo = 0f;
            contraste = 1f;
            gris = false;
            binding.seekBrillo.setProgress(100);
            binding.seekContraste.setProgress(50);
            binding.swGris.setChecked(false);
            actualizarTextosControles();
            baseAjustes = original;
            mostrar(original);
        });

        binding.swGris.setOnCheckedChangeListener((btn, checked) -> {
            gris = checked;
            aplicarBrilloContrasteGris();
        });

        binding.seekBrillo.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                brillo = progress - 100f;
                binding.txtBrillo.setText(getString(R.string.brillo_fmt, (int) brillo));
                if (fromUser) aplicarBrilloContrasteGris();
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        binding.seekContraste.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                contraste = 0.5f + (progress / 100f);
                binding.txtContraste.setText(String.format(Locale.getDefault(), "Contraste: %.1f", contraste));
                if (fromUser) aplicarBrilloContrasteGris();
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        binding.seekCalidad.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                binding.txtCalidad.setText(getString(R.string.calidad_fmt, getCalidad()));
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        binding.btnSepia.setOnClickListener(v -> mostrar(filtro(actual, SEPIA)));
        binding.btnInvertir.setOnClickListener(v -> mostrar(filtro(actual, INVERTIR)));
        binding.btnRotar.setOnClickListener(v -> {
            baseAjustes = rotar(baseAjustes, 90f);
            original = rotar(original, 90f);
            mostrar(rotar(actual, 90f));
        });
        binding.btnExportar.setOnClickListener(v -> exportar(actual));
        binding.btnGuardar.setOnClickListener(v -> guardarEnGaleria(actual));

        actualizarTextosControles();
    }

    private int getCalidad() {
        return 5 + binding.seekCalidad.getProgress();
    }

    private void actualizarTextosControles() {
        binding.txtBrillo.setText(getString(R.string.brillo_fmt, (int) brillo));
        binding.txtContraste.setText(String.format(Locale.getDefault(), "Contraste: %.1f", contraste));
        binding.txtCalidad.setText(getString(R.string.calidad_fmt, getCalidad()));
    }

    private void aplicarBrilloContrasteGris() {
        if (baseAjustes == null) return;
        float c = contraste;
        float b = brillo;
        float t = (1f - c) * 128f + b;
        ColorMatrix m = new ColorMatrix(new float[]{
                c, 0f, 0f, 0f, t,
                0f, c, 0f, 0f, t,
                0f, 0f, c, 0f, t,
                0f, 0f, 0f, 1f, 0f
        });
        if (gris) {
            ColorMatrix g = new ColorMatrix();
            g.setSaturation(0f);
            m.postConcat(g);
        }
        mostrar(filtro(baseAjustes, m));
    }

    private void cargarDesdeUri(Uri uri) {
        BitmapFactory.Options opciones = new BitmapFactory.Options();
        opciones.inJustDecodeBounds = true;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, opciones);
        } catch (IOException e) {
            Log.e(TAG, "No se pudo leer la foto", e);
            return;
        }
        Log.d(TAG, "Original: " + opciones.outWidth + "x" + opciones.outHeight + " " + opciones.outMimeType);

        opciones.inSampleSize = muestreo(opciones.outWidth, opciones.outHeight, 1080);
        Log.d(TAG, "inSampleSize=" + opciones.inSampleSize);
        opciones.inJustDecodeBounds = false;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            Bitmap bmp = BitmapFactory.decodeStream(in, null, opciones);
            if (bmp != null) mostrarNueva(bmp);
        } catch (IOException e) {
            Log.e(TAG, "No se pudo decodificar la foto", e);
        }
    }

    private static int muestreo(int ancho, int alto, int max) {
        int n = 1;
        while (Math.max(ancho, alto) / (n * 2) >= max) n *= 2;
        return n;
    }

    private static Bitmap filtro(Bitmap src, ColorMatrix matriz) {
        Bitmap salida = Bitmap.createBitmap(src.getWidth(), src.getHeight(), Bitmap.Config.ARGB_8888);
        Paint pincel = new Paint();
        pincel.setColorFilter(new ColorMatrixColorFilter(matriz));
        new Canvas(salida).drawBitmap(src, 0f, 0f, pincel);
        return salida;
    }

    private static Bitmap rotar(Bitmap src, float grados) {
        Matrix m = new Matrix();
        m.postRotate(grados);
        return Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), m, true);
    }

    @SuppressWarnings("deprecation")
    private void exportar(Bitmap bmp) {
        int calidad = getCalidad();
        Bitmap.CompressFormat webp = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? Bitmap.CompressFormat.WEBP_LOSSY : Bitmap.CompressFormat.WEBP;
        Bitmap.CompressFormat[] formatos = {Bitmap.CompressFormat.JPEG, Bitmap.CompressFormat.PNG, webp};
        String[] extensiones = {"jpg", "png", "webp"};
        int[] calidades = {calidad, 100, calidad};

        File carpeta = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        StringBuilder informe = new StringBuilder("Calidad " + calidad + " (" + bmp.getWidth() + "x" + bmp.getHeight() + "):\n");
        for (int i = 0; i < formatos.length; i++) {
            File archivo = new File(carpeta, "export." + extensiones[i]);
            long t0 = SystemClock.elapsedRealtime();
            try (FileOutputStream out = new FileOutputStream(archivo)) {
                bmp.compress(formatos[i], calidades[i], out);
            } catch (IOException e) {
                Log.e(TAG, "No se pudo exportar " + extensiones[i], e);
                continue;
            }
            long ms = SystemClock.elapsedRealtime() - t0;
            informe.append("· ").append(extensiones[i].toUpperCase()).append(": ")
                    .append(archivo.length() / 1024).append(" KB en ").append(ms).append(" ms\n");
        }
        binding.txtInfo.setText(informe.toString().trim());
        Log.d(TAG, informe.toString());
    }

    private void guardarEnGaleria(Bitmap bmp) {
        if (bmp == null) return;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            Toast.makeText(this, "Requiere Android 10 o superior", Toast.LENGTH_SHORT).show();
            return;
        }

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, "E5_" + System.currentTimeMillis() + ".jpg");
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/UD3");

        Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (uri == null) {
            Toast.makeText(this, "No se pudo crear el registro en galería", Toast.LENGTH_SHORT).show();
            return;
        }

        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out != null && bmp.compress(Bitmap.CompressFormat.JPEG, getCalidad(), out)) {
                Toast.makeText(this, "Guardada en Pictures/UD3", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Error al guardar la imagen", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            Log.e(TAG, "Error guardando en galería", e);
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarNueva(Bitmap bmp) {
        original = bmp;
        baseAjustes = bmp;
        mostrar(bmp);
    }

    private void mostrar(Bitmap bmp) {
        actual = bmp;
        binding.img.setImageBitmap(bmp);
        binding.txtInfo.setText(bmp.getWidth() + " x " + bmp.getHeight() + " px · " + (bmp.getByteCount() / 1024) + " KB en memoria");
    }
}