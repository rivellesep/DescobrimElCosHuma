package com.example.descobrimelcoshuma;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;

public class GravacionsActivity extends AppCompatActivity implements View.OnClickListener {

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

    private TextCrayo[] botonsOriginal = new TextCrayo[13];
    private TextCrayo[] botonsGravacio = new TextCrayo[13];
    private File[] fitxers = new File[13];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gravacions);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnEnrere = findViewById(R.id.btnEnrere);
        TextView txtSubtitol = findViewById(R.id.txtSubtitol);
        LinearLayout llista = findViewById(R.id.llista);
        btnEnrere.setOnClickListener(this);

        int alumne = Dades.alumneActiu(this);
        String idioma = Dades.idioma(this);
        txtSubtitol.setText(getString(R.string.alumne_actiu) + " " + Dades.nomAlumne(this, alumne) + "\n" + getString(R.string.gravacions_intro));

        int total = 0;
        for (int i = 0; i < noms.length; i++) {
            fitxers[i] = Dades.fitxerGravacio(this, alumne, idioma, PronunciacioActivity.CLAUS[i]);

            TargetaCrayo t = Elements.targeta(this, false);
            TextView paraula = Elements.text(this, getString(noms[i]), 20, true);
            paraula.setLayoutParams(Elements.pes(1));
            t.addView(paraula);

            botonsOriginal[i] = Elements.boto(this, getString(R.string.escolta_model), R.color.cera_blau);
            botonsOriginal[i].setOnClickListener(this);
            t.addView(botonsOriginal[i]);

            botonsGravacio[i] = Elements.boto(this, getString(R.string.escolta_nen), R.color.cera_groc);
            botonsGravacio[i].setLayoutParams(Elements.ajustat(this, 6, 0));
            if (fitxers[i].exists()) {
                botonsGravacio[i].setOnClickListener(this);
                total++;
            } else {
                botonsGravacio[i].setAlpha(0.35f);
                botonsGravacio[i].setClickable(false);
            }
            t.addView(botonsGravacio[i]);

            llista.addView(t);
            Joc.aparicio(t, 50 * i);
        }

        if (total == 0) {
            TextView buit = Elements.text(this, getString(R.string.gravacions_buit), 15, false);
            buit.setPadding(0, Elements.dp(this, 12), 0, 0);
            llista.addView(buit, 0);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        So.aturar();
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnEnrere) {
            finish();
            return;
        }
        for (int i = 0; i < noms.length; i++) {
            if (view == botonsOriginal[i]) {
                So.reproduir(this, audios[i]);
            } else if (view == botonsGravacio[i]) {
                So.reproduirFitxer(fitxers[i]);
            }
        }
        Joc.aparicio(view, 0);
    }
}
