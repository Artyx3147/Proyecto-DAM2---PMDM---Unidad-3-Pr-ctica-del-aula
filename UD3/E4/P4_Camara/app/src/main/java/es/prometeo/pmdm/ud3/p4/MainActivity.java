package es.prometeo.pmdm.ud3.p4;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import es.prometeo.pmdm.ud3.p4.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "E4";

    private ActivityMainBinding binding;
    private MediaRecorder recorder;
    private MediaPlayer player;
    private File ultimaNota;
    private boolean grabando = false;
    private long inicioMs = 0L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (!grabando || recorder == null) return;
            long transcurrido = SystemClock.elapsedRealtime() - inicioMs;
            long seg = transcurrido / 1000;
            binding.txtCrono.setText(String.format(Locale.getDefault(), "%d:%02d", seg / 60, seg % 60));

            int nivel = recorder.getMaxAmplitude();
            Log.d(TAG, "amp=" + nivel);
            binding.progNivel.setProgress(nivel);

            handler.postDelayed(this, 100);
        }
    };

    private final ActivityResultLauncher<String> pedirPermiso =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                Log.d(TAG, "Permiso RECORD_AUDIO concedido: " + concedido);
                if (concedido) {
                    iniciarGrabacion();
                } else {
                    binding.txtEstado.setText("Permiso de micrófono denegado");
                    Toast.makeText(this, "Sin permiso de micrófono no se puede grabar", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnGrabar.setOnClickListener(v -> {
            if (grabando) detenerGrabacion();
            else comprobarPermisoYGrabar();
        });

        binding.btnEscuchar.setOnClickListener(v -> reproducirUltimaNota());
    }

    private void comprobarPermisoYGrabar() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED) {
            iniciarGrabacion();
        } else if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.RECORD_AUDIO)) {
            new AlertDialog.Builder(this)
                    .setTitle("Permiso de micrófono")
                    .setMessage("Necesitamos acceso al micrófono para grabar tus notas de voz.")
                    .setPositiveButton("Permitir", (d, w) -> pedirPermiso.launch(Manifest.permission.RECORD_AUDIO))
                    .setNegativeButton("Cancelar", null)
                    .show();
        } else {
            pedirPermiso.launch(Manifest.permission.RECORD_AUDIO);
        }
    }

    private void iniciarGrabacion() {
        liberarPlayer();
        File carpeta = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        String fecha = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        ultimaNota = new File(carpeta, "nota_" + fecha + ".m4a");

        recorder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                ? new MediaRecorder(this)
                : new MediaRecorder();
        recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        recorder.setOutputFile(ultimaNota.getAbsolutePath());

        try {
            recorder.prepare();
            recorder.start();
            grabando = true;
            inicioMs = SystemClock.elapsedRealtime();
            binding.btnGrabar.setText("Parar");
            binding.btnEscuchar.setEnabled(false);
            binding.txtEstado.setText("Grabando...");
            handler.post(ticker);
        } catch (IOException | RuntimeException e) {
            Log.e(TAG, "Error al iniciar grabación", e);
            liberarRecorder();
            grabando = false;
            binding.btnGrabar.setText("Grabar");
            binding.txtEstado.setText("Error al iniciar grabación");
        }
    }

    private void detenerGrabacion() {
        handler.removeCallbacks(ticker);
        long duracionMs = SystemClock.elapsedRealtime() - inicioMs;
        boolean corta = duracionMs < 1000L;

        try {
            if (recorder != null) recorder.stop();
        } catch (RuntimeException e) {
            corta = true;
        } finally {
            liberarRecorder();
            grabando = false;
            binding.btnGrabar.setText("Grabar");
            binding.progNivel.setProgress(0);
            binding.txtCrono.setText("0:00");
        }

        if (corta) {
            if (ultimaNota != null && ultimaNota.exists()) {
                ultimaNota.delete();
                ultimaNota = null;
            }
            binding.btnEscuchar.setEnabled(false);
            binding.txtEstado.setText("Grabación demasiado corta");
            Toast.makeText(this, "Grabación demasiado corta", Toast.LENGTH_SHORT).show();
            return;
        }

        long kb = ultimaNota.length() / 1024;
        binding.btnEscuchar.setEnabled(true);
        binding.txtEstado.setText(ultimaNota.getName() + " (" + kb + " KB)");
        Log.d(TAG, "Guardada en: " + ultimaNota.getAbsolutePath());
    }

    private void reproducirUltimaNota() {
        if (ultimaNota == null || !ultimaNota.exists()) return;
        liberarPlayer();
        player = new MediaPlayer();
        try {
            player.setDataSource(ultimaNota.getAbsolutePath());
            player.prepare();
            player.start();
            binding.txtEstado.setText("Reproduciendo " + ultimaNota.getName());
            player.setOnCompletionListener(mp -> {
                liberarPlayer();
                long kb = ultimaNota.length() / 1024;
                binding.txtEstado.setText(ultimaNota.getName() + " (" + kb + " KB)");
            });
        } catch (IOException e) {
            Log.e(TAG, "Error al reproducir", e);
            liberarPlayer();
        }
    }

    private void liberarRecorder() {
        if (recorder != null) {
            recorder.release();
            recorder = null;
        }
    }

    private void liberarPlayer() {
        if (player != null) {
            player.release();
            player = null;
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (grabando) detenerGrabacion();
        liberarPlayer();
    }
}