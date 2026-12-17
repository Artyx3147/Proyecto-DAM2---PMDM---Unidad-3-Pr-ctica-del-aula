package es.prometeo.pmdm.ud3.p3;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;

import java.util.Arrays;

import es.prometeo.pmdm.ud3.p3.databinding.ActivityMainBinding;

/**
 * E3 · Reproductor de vídeo con Media3 ExoPlayer.
 * Lista con un vídeo local (con subtítulos) y otro en red, botones Anterior/Siguiente,
 * estado en español, mensaje de error con botón Reintentar y reproductor ligado
 * al ciclo de vida: se crea en onStart() y se libera en onStop().
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "Ciclo de vida";
    private static final String URL_RED =
            "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4";

    private ActivityMainBinding binding;
    private ExoPlayer player;

    // Para continuar donde se quedó (también al girar la pantalla)
    private int indice = 0;
    private long posicion = 0L;
    private boolean reproducirAlVolver = true;

    private final Player.Listener escucha = new Player.Listener() {
        @Override
        public void onPlaybackStateChanged(int playbackState) {
            String nombre;
            String texto;
            switch (playbackState) {
                case Player.STATE_IDLE:
                    nombre = "IDLE"; texto = "Parado"; break;
                case Player.STATE_BUFFERING:
                    nombre = "BUFFERING"; texto = "Cargando…"; break;
                case Player.STATE_READY:
                    nombre = "READY"; texto = "Listo"; break;
                case Player.STATE_ENDED:
                    nombre = "ENDED"; texto = "Terminado"; break;
                default:
                    nombre = "?"; texto = "?";
            }
            Log.d(TAG, "Estado: " + nombre);
            binding.txtEstado.setText("Estado: " + texto);
            if (playbackState == Player.STATE_READY) ocultarError();
        }

        @Override
        public void onMediaItemTransition(@Nullable MediaItem mediaItem, int reason) {
            CharSequence titulo = (mediaItem != null) ? mediaItem.mediaMetadata.title : null;
            binding.txtTitulo.setText(titulo != null ? titulo : "");
            ocultarError();
        }

        @Override
        public void onPlayerError(@NonNull PlaybackException error) {
            Log.e(TAG, "Error: " + error.getErrorCodeName(), error);
            String mensaje;
            switch (error.errorCode) {
                case PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED:
                case PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT:
                    mensaje = "No hay conexión a internet. Comprueba la red y pulsa Reintentar.";
                    break;
                default:
                    mensaje = "No se puede reproducir este vídeo. Pulsa Reintentar.";
            }
            binding.txtError.setText(mensaje);
            binding.txtError.setVisibility(View.VISIBLE);
            binding.btnReintentar.setVisibility(View.VISIBLE);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (savedInstanceState != null) {
            indice = savedInstanceState.getInt("indice", 0);
            posicion = savedInstanceState.getLong("posicion", 0L);
            reproducirAlVolver = savedInstanceState.getBoolean("reproducir", true);
        }

        binding.btnSiguiente.setOnClickListener(v -> {
            if (player != null) player.seekToNextMediaItem();
        });
        binding.btnAnterior.setOnClickListener(v -> {
            if (player != null) player.seekToPreviousMediaItem();
        });
        binding.btnReintentar.setOnClickListener(v -> {
            ocultarError();
            if (player != null) player.prepare();
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        iniciarReproductor();
    }

    @Override
    protected void onStop() {
        super.onStop();
        liberarReproductor();
    }

    private void iniciarReproductor() {
        MediaItem.SubtitleConfiguration subtitulos = new MediaItem.SubtitleConfiguration.Builder(
                Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.subtitulos))
                .setMimeType(MimeTypes.TEXT_VTT)
                .setLanguage("es")
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build();

        MediaItem local = new MediaItem.Builder()
                .setUri("android.resource://" + getPackageName() + "/" + R.raw.video_prueba)
                .setSubtitleConfigurations(Arrays.asList(subtitulos))
                .setMediaMetadata(new MediaMetadata.Builder().setTitle("Vídeo local").build())
                .build();

        MediaItem red = new MediaItem.Builder()
                .setUri(URL_RED)
                .setMediaMetadata(new MediaMetadata.Builder().setTitle("Vídeo en red").build())
                .build();

        player = new ExoPlayer.Builder(this).build();
        binding.playerView.setPlayer(player);
        player.addListener(escucha);
        player.setMediaItems(Arrays.asList(local, red), indice, posicion);
        player.setPlayWhenReady(reproducirAlVolver);
        player.prepare();
    }

    private void liberarReproductor() {
        if (player != null) {
            indice = player.getCurrentMediaItemIndex();
            posicion = player.getCurrentPosition();
            reproducirAlVolver = player.getPlayWhenReady();
            player.removeListener(escucha);
            player.release();
            player = null;
        }
        binding.playerView.setPlayer(null);
    }

    private void ocultarError() {
        binding.txtError.setVisibility(View.GONE);
        binding.btnReintentar.setVisibility(View.GONE);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (player != null) {
            indice = player.getCurrentMediaItemIndex();
            posicion = player.getCurrentPosition();
            reproducirAlVolver = player.getPlayWhenReady();
        }
        outState.putInt("indice", indice);
        outState.putLong("posicion", posicion);
        outState.putBoolean("reproducir", reproducirAlVolver);
    }
}