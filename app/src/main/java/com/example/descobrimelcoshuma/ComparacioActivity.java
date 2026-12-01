package com.example.descobrimelcoshuma;

import android.view.Gravity;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ComparacioActivity extends AppCompatActivity implements View.OnClickListener {

    private int[] titols = {R.string.titol_pronunciacio, R.string.titol_relaciona, R.string.titol_puzzle, R.string.titol_instruccions};
    private int[] colors = {R.color.joc_pronunciacio, R.color.joc_relaciona, R.color.joc_puzzle, R.color.joc_instruccions};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_comparacio);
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
        int nivellsCa = Dades.nivellsCompletats(this, alumne, "ca");
        int nivellsEn = Dades.nivellsCompletats(this, alumne, "en");
        txtSubtitol.setText(getString(R.string.alumne_actiu) + " " + Dades.nomAlumne(this, alumne) + "\n"
                + getString(R.string.comparacio_resum_ca) + " " + nivellsCa + "/12 · "
                + getString(R.string.comparacio_resum_en) + " " + nivellsEn + "/12");

        LinearLayout llegenda = Elements.fila(this);
        llegenda.setPadding(0, Elements.dp(this, 10), 0, 0);
        llegenda.addView(Elements.subratllat(this, getString(R.string.nom_catala), R.color.cera_groc));
        TextCrayo en = Elements.subratllat(this, getString(R.string.nom_angles), R.color.cera_blau);
        en.setLayoutParams(Elements.ajustat(this, 10, 0));
        llegenda.addView(en);
        llista.addView(llegenda);

        for (int j = 0; j < Dades.JOCS.length; j++) {
            String joc = Dades.JOCS[j];
            TargetaCrayo t = Elements.targeta(this, true);
            t.setGravity(Gravity.START);
            TextCrayo titol = Elements.subratllat(this, getString(titols[j]), colors[j]);
            t.addView(titol);

            afegirComparacio(t, getString(R.string.comparacio_nivells),
                    Dades.nivellsCompletats(this, alumne, "ca", joc), Dades.nivellsCompletats(this, alumne, "en", joc), 3, "/3");
            afegirComparacio(t, getString(R.string.comparacio_encerts),
                    percentatge(alumne, "ca", joc), percentatge(alumne, "en", joc), 100, "%");
            int partidesCa = Dades.partides(this, alumne, "ca", joc);
            int partidesEn = Dades.partides(this, alumne, "en", joc);
            afegirComparacio(t, getString(R.string.comparacio_partides),
                    partidesCa, partidesEn, Math.max(1, Math.max(partidesCa, partidesEn)), "");

            llista.addView(t);
            Joc.aparicio(t, 100 * j);
        }
    }

    private int percentatge(int alumne, String idioma, String joc) {
        int encerts = Dades.encerts(this, alumne, idioma, joc);
        int errors = Dades.errors(this, alumne, idioma, joc);
        if (encerts + errors == 0) {
            return 0;
        }
        return encerts * 100 / (encerts + errors);
    }

    // Barras
    private void afegirComparacio(TargetaCrayo t, String etiqueta, int valorCa, int valorEn, int maxim, String unitat) {
        TextView txt = Elements.text(this, etiqueta, 14, false);
        txt.setPadding(0, Elements.dp(this, 8), 0, Elements.dp(this, 2));
        t.addView(txt);
        t.addView(barra(valorCa, maxim, unitat, R.color.cera_groc));
        t.addView(barra(valorEn, maxim, unitat, R.color.cera_blau));
    }

    private LinearLayout barra(int valor, int maxim, String unitat, int color) {
        LinearLayout fila = Elements.fila(this);
        fila.setPadding(0, Elements.dp(this, 2), 0, Elements.dp(this, 2));

        CaixaCrayo barra = new CaixaCrayo(this);
        barra.getFons().setForma(CrayoDrawable.PASTILLA);
        barra.getFons().setRatllat(true);
        barra.getFons().setGruix(Elements.dp(this, 1.4f));
        barra.setColorFons(ContextCompat.getColor(this, color));
        int ample = Elements.dp(this, 22) + Elements.dp(this, 190) * Math.min(valor, maxim) / maxim;
        barra.setLayoutParams(new LinearLayout.LayoutParams(ample, Elements.dp(this, 20)));
        fila.addView(barra);

        TextView txt = Elements.text(this, valor + unitat, 14, true);
        txt.setPadding(Elements.dp(this, 8), 0, 0, 0);
        fila.addView(txt);
        return fila;
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnEnrere) {
            finish();
        }
    }
}
