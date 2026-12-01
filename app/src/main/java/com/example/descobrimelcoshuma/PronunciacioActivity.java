package com.example.descobrimelcoshuma;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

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
    private static final int PUNTS_CARA = 5;

    private ImageView[] punts = new ImageView[13];
    private boolean[] tocats = new boolean[13];

    private TextView txtComptador;
    private TextView txtParaula;
    private FrameLayout blocCara;
    private FrameLayout blocCos;
    private FrameLayout blocMoltBe;
    private FrameLayout blocEstrelles;

    private MediaPlayer mp;
    private int nivell;
    private int total;
    private int encerts;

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
        txtComptador = findViewById(R.id.txtComptador);
        txtParaula = findViewById(R.id.txtParaula);
        blocCara = findViewById(R.id.blocCara);
        blocCos = findViewById(R.id.blocCos);
        blocMoltBe = findViewById(R.id.blocMoltBe);
        blocEstrelles = findViewById(R.id.blocEstrelles);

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
        for (int i = 0; i < punts.length; i++) {
            punts[i].setOnClickListener(this);
        }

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
            Intent i = new Intent(PronunciacioActivity.this, PronunciacioActivity.class);
            i.putExtra("nivell", nivell);
            startActivity(i);
            finish();
        } else {
            for (int i = 0; i < punts.length; i++) {
                if (view.getId() == punts[i].getId()) {
                    tocarPunt(i);
                }
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        aturarSo();
    }

    // Nivel
    private void prepararNivell() {
        if (nivell == 1) {
            total = PUNTS_CARA;
            mostrarBloc(blocCara, 0, PUNTS_CARA);
            blocCos.setVisibility(View.GONE);
        } else if (nivell == 2) {
            total = punts.length - PUNTS_CARA;
            mostrarBloc(blocCos, PUNTS_CARA, punts.length);
        } else {
            total = punts.length;
            mostrarBloc(blocCara, 0, PUNTS_CARA);
            blocCos.setVisibility(View.GONE);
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
        reproduir(audios[index]);
        txtParaula.setText(noms[index]);
        txtParaula.startAnimation(AnimationUtils.loadAnimation(this, R.anim.aparicio));

        if (tocats[index]) {
            return;
        }
        tocats[index] = true;
        punts[index].clearAnimation();
        punts[index].setImageResource(R.drawable.punt_encertat);
        punts[index].startAnimation(AnimationUtils.loadAnimation(this, R.anim.aparicio));
        encerts++;
        actualitzarComptador();
        txtComptador.startAnimation(AnimationUtils.loadAnimation(this, R.anim.aparicio));

        if (encerts == total) {
            txtParaula.postDelayed(new Runnable() {
                @Override
                public void run() {
                    acabar();
                }
            }, 1200);
        } else if (nivell == 3 && encerts == PUNTS_CARA) {
            txtParaula.postDelayed(new Runnable() {
                @Override
                public void run() {
                    canviarACos();
                }
            }, 1200);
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

    // Final
    private void acabar() {
        if (isFinishing()) {
            return;
        }
        reproduir(R.raw.molt_be);
        txtComptador.setBackgroundResource(R.drawable.bg_comptador_complet);

        blocMoltBe.setVisibility(View.VISIBLE);
        blocMoltBe.startAnimation(AnimationUtils.loadAnimation(this, R.anim.pujar));

        blocEstrelles.setVisibility(View.VISIBLE);
        for (int i = 0; i < blocEstrelles.getChildCount(); i++) {
            Animation a = AnimationUtils.loadAnimation(this, R.anim.estrella);
            a.setStartOffset(i * 90);
            blocEstrelles.getChildAt(i).startAnimation(a);
        }
    }

    // Sonido
    private void reproduir(int audio) {
        aturarSo();
        mp = MediaPlayer.create(this, audio);
        if (mp != null) {
            mp.start();
        }
    }

    private void aturarSo() {
        if (mp != null) {
            mp.release();
            mp = null;
        }
    }
}
