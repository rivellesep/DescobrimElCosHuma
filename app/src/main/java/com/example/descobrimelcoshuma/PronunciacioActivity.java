package com.example.descobrimelcoshuma;

import android.view.animation.Animation;
import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.io.IOException;

public class PronunciacioActivity extends AppCompatActivity implements View.OnClickListener {

    private int[] noms = {
            R.string.paraula_front, R.string.paraula_ull, R.string.paraula_nas, R.string.paraula_boca, R.string.paraula_orella,
            R.string.paraula_cap, R.string.paraula_espatlla, R.string.paraula_pit, R.string.paraula_colze,
            R.string.paraula_panxa, R.string.paraula_ma, R.string.paraula_cuixa, R.string.paraula_turmell
    };
    private int[] audios = {
            R.raw.front, R.raw.ull, R.raw.nas, R.raw.boca, R.raw.orella,
            R.raw.cap, R.raw.espatlla, R.raw.pit, R.raw.colze,
            R.raw.panxa, R.raw.ma, R.raw.cuixa, R.raw.turmell
    };
    public static final String[] CLAUS = {
            "front", "ull", "nas", "boca", "orella",
            "cap", "espatlla", "pit", "colze", "panxa", "ma", "cuixa", "turmell"
    };
    private static final int PUNTS_CARA = 5;
    private static final int PERMIS_MICRO = 7;

    private CaixaCrayo[] punts = new CaixaCrayo[13];
    private boolean[] tocats = new boolean[13];

    private TextCrayo txtComptador;
    private TextView txtParaula;
    private TextView txtMicro;
    private FrameLayout blocCara;
    private FrameLayout blocCos;
    private LinearLayout blocMicro;
    private CaixaCrayo btnMicro;

    private MediaRecorder gravadora;
    private File fitxerActual;
    private int nivell;
    private int total;
    private int encerts;
    private int paraulaActual = -1;
    private boolean acabat = false;

    private Runnable aturarAutomatic = new Runnable() {
        @Override
        public void run() {
            aturarGravacio();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pronunciacio);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnEnrere = findViewById(R.id.btnEnrere);
        TextView btnTornarAJugar = findViewById(R.id.btnTornarAJugar);
        TextView btnSeguentNivell = findViewById(R.id.btnSeguentNivell);
        TextView txtMoltBeDetall = findViewById(R.id.txtMoltBeDetall);
        txtComptador = findViewById(R.id.txtComptador);
        txtParaula = findViewById(R.id.txtParaula);
        txtMicro = findViewById(R.id.txtMicro);
        blocCara = findViewById(R.id.blocCara);
        blocCos = findViewById(R.id.blocCos);
        blocMicro = findViewById(R.id.blocMicro);
        btnMicro = findViewById(R.id.btnMicro);

        punts[0] = findViewById(R.id.puntFront);
        punts[1] = findViewById(R.id.puntUll);
        punts[2] = findViewById(R.id.puntNas);
        punts[3] = findViewById(R.id.puntBoca);
        punts[4] = findViewById(R.id.puntOrella);
        punts[5] = findViewById(R.id.puntCap);
        punts[6] = findViewById(R.id.puntEspatlla);
        punts[7] = findViewById(R.id.puntPit);
        punts[8] = findViewById(R.id.puntColze);
        punts[9] = findViewById(R.id.puntPanxa);
        punts[10] = findViewById(R.id.puntMa);
        punts[11] = findViewById(R.id.puntCuixa);
        punts[12] = findViewById(R.id.puntTurmell);

        btnEnrere.setOnClickListener(this);
        btnTornarAJugar.setOnClickListener(this);
        btnSeguentNivell.setOnClickListener(this);
        btnMicro.setOnClickListener(this);
        for (int i = 0; i < punts.length; i++) {
            punts[i].setOnClickListener(this);
        }

        txtMoltBeDetall.setText(R.string.pronunciacio_completat);

        Bundle container = getIntent().getExtras();
        nivell = 1;
        if (container != null) {
            nivell = container.getInt("nivell", 1);
        }

        prepararNivell();
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnEnrere) {
            finish();
        } else if (view.getId() == R.id.btnTornarAJugar) {
            Joc.tornarAJugar(this, "pronunciacio", nivell);
        } else if (view.getId() == R.id.btnSeguentNivell) {
            Joc.seguentNivell(this, "pronunciacio", nivell);
        } else if (view.getId() == R.id.btnMicro) {
            pitjarMicro();
        } else {
            for (int i = 0; i < punts.length; i++) {
                if (view.getId() == punts[i].getId()) {
                    tocarPunt(i);
                }
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Dades.iniciarTemps();
    }

    @Override
    protected void onPause() {
        super.onPause();
        aturarGravacio();
        Dades.aturarTemps(this);
        So.aturar();
    }

    // Nivel
    private void prepararNivell() {
        if (nivell == 1) {
            total = PUNTS_CARA;
            blocCos.setVisibility(View.GONE);
            mostrarBloc(blocCara, 0, PUNTS_CARA);
        } else if (nivell == 2) {
            total = punts.length - PUNTS_CARA;
            mostrarBloc(blocCos, PUNTS_CARA, punts.length);
        } else {
            total = punts.length;
            blocCos.setVisibility(View.GONE);
            mostrarBloc(blocCara, 0, PUNTS_CARA);
        }
        encerts = 0;
        actualitzarComptador();
    }

    private void mostrarBloc(FrameLayout bloc, int primer, int ultim) {
        bloc.setVisibility(View.VISIBLE);
        bloc.setAlpha(0);
        bloc.animate().alpha(1).setDuration(300);
        for (int i = primer; i < ultim; i++) {
            Animation a = AnimationUtils.loadAnimation(this, R.anim.pols);
            a.setStartOffset((i - primer) * 120);
            punts[i].startAnimation(a);
        }
    }

    private void actualitzarComptador() {
        txtComptador.setText(encerts + " / " + total);
    }

    // Juego
    private void tocarPunt(int index) {
        aturarGravacio();
        paraulaActual = index;
        So.reproduir(this, audios[index]);
        txtParaula.setText(noms[index]);
        Joc.aparicio(txtParaula, 0);

        for (int i = 0; i < punts.length; i++) {
            punts[i].setSeleccionat(i == index);
        }
        if (blocMicro.getVisibility() != View.VISIBLE && !acabat) {
            blocMicro.setVisibility(View.VISIBLE);
            Joc.aparicio(blocMicro, 200);
        }

        if (tocats[index]) {
            return;
        }
        tocats[index] = true;
        punts[index].clearAnimation();
        punts[index].setColorFons(ContextCompat.getColor(this, R.color.verd));
        Joc.aparicio(punts[index], 0);
        encerts++;
        actualitzarComptador();
        Joc.aparicio(txtComptador, 0);

        if (encerts == total) {
            txtParaula.postDelayed(new Runnable() {
                @Override
                public void run() {
                    acabar();
                }
            }, 1400);
        } else if (nivell == 3 && encerts == PUNTS_CARA) {
            txtParaula.postDelayed(new Runnable() {
                @Override
                public void run() {
                    canviarACos();
                }
            }, 1400);
        }
    }

    private void canviarACos() {
        blocCara.animate().alpha(0).setDuration(300).withEndAction(new Runnable() {
            @Override
            public void run() {
                blocCara.setVisibility(View.GONE);
                txtParaula.setText(R.string.toca_un_punt);
                mostrarBloc(blocCos, PUNTS_CARA, punts.length);
            }
        });
    }

    // Grabación
    private void pitjarMicro() {
        if (paraulaActual == -1) {
            return;
        }
        if (gravadora != null) {
            aturarGravacio();
        } else if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            iniciarGravacio();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, PERMIS_MICRO);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMIS_MICRO) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                iniciarGravacio();
            } else {
                Toast.makeText(this, getString(R.string.sense_permis_micro), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void iniciarGravacio() {
        So.aturar();
        fitxerActual = Dades.fitxerGravacio(this, Dades.alumneActiu(this), Dades.idioma(this), CLAUS[paraulaActual]);
        gravadora = new MediaRecorder();
        try {
            gravadora.setAudioSource(MediaRecorder.AudioSource.MIC);
            gravadora.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            gravadora.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            gravadora.setOutputFile(fitxerActual.getAbsolutePath());
            gravadora.prepare();
            gravadora.start();
        } catch (IOException | RuntimeException e) {
            gravadora.release();
            gravadora = null;
            Toast.makeText(this, getString(R.string.error_gravar), Toast.LENGTH_SHORT).show();
            return;
        }
        btnMicro.setColorFons(ContextCompat.getColor(this, R.color.cera_vermell));
        btnMicro.startAnimation(AnimationUtils.loadAnimation(this, R.anim.pols));
        txtMicro.setText(R.string.gravant);
        btnMicro.postDelayed(aturarAutomatic, 4000);
    }

    private void aturarGravacio() {
        if (gravadora == null) {
            return;
        }
        btnMicro.removeCallbacks(aturarAutomatic);
        boolean correcte = true;
        try {
            gravadora.stop();
        } catch (RuntimeException e) {
            correcte = false;
        }
        gravadora.release();
        gravadora = null;
        btnMicro.clearAnimation();
        btnMicro.setColorFons(ContextCompat.getColor(this, R.color.cera_groc));
        txtMicro.setText(R.string.repeteix);
        if (correcte) {
            Toast.makeText(this, getString(R.string.gravacio_guardada), Toast.LENGTH_SHORT).show();
            So.reproduirFitxer(fitxerActual);
        } else {
            fitxerActual.delete();
        }
    }

    // Final
    private void acabar() {
        if (isFinishing()) {
            return;
        }
        acabat = true;
        aturarGravacio();
        blocMicro.setVisibility(View.GONE);
        txtComptador.setColorFons(ContextCompat.getColor(this, R.color.verd));
        Joc.acabar(this, "pronunciacio", nivell, total, 0);
    }
}
