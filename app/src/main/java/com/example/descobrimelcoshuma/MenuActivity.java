package com.example.descobrimelcoshuma;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MenuActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView tickPronunciacio;
    private ImageView tickRelaciona;
    private ImageView tickDibuixa;
    private ImageView tickPuzzle;
    private ImageView tickInstruccions;
    private TextView txtAlumne;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnPronunciacio = findViewById(R.id.btnPronunciacio);
        ImageView btnRelaciona = findViewById(R.id.btnRelaciona);
        ImageView btnDibuixa = findViewById(R.id.btnDibuixa);
        ImageView btnPuzzle = findViewById(R.id.btnPuzzle);
        ImageView btnInstruccions = findViewById(R.id.btnInstruccions);
        ImageView btnFamilia = findViewById(R.id.btnFamilia);
        ImageView btnAjustos = findViewById(R.id.btnAjustos);
        tickPronunciacio = findViewById(R.id.tickPronunciacio);
        tickRelaciona = findViewById(R.id.tickRelaciona);
        tickDibuixa = findViewById(R.id.tickDibuixa);
        tickPuzzle = findViewById(R.id.tickPuzzle);
        tickInstruccions = findViewById(R.id.tickInstruccions);
        txtAlumne = findViewById(R.id.txtAlumne);

        btnPronunciacio.setOnClickListener(this);
        btnRelaciona.setOnClickListener(this);
        btnDibuixa.setOnClickListener(this);
        btnPuzzle.setOnClickListener(this);
        btnInstruccions.setOnClickListener(this);
        btnFamilia.setOnClickListener(this);
        btnAjustos.setOnClickListener(this);
        txtAlumne.setOnClickListener(this);

        // Animaciones
        findViewById(R.id.blocTitol).startAnimation(AnimationUtils.loadAnimation(this, R.anim.entrada));
        ImageView[] activitats = {btnPronunciacio, btnRelaciona, btnDibuixa, btnPuzzle, btnInstruccions};
        for (int i = 0; i < activitats.length; i++) {
            Joc.aparicio(activitats[i], 150 + i * 90);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mostrarTick(tickPronunciacio, Dades.jocCompletat(this, "pronunciacio"));
        mostrarTick(tickRelaciona, Dades.jocCompletat(this, "relaciona"));
        mostrarTick(tickPuzzle, Dades.jocCompletat(this, "puzzle"));
        mostrarTick(tickInstruccions, Dades.jocCompletat(this, "instruccions"));
        mostrarTick(tickDibuixa, Dades.dibuixosGuardats(this, Dades.alumneActiu(this)) == 16);
        txtAlumne.setText(getString(R.string.juga) + " " + Dades.nomAlumne(this, Dades.alumneActiu(this)));
    }

    private void mostrarTick(ImageView tick, boolean completat) {
        if (completat && tick.getVisibility() != View.VISIBLE) {
            tick.setVisibility(View.VISIBLE);
            Joc.aparicio(tick, 400);
        } else if (!completat) {
            tick.setVisibility(View.GONE);
        }
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnPronunciacio) {
            obrirNivells("pronunciacio");
        } else if (view.getId() == R.id.btnRelaciona) {
            obrirNivells("relaciona");
        } else if (view.getId() == R.id.btnPuzzle) {
            obrirNivells("puzzle");
        } else if (view.getId() == R.id.btnInstruccions) {
            obrirNivells("instruccions");
        } else if (view.getId() == R.id.btnDibuixa) {
            if (Joc.comprovarTemps(this)) {
                Intent i = new Intent(MenuActivity.this, DibuixaSeleccioActivity.class);
                startActivity(i);
            }
        } else if (view.getId() == R.id.btnFamilia) {
            Pin.demanar(this, new Runnable() {
                @Override
                public void run() {
                    Intent i = new Intent(MenuActivity.this, ZonaParesActivity.class);
                    startActivity(i);
                }
            });
        } else if (view.getId() == R.id.txtAlumne) {
            finish();
        } else if (view.getId() == R.id.btnAjustos) {
            Intent i = new Intent(MenuActivity.this, IdiomesActivity.class);
            startActivity(i);
        }
    }

    // Navegación
    private void obrirNivells(String joc) {
        if (!Joc.comprovarTemps(this)) {
            return;
        }
        Intent i = new Intent(MenuActivity.this, NivellsActivity.class);
        i.putExtra("joc", joc);
        startActivity(i);
    }
}
