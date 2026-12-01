package com.example.descobrimelcoshuma;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class NivellsActivity extends AppCompatActivity implements View.OnClickListener {

    private String joc;
    private TargetaCrayo[] botons = new TargetaCrayo[3];
    private ImageView[] estats = new ImageView[3];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_nivells);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnEnrere = findViewById(R.id.btnEnrere);
        ImageView btnInfo = findViewById(R.id.btnInfo);
        TextCrayo txtTitol = findViewById(R.id.txtTitol);
        TextView[] textos = {findViewById(R.id.txtNivell1), findViewById(R.id.txtNivell2), findViewById(R.id.txtNivell3)};
        botons[0] = findViewById(R.id.btnNivell1);
        botons[1] = findViewById(R.id.btnNivell2);
        botons[2] = findViewById(R.id.btnNivell3);
        estats[0] = findViewById(R.id.estatNivell1);
        estats[1] = findViewById(R.id.estatNivell2);
        estats[2] = findViewById(R.id.estatNivell3);

        btnEnrere.setOnClickListener(this);
        btnInfo.setOnClickListener(this);
        for (int i = 0; i < botons.length; i++) {
            botons[i].setOnClickListener(this);
        }

        Bundle container = getIntent().getExtras();
        joc = "pronunciacio";
        if (container != null) {
            joc = container.getString("joc", "pronunciacio");
        }

        int titol = R.string.titol_pronunciacio;
        int color = R.color.joc_pronunciacio;
        int[] noms = {R.string.nivell_cara, R.string.nivell_cos, R.string.nivell_tot_junt};
        if (joc.equals("relaciona")) {
            titol = R.string.titol_relaciona;
            color = R.color.joc_relaciona;
            noms = new int[]{R.string.nivell_facil, R.string.nivell_mitja, R.string.nivell_dificil};
        } else if (joc.equals("puzzle")) {
            titol = R.string.titol_puzzle;
            color = R.color.joc_puzzle;
            noms = new int[]{R.string.nivell_cara, R.string.nivell_cos, R.string.nivell_tot_el_cos};
        } else if (joc.equals("instruccions")) {
            titol = R.string.titol_instruccions;
            color = R.color.joc_instruccions;
            noms = new int[]{R.string.nivell_toca, R.string.nivell_moute, R.string.nivell_doble};
        }
        txtTitol.setText(titol);
        txtTitol.setColorFons(ContextCompat.getColor(this, color));
        for (int i = 0; i < 3; i++) {
            textos[i].setText(noms[i]);
        }

        // Animaciones
        txtTitol.startAnimation(AnimationUtils.loadAnimation(this, R.anim.aparicio));
        for (int i = 0; i < botons.length; i++) {
            Animation a = AnimationUtils.loadAnimation(this, R.anim.entrada);
            a.setStartOffset(150 + i * 120);
            botons[i].startAnimation(a);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        for (int i = 0; i < 3; i++) {
            int nivell = i + 1;
            if (Dades.nivellCompletat(this, joc, nivell)) {
                estats[i].setImageResource(R.drawable.check_verd);
                estats[i].setVisibility(View.VISIBLE);
                botons[i].setAlpha(1f);
            } else if (!Dades.nivellObert(this, joc, nivell)) {
                estats[i].setImageResource(R.drawable.ic_crayo_cadenat);
                estats[i].setVisibility(View.VISIBLE);
                botons[i].setAlpha(0.55f);
            } else {
                estats[i].setVisibility(View.INVISIBLE);
                botons[i].setAlpha(1f);
            }
        }
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnEnrere) {
            finish();
        } else if (view.getId() == R.id.btnInfo) {
            mostrarInfo();
        } else if (view.getId() == R.id.btnNivell1) {
            obrirJoc(1);
        } else if (view.getId() == R.id.btnNivell2) {
            obrirJoc(2);
        } else if (view.getId() == R.id.btnNivell3) {
            obrirJoc(3);
        }
    }

    // Navegación
    private void obrirJoc(int nivell) {
        if (Dades.nivellObert(this, joc, nivell)) {
            Joc.obrirNivell(this, joc, nivell);
        } else {
            botons[nivell - 1].startAnimation(AnimationUtils.loadAnimation(this, R.anim.tremolor));
            mostrarBloquejat();
        }
    }

    // Diálogo
    private void mostrarInfo() {
        int text = R.string.popup_pronunciacio;
        if (joc.equals("relaciona")) {
            text = R.string.popup_relaciona;
        } else if (joc.equals("puzzle")) {
            text = R.string.popup_puzzle;
        } else if (joc.equals("instruccions")) {
            text = R.string.popup_instruccions;
        }
        AlertDialog ad;
        ad = new AlertDialog.Builder(this).create();
        ad.setTitle(getString(R.string.com_es_juga));
        ad.setMessage(getString(text));
        ad.setButton(AlertDialog.BUTTON_POSITIVE, getString(R.string.dacord), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
            }
        });
        ad.show();
        CrayoDrawable.estilitzar(ad);
    }

    private void mostrarBloquejat() {
        AlertDialog ad;
        ad = new AlertDialog.Builder(this).create();
        ad.setTitle(getString(R.string.nivell_bloquejat_titol));
        ad.setMessage(getString(R.string.nivell_bloquejat_text));
        ad.setButton(AlertDialog.BUTTON_POSITIVE, getString(R.string.dacord), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
            }
        });
        ad.show();
        CrayoDrawable.estilitzar(ad);
    }
}
