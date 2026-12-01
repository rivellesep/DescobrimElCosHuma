package com.example.descobrimelcoshuma;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Collections;

public class InstruccionsActivity extends AppCompatActivity implements View.OnClickListener {

    private int[] textosToca = {
            R.string.ordre_toca_nas, R.string.ordre_toca_cap, R.string.ordre_toca_panxa, R.string.ordre_toca_orella,
            R.string.ordre_toca_genoll, R.string.ordre_toca_espatlles, R.string.ordre_toca_peus
    };
    private int[] audiosToca = {
            R.raw.toca_nas, R.raw.toca_cap, R.raw.toca_panxa, R.raw.toca_orella,
            R.raw.toca_genoll, R.raw.toca_espatlles, R.raw.toca_peus
    };
    private int[] textosMou = {
            R.string.ordre_aixeca_bracos, R.string.ordre_mou_cap, R.string.ordre_salta, R.string.ordre_pica_mans,
            R.string.ordre_fes_volta, R.string.ordre_pica_peus, R.string.ordre_obre_boca
    };
    private int[] audiosMou = {
            R.raw.aixeca_bracos, R.raw.mou_cap, R.raw.salta, R.raw.pica_mans,
            R.raw.fes_volta, R.raw.pica_peus, R.raw.obre_boca
    };
    private static final int TOTAL_ORDRES = 5;

    private ArrayList<Integer> ordresToca = new ArrayList<>();
    private ArrayList<Integer> ordresMou = new ArrayList<>();

    private TextCrayo txtComptador;
    private TextView txtOrdre;
    private ImageView imgOnaSo;
    private ImageView btnSeguent;

    private int nivell;
    private int ordreActual;
    private int primerAudio;
    private int segonAudio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_instruccions);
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
        txtOrdre = findViewById(R.id.txtOrdre);
        imgOnaSo = findViewById(R.id.imgOnaSo);
        btnSeguent = findViewById(R.id.btnSeguent);

        btnEnrere.setOnClickListener(this);
        btnTornarAJugar.setOnClickListener(this);
        btnSeguentNivell.setOnClickListener(this);
        imgOnaSo.setOnClickListener(this);
        btnSeguent.setOnClickListener(this);

        txtMoltBeDetall.setText(R.string.instruccions_completat);

        Bundle container = getIntent().getExtras();
        nivell = 1;
        if (container != null) {
            nivell = container.getInt("nivell", 1);
        }

        for (int i = 0; i < textosToca.length; i++) {
            ordresToca.add(i);
        }
        for (int i = 0; i < textosMou.length; i++) {
            ordresMou.add(i);
        }
        Collections.shuffle(ordresToca);
        Collections.shuffle(ordresMou);

        btnSeguent.startAnimation(AnimationUtils.loadAnimation(this, R.anim.flotar));
        ordreActual = 0;
        mostrarOrdre();
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnEnrere) {
            finish();
        } else if (view.getId() == R.id.btnTornarAJugar) {
            Joc.tornarAJugar(this, "instruccions", nivell);
        } else if (view.getId() == R.id.btnSeguentNivell) {
            Joc.seguentNivell(this, "instruccions", nivell);
        } else if (view.getId() == R.id.imgOnaSo) {
            escoltarOrdre();
        } else if (view.getId() == R.id.btnSeguent) {
            ordreActual++;
            if (ordreActual < TOTAL_ORDRES) {
                mostrarOrdre();
            } else {
                acabar();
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
        Dades.aturarTemps(this);
        So.aturar();
        imgOnaSo.clearAnimation();
    }

    // Juego
    private void mostrarOrdre() {
        int toca = ordresToca.get(ordreActual);
        int mou = ordresMou.get(ordreActual);

        if (nivell == 1) {
            txtOrdre.setText(textosToca[toca]);
            primerAudio = audiosToca[toca];
            segonAudio = 0;
        } else if (nivell == 2) {
            txtOrdre.setText(textosMou[mou]);
            primerAudio = audiosMou[mou];
            segonAudio = 0;
        } else {
            txtOrdre.setText(getString(textosToca[toca]) + "\n" + getString(textosMou[mou]));
            primerAudio = audiosToca[toca];
            segonAudio = audiosMou[mou];
        }

        txtComptador.setText((ordreActual + 1) + " / " + TOTAL_ORDRES);
        Joc.aparicio(txtComptador, 0);
        txtOrdre.startAnimation(AnimationUtils.loadAnimation(this, R.anim.entrada));
        escoltarOrdre();
    }

    private void escoltarOrdre() {
        MediaPlayer mp = So.reproduir(this, primerAudio);
        if (mp == null) {
            return;
        }
        imgOnaSo.startAnimation(AnimationUtils.loadAnimation(this, R.anim.pols));
        mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer player) {
                if (segonAudio == 0) {
                    imgOnaSo.clearAnimation();
                    return;
                }
                MediaPlayer segon = So.reproduir(InstruccionsActivity.this, segonAudio);
                if (segon == null) {
                    imgOnaSo.clearAnimation();
                    return;
                }
                segon.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                    @Override
                    public void onCompletion(MediaPlayer segonPlayer) {
                        imgOnaSo.clearAnimation();
                    }
                });
            }
        });
    }

    // Final
    private void acabar() {
        imgOnaSo.clearAnimation();
        btnSeguent.clearAnimation();
        btnSeguent.setVisibility(View.INVISIBLE);
        imgOnaSo.setEnabled(false);
        txtComptador.setColorFons(ContextCompat.getColor(this, R.color.verd));
        Joc.acabar(this, "instruccions", nivell, TOTAL_ORDRES, 0);
    }
}
