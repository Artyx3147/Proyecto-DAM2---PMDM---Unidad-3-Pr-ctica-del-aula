package es.prometeo.pmdm.ud3.p2;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import es.prometeo.pmdm.ud3.p2.databinding.ActivityMainBinding;

/**
 * Demo P2 · El reproductor como máquina de estados.
 * MediaPlayer con prepareAsync(), escuchadores (preparado, terminado, error),
 * barra de progreso sincronizada y un disco que gira solo mientras suena.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "Ciclo de Vida";

    private enum Estado { INACTIVO, PREPARANDO, PREPARADO, REPRODUCIENDO, PAUSADO, COMPLETADO, ERROR }

    private static class Pista {
        final String titulo;
        final int resid;

        Pista(String titulo, int resid) {
            this.titulo = titulo;
            this.resid = resid;
        }
    }

    private ActivityMainBinding binding;
    private MediaPlayer player;
    private ObjectAnimator giro;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Estado estado = Estado.INACTIVO;

    private final List<Pista> lista = new ArrayList<>();
    private int indice = 0;
    private boolean reproducirAlPreparar = false;
    private int posGuardada = 0;
    private boolean estabaReproduciendoAlRotar = false;

    // Cada cambio de estado se ve en pantalla y en Logcat (filtro: Ciclo de Vida)
    private void setEstado(Estado nuevo) {
        estado = nuevo;
        binding.txtEstado.setText(getString(R.string.estado, nuevo.name()));
        Log.d(TAG, "Estado › " + nuevo);
    }

    private void actualizarTitulo() {
        Pista p = lista.get(indice);
        binding.txtPista.setText("<" + (indice + 1) + "/" + lista.size() + "> " + p.titulo);
    }

    // Cada 200 ms se lee la posición y se mueve la barra
    private final Runnable actualizador = new Runnable() {
        @Override
        public void run() {
            if (player != null && estado == Estado.REPRODUCIENDO) {
                binding.seek.setProgress(player.getCurrentPosition());
                binding.txtTiempo.setText(tiempo(player.getCurrentPosition(), player.getDuration()));
            }
            handler.postDelayed(this, 200);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        lista.add(new Pista("Pista 1", R.raw.pista1));
        lista.add(new Pista("Pista 2", R.raw.pista2));
        lista.add(new Pista("Pista 3", R.raw.pista3));
        lista.add(new Pista("Pista rota", R.raw.pista_rota));

        if (savedInstanceState != null) {
            indice = savedInstanceState.getInt("indice", 0);
            reproducirAlPreparar = savedInstanceState.getBoolean("reproduciendo", false);
            posGuardada = savedInstanceState.getInt("pos", 0);
        }

        // Animación de propiedad: rotación infinita y a velocidad constante
        giro = ObjectAnimator.ofFloat(binding.imgDisco, View.ROTATION, 0f, 360f);
        giro.setDuration(4000);
        giro.setRepeatCount(ValueAnimator.INFINITE);
        giro.setInterpolator(new LinearInterpolator());

        binding.btnPlayPausa.setOnClickListener(v -> {
            switch (estado) {
                case PREPARADO:
                case PAUSADO:
                case COMPLETADO:
                    reproducir();
                    break;
                case REPRODUCIENDO:
                    pausar();
                    break;
                default:
                    Toast.makeText(this, getString(R.string.no_disponible, estado.name()), Toast.LENGTH_SHORT).show();
            }
        });
        binding.btnAnterior.setOnClickListener(v -> {
            posGuardada = 0;
            reproducirAlPreparar = (estado == Estado.REPRODUCIENDO);
            indice = (indice - 1 + lista.size()) % lista.size();
            preparar(lista.get(indice).resid);
        });
        binding.btnSiguiente.setOnClickListener(v -> {
            posGuardada = 0;
            reproducirAlPreparar = (estado == Estado.REPRODUCIENDO);
            indice = (indice + 1) % lista.size();
            preparar(lista.get(indice).resid);
        });
        binding.btnPistaBuena.setOnClickListener(v -> {
            posGuardada = 0;
            reproducirAlPreparar = false;
            indice = 0;
            preparar(lista.get(indice).resid);
        });
        binding.btnPistaRota.setOnClickListener(v -> {
            posGuardada = 0;
            reproducirAlPreparar = false;
            indice = lista.size() - 1;
            preparar(lista.get(indice).resid);
        });

        binding.seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser && player != null) player.seekTo(progress);   // solo si lo mueve la persona
            }
            @Override public void onStartTrackingTouch(SeekBar sb) { }
            @Override public void onStopTrackingTouch(SeekBar sb) { }
        });

        preparar(lista.get(indice).resid);
    }

    private void preparar(int resId) {
        liberar();
        actualizarTitulo();
        Uri uri = Uri.parse("android.resource://" + getPackageName() + "/" + resId);
        player = new MediaPlayer();
        player.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build());
        player.setOnPreparedListener(mp -> {
            setEstado(Estado.PREPARADO);
            binding.seek.setMax(mp.getDuration());
            int pos = (posGuardada > 0 && posGuardada < mp.getDuration()) ? posGuardada : 0;
            posGuardada = 0;
            binding.seek.setProgress(pos);
            binding.txtTiempo.setText(tiempo(pos, mp.getDuration()));
            Log.d(TAG, "onPrepared -> pos=" + pos + " rep=" + reproducirAlPreparar);

            if (pos > 0) {
                boolean debeReproducir = reproducirAlPreparar;
                reproducirAlPreparar = false;
                mp.setOnSeekCompleteListener(seekMp -> {
                    seekMp.setOnSeekCompleteListener(null);
                    Log.d(TAG, "onSeekComplete -> debeReproducir=" + debeReproducir);
                    if (debeReproducir) {
                        reproducir();
                    }
                });
                mp.seekTo(pos);
            } else if (reproducirAlPreparar) {
                reproducirAlPreparar = false;
                reproducir();
            }
        });
        player.setOnCompletionListener(mp -> {
            setEstado(Estado.COMPLETADO);
            giro.pause();
            binding.btnPlayPausa.setText(R.string.play);
            posGuardada = 0;
            reproducirAlPreparar = true;
            indice = (indice + 1) % lista.size();
            preparar(lista.get(indice).resid);
        });
        player.setOnErrorListener((mp, what, extra) -> {
            setEstado(Estado.ERROR);
            giro.pause();
            Log.e(TAG, "Error del reproductor: what=" + what + " extra=" + extra);
            Toast.makeText(this, R.string.error_pista, Toast.LENGTH_LONG).show();
            reproducirAlPreparar = true;
            indice = (indice + 1) % lista.size();
            preparar(lista.get(indice).resid);
            return true;   // true = error gestionado (no se llama a onCompletion)
        });
        try {
            player.setDataSource(this, uri);
            setEstado(Estado.PREPARANDO);
            player.prepareAsync();            // no bloquea la interfaz: avisa en onPrepared
        } catch (IOException e) {
            setEstado(Estado.ERROR);
            Log.e(TAG, "No se pudo abrir la pista", e);
        }
    }

    private void reproducir() {
        player.start();
        setEstado(Estado.REPRODUCIENDO);
        binding.btnPlayPausa.setText(R.string.pausa);
        if (giro.isStarted()) giro.resume(); else giro.start();
    }

    private void pausar() {
        player.pause();
        setEstado(Estado.PAUSADO);
        binding.btnPlayPausa.setText(R.string.play);
        giro.pause();
    }

    private void liberar() {
        if (player != null) {
            player.release();
            player = null;
        }
        giro.cancel();
        binding.imgDisco.setRotation(0f);
        binding.btnPlayPausa.setText(R.string.play);
        setEstado(Estado.INACTIVO);
    }

    private static String mmss(int ms) {
        return String.format(Locale.getDefault(), "%d:%02d", ms / 60000, ms / 1000 % 60);
    }

    private static String tiempo(int actualMs, int totalMs) {
        return mmss(actualMs) + " / " + mmss(totalMs);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("indice", indice);
        outState.putBoolean("reproduciendo", estado == Estado.REPRODUCIENDO || estabaReproduciendoAlRotar);
        estabaReproduciendoAlRotar = false;
        int pos = (player != null && (estado == Estado.REPRODUCIENDO || estado == Estado.PAUSADO))
                ? player.getCurrentPosition() : 0;
        outState.putInt("pos", pos);
    }

    @Override
    protected void onStart() {
        super.onStart();
        handler.post(actualizador);
    }

    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacks(actualizador);
        estabaReproduciendoAlRotar = (estado == Estado.REPRODUCIENDO);
        if (estado == Estado.REPRODUCIENDO) pausar();
    }

    @Override
    protected void onDestroy() {
        liberar();
        super.onDestroy();
    }
}