package com.example.descobrimelcoshuma;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ZonaParesActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView txtAlumneActiu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_zona_pares);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnEnrere = findViewById(R.id.btnEnrere);
        ImageView btnPropostes = findViewById(R.id.btnPropostes);
        TextView btnGravacions = findViewById(R.id.btnGravacions);
        TextView btnGaleria = findViewById(R.id.btnGaleria);
        TextView btnInforme = findViewById(R.id.btnInforme);
        TextView btnAlumnes = findViewById(R.id.btnAlumnes);
        TextView btnPin = findViewById(R.id.btnPin);
        TextView btnComparacio = findViewById(R.id.btnComparacio);
        SwitchCompat swPropostes = findViewById(R.id.swPropostes);
        LinearLayout llistaTargetes = findViewById(R.id.llistaTargetes);
        txtAlumneActiu = findViewById(R.id.txtAlumneActiu);

        btnEnrere.setOnClickListener(this);
        btnPropostes.setOnClickListener(this);
        btnGravacions.setOnClickListener(this);
        btnGaleria.setOnClickListener(this);
        btnInforme.setOnClickListener(this);
        btnAlumnes.setOnClickListener(this);
        btnPin.setOnClickListener(this);
        btnComparacio.setOnClickListener(this);

        swPropostes.setChecked(Dades.propostes(this));
        swPropostes.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton boto, boolean activat) {
                Dades.setPropostes(ZonaParesActivity.this, activat);
            }
        });

        // Animaciones
        findViewById(R.id.txtTitol).startAnimation(AnimationUtils.loadAnimation(this, R.anim.aparicio));
        for (int i = 0; i < llistaTargetes.getChildCount(); i++) {
            Animation a = AnimationUtils.loadAnimation(this, R.anim.pujar);
            a.setStartOffset(100 + i * 110);
            llistaTargetes.getChildAt(i).startAnimation(a);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        txtAlumneActiu.setText(getString(R.string.alumne_actiu) + " " + Dades.nomAlumne(this, Dades.alumneActiu(this)));
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnEnrere) {
            finish();
        } else if (view.getId() == R.id.btnPropostes) {
            obrir(PropostesActivity.class);
        } else if (view.getId() == R.id.btnGravacions) {
            obrir(GravacionsActivity.class);
        } else if (view.getId() == R.id.btnGaleria) {
            obrir(GaleriaActivity.class);
        } else if (view.getId() == R.id.btnInforme) {
            obrir(InformeActivity.class);
        } else if (view.getId() == R.id.btnAlumnes) {
            obrir(AlumnesActivity.class);
        } else if (view.getId() == R.id.btnComparacio) {
            obrir(ComparacioActivity.class);
        } else if (view.getId() == R.id.btnPin) {
            Pin.demanar(this, new Runnable() {
                @Override
                public void run() {
                    obrir(ConfiguracioActivity.class);
                }
            });
        }
    }

    // Navegación
    private void obrir(Class<?> pantalla) {
        Intent i = new Intent(ZonaParesActivity.this, pantalla);
        startActivity(i);
    }
}
