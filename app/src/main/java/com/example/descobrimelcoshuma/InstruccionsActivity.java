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

    private TextView txtComptador;
    private TextView txtOrdre;
    private ImageView imgOnaSo;
    private ImageView btnSeguent;
    private FrameLayout blocMoltBe;
    private FrameLayout blocEstrelles;

    private MediaPlayer mp;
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
        txtComptador = findViewById(R.id.txtComptador);
        txtOrdre = findViewById(R.id.txtOrdre);
        imgOnaSo = findViewById(R.id.imgOnaSo);
        btnSeguent = findViewById(R.id.btnSeguent);
        blocMoltBe = findViewById(R.id.blocMoltBe);
        blocEstrelles = findViewById(R.id.blocEstrelles);

        btnEnrere.setOnClickListener(this);
        btnTornarAJugar.setOnClickListener(this);
        imgOnaSo.setOnClickListener(this);
        btnSeguent.setOnClickListener(this);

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
            Intent i = new Intent(InstruccionsActivity.this, InstruccionsActivity.class);
            i.putExtra("nivell", nivell);
            startActivity(i);
            finish();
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
    protected void onPause() {
        super.onPause();
        aturarSo();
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
        txtComptador.startAnimation(AnimationUtils.loadAnimation(this, R.anim.aparicio));
        txtOrdre.startAnimation(AnimationUtils.loadAnimation(this, R.anim.entrada));
        escoltarOrdre();
    }

    private void escoltarOrdre() {
        reproduir(primerAudio);
        if (mp == null) {
            return;
        }
        imgOnaSo.startAnimation(AnimationUtils.loadAnimation(this, R.anim.pols));
        mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer player) {
                if (segonAudio != 0) {
                    reproduir(segonAudio);
                    if (mp != null) {
                        imgOnaSo.startAnimation(AnimationUtils.loadAnimation(InstruccionsActivity.this, R.anim.pols));
                        mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                            @Override
                            public void onCompletion(MediaPlayer segonPlayer) {
                                imgOnaSo.clearAnimation();
                            }
                        });
                    }
                } else {
                    imgOnaSo.clearAnimation();
                }
            }
        });
    }

    // Final
    private void acabar() {
        reproduir(R.raw.molt_be);
        imgOnaSo.clearAnimation();
        btnSeguent.clearAnimation();
        btnSeguent.setVisibility(View.INVISIBLE);
        imgOnaSo.setEnabled(false);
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
        if (imgOnaSo != null) {
            imgOnaSo.clearAnimation();
        }
    }
}
