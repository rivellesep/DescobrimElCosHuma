package com.example.descobrimelcoshuma;

import androidx.core.content.res.ResourcesCompat;
import android.os.Bundle;
import android.view.Gravity;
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

public class InformeActivity extends AppCompatActivity implements View.OnClickListener {

    private String[] claus = {"cap", "espatlla", "pit", "colze", "panxa", "ma", "cuixa", "turmell", "coll", "brac", "genoll", "peu"};
    private int[] noms = {
            R.string.paraula_cap, R.string.paraula_espatlla, R.string.paraula_pit, R.string.paraula_colze,
            R.string.paraula_panxa, R.string.paraula_ma, R.string.paraula_cuixa, R.string.paraula_turmell,
            R.string.paraula_coll, R.string.paraula_brac, R.string.paraula_genoll, R.string.paraula_peu
    };
    private int[] colorsBarres = {R.color.cera_rosa, R.color.cera_taronja, R.color.cera_groc, R.color.cera_verd, R.color.cera_turquesa, R.color.cera_blau, R.color.cera_lila};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_informe);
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
        txtSubtitol.setText(getString(R.string.alumne_actiu) + " " + Dades.nomAlumne(this, alumne));

        llista.addView(targetaTemps(alumne));
        llista.addView(targetaPartides(alumne));
        llista.addView(targetaParts(alumne));
        for (int i = 0; i < llista.getChildCount(); i++) {
            Joc.aparicio(llista.getChildAt(i), 120 * i);
        }
    }

    // Tiempo
    private TargetaCrayo targetaTemps(int alumne) {
        TargetaCrayo t = Elements.targeta(this, true);
        t.addView(Elements.subratllat(this, getString(R.string.informe_temps), R.color.cera_lila));

        String[] dies = getResources().getStringArray(R.array.dies_curts);
        int[] minuts = new int[7];
        int maxim = 1;
        int total = 0;
        for (int i = 0; i < 7; i++) {
            minuts[i] = (int) (Dades.tempsDia(this, alumne, 6 - i) / 60000);
            maxim = Math.max(maxim, minuts[i]);
            total += minuts[i];
        }

        LinearLayout grafic = Elements.fila(this);
        grafic.setGravity(Gravity.BOTTOM);
        grafic.setPadding(0, Elements.dp(this, 12), 0, 0);
        for (int i = 0; i < 7; i++) {
            LinearLayout columna = new LinearLayout(this);
            columna.setOrientation(LinearLayout.VERTICAL);
            columna.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
            columna.setLayoutParams(Elements.pes(1));

            TextView valor = Elements.text(this, String.valueOf(minuts[i]), 12, false);
            columna.addView(valor);

            CaixaCrayo barra = new CaixaCrayo(this);
            barra.getFons().setRatllat(true);
            barra.getFons().setRadi(Elements.dp(this, 4));
            barra.getFons().setGruix(Elements.dp(this, 1.5f));
            barra.setColorFons(ContextCompat.getColor(this, colorsBarres[i]));
            int alt = Elements.dp(this, 6) + Elements.dp(this, 110) * minuts[i] / maxim;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Elements.dp(this, 28), alt);
            lp.topMargin = Elements.dp(this, 2);
            barra.setLayoutParams(lp);
            columna.addView(barra);

            TextView dia = Elements.text(this, dies[Dades.diaSetmana(6 - i) - 1], 13, true);
            dia.setPadding(0, Elements.dp(this, 4), 0, 0);
            columna.addView(dia);

            grafic.addView(columna);
        }
        t.addView(grafic);

        TextView resum = Elements.text(this, getString(R.string.informe_total_minuts) + " " + total + " " + getString(R.string.minuts), 14, false);
        resum.setPadding(0, Elements.dp(this, 10), 0, 0);
        t.addView(resum);
        return t;
    }

    // Partidas
    private TargetaCrayo targetaPartides(int alumne) {
        TargetaCrayo t = Elements.targeta(this, true);
        t.addView(Elements.subratllat(this, getString(R.string.informe_partides), R.color.cera_groc));

        int partides = 0;
        int encerts = 0;
        int errors = 0;
        for (int i = 0; i < 7; i++) {
            partides += Dades.valorDia(this, alumne, i, "partides");
            encerts += Dades.valorDia(this, alumne, i, "encerts");
            errors += Dades.valorDia(this, alumne, i, "errors");
        }

        LinearLayout fila = Elements.fila(this);
        fila.setPadding(0, Elements.dp(this, 10), 0, 0);
        fila.addView(xifra(partides, R.string.informe_jugades, R.color.cera_blau));
        fila.addView(xifra(encerts, R.string.informe_encerts, R.color.cera_verd));
        fila.addView(xifra(errors, R.string.informe_errors, R.color.cera_rosa));
        t.addView(fila);
        return t;
    }

    private LinearLayout xifra(int valor, int etiqueta, int color) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setGravity(Gravity.CENTER_HORIZONTAL);
        c.setLayoutParams(Elements.pes(1));

        TextCrayo numero = new TextCrayo(this);
        numero.setText(String.valueOf(valor));
        numero.setTextSize(22);
        numero.setGravity(Gravity.CENTER);
        numero.setTextColor(ContextCompat.getColor(this, R.color.fosc));
        numero.setTypeface(ResourcesCompat.getFont(this, R.font.comic_neue_bold_italic));
        numero.getFons().setForma(CrayoDrawable.CERCLE);
        numero.getFons().setRatllat(true);
        numero.setColorFons(ContextCompat.getColor(this, color));
        numero.setLayoutParams(new LinearLayout.LayoutParams(Elements.dp(this, 58), Elements.dp(this, 58)));
        c.addView(numero);

        TextView txt = Elements.text(this, getString(etiqueta), 13, false);
        txt.setPadding(0, Elements.dp(this, 4), 0, 0);
        c.addView(txt);
        return c;
    }

    // Partes difíciles
    private TargetaCrayo targetaParts(int alumne) {
        TargetaCrayo t = Elements.targeta(this, true);
        t.addView(Elements.subratllat(this, getString(R.string.informe_parts), R.color.cera_rosa));

        int[] errors = new int[claus.length];
        for (int i = 0; i < claus.length; i++) {
            errors[i] = Dades.errorsPart(this, alumne, claus[i]);
        }

        int mostrades = 0;
        for (int vegada = 0; vegada < 3; vegada++) {
            int millor = -1;
            for (int i = 0; i < claus.length; i++) {
                if (errors[i] > 0 && (millor == -1 || errors[i] > errors[millor])) {
                    millor = i;
                }
            }
            if (millor == -1) {
                break;
            }
            TextView linia = Elements.text(this, (vegada + 1) + ". " + getString(noms[millor]) + "  (" + errors[millor] + " " + getString(R.string.informe_errors_curt) + ")", 17, true);
            linia.setPadding(0, Elements.dp(this, 8), 0, 0);
            t.addView(linia);
            errors[millor] = 0;
            mostrades++;
        }
        if (mostrades == 0) {
            TextView buit = Elements.text(this, getString(R.string.informe_sense_errors), 14, false);
            buit.setPadding(0, Elements.dp(this, 8), 0, 0);
            t.addView(buit);
        }
        return t;
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnEnrere) {
            finish();
        }
    }
}
