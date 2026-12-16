package es.prometeo.pmdm.ud3.p1;

import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Bundle;
import android.util.Log;
import android.widget.SeekBar;

import androidx.appcompat.app.AppCompatActivity;

import es.prometeo.pmdm.ud3.p1.databinding.ActivityMainBinding;

/**
 * Demo P1 · Dos formas de hacer sonar audio en Android.
 *  - SoundPool: efectos cortos que se cargan una vez en memoria y suenan al instante.
 *  - MediaPlayer: pistas largas (música) que se leen poco a poco desde el archivo.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "Ciclo de Vida";

    private ActivityMainBinding binding;

    // ---- SoundPool (efectos) ----
    private SoundPool soundPool;
    private int idBeep, idBoing, idTambor;
    private int efectosListos = 0;
    private float velocidad = 1f;
    private boolean silencio = false;

    // ---- MediaPlayer (música) ----
    private MediaPlayer musica;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBeep.setOnClickListener(v -> sonar(idBeep));
        binding.btnBoing.setOnClickListener(v -> sonar(idBoing));
        binding.btnTambor.setOnClickListener(v -> sonar(idTambor));

        // SeekBar de velocidad de los efectos (0,5x - 2,0x)
        binding.txtVelocidad.setText(getString(R.string.velocidad_texto, velocidad));
        binding.seekVelocidad.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progreso, boolean fromUser) {
                velocidad = 0.5f + progreso / 10f;
                binding.txtVelocidad.setText(getString(R.string.velocidad_texto, velocidad));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        // Interruptor Silencio (efectos y música)
        binding.switchSilencio.setOnCheckedChangeListener((boton, activado) -> {
            silencio = activado;
            aplicarVolumenMusica();
        });

        // MediaPlayer: un solo botón que alterna Play / Pausa, en bucle
        binding.btnMusica.setOnClickListener(v -> {
            if (musica == null) {
                musica = MediaPlayer.create(this, R.raw.pista1);
                musica.setLooping(true);
                aplicarVolumenMusica();
            }
            if (musica.isPlaying()) {
                musica.pause();
                binding.btnMusica.setText(R.string.play);
                mostrarMusica("en pausa");
            } else {
                musica.start();
                binding.btnMusica.setText(R.string.pausa);
                mostrarMusica("sonando");
            }
        });

        // SeekBar de volumen (0-100) con porcentaje
        binding.txtVolumen.setText(getString(R.string.volumen_porcentaje, binding.seekVolumen.getProgress()));
        binding.seekVolumen.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progreso, boolean fromUser) {
                binding.txtVolumen.setText(getString(R.string.volumen_porcentaje, progreso));
                aplicarVolumenMusica();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart: creo el SoundPool");
        efectosListos = 0;

        // SoundPool: se describe QUÉ tipo de sonido es (juego, efecto) con AudioAttributes
        AudioAttributes atributos = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder()
                .setMaxStreams(4)                 // hasta 4 efectos sonando a la vez
                .setAudioAttributes(atributos)
                .build();

        // La carga es asíncrona: hay que esperar a que termine antes de reproducir
        soundPool.setOnLoadCompleteListener((pool, sampleId, status) -> {
            Log.d(TAG, "Efecto " + sampleId + " cargado (status=" + status + ")");
            if (status == 0) efectosListos++;
            binding.txtEfectos.setText(getString(R.string.efectos_listos, efectosListos));
        });
        idBeep = soundPool.load(this, R.raw.efecto_beep, 1);
        idBoing = soundPool.load(this, R.raw.efecto_boing, 1);
        idTambor = soundPool.load(this, R.raw.efecto_tambor, 1);
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop: libero el SoundPool y la música");
        soundPool.release();
        soundPool = null;
        liberarMusica();
        binding.btnMusica.setText(R.string.play);
        mostrarMusica("parada");
    }

    // play(id, volIzq, volDer, prioridad, repeticiones, velocidad)
    private void sonar(int id) {
        float volumen = silencio ? 0f : 1f;
        soundPool.play(id, volumen, volumen, 1, 0, velocidad);
    }

    private void aplicarVolumenMusica() {
        if (musica == null) return;
        float v = silencio ? 0f : binding.seekVolumen.getProgress() / 100f;
        musica.setVolume(v, v);
    }

    private void mostrarMusica(String estado) {
        binding.txtMusica.setText(getString(R.string.musica_estado, estado));
        Log.d(TAG, "Música › " + estado);
    }

    private void liberarMusica() {
        if (musica != null) {
            musica.release();     // libera el decodificador y la memoria nativa
            musica = null;
        }
    }
}