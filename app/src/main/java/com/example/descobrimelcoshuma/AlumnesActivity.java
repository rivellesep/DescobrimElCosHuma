package com.example.descobrimelcoshuma;

import android.view.Gravity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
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

import java.util.ArrayList;

public class AlumnesActivity extends AppCompatActivity implements View.OnClickListener {

    private LinearLayout llista;
    private TextCrayo btnAfegir;
    private ArrayList<Integer> ids = new ArrayList<>();
    private ArrayList<TextCrayo> botonsJugar = new ArrayList<>();
    private ArrayList<TextCrayo> botonsEsborrar = new ArrayList<>();
    private ArrayList<TextCrayo> botonsEditar = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_alumnes);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnEnrere = findViewById(R.id.btnEnrere);
        TextView txtSubtitol = findViewById(R.id.txtSubtitol);
        llista = findViewById(R.id.llista);
        btnEnrere.setOnClickListener(this);
        txtSubtitol.setText(R.string.alumnes_intro);
    }

    @Override
    protected void onResume() {
        super.onResume();
        mostrarAlumnes();
    }

    // Lista
    private void mostrarAlumnes() {
        llista.removeAllViews();
        ids.clear();
        botonsJugar.clear();
        botonsEsborrar.clear();
        botonsEditar.clear();

        btnAfegir = Elements.boto(this, getString(R.string.afegir_alumne), R.color.cera_verd);
        LinearLayout.LayoutParams lp = Elements.ajustat(this, 0, 12);
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        btnAfegir.setLayoutParams(lp);
        btnAfegir.setOnClickListener(this);
        llista.addView(btnAfegir);

        ArrayList<Integer> alumnes = Dades.alumnes(this);
        int actiu = Dades.alumneActiu(this);
        for (int i = 0; i < alumnes.size(); i++) {
            int id = alumnes.get(i);
            ids.add(id);

            TargetaCrayo t = Elements.targeta(this, true);
            t.setGravity(Gravity.START);

            LinearLayout capcalera = Elements.fila(this);
            capcalera.addView(Elements.marcFoto(this, Perfils.imatge(this, id), 56));
            TextView nom = Elements.text(this, Dades.nomAlumne(this, id), 22, true);
            LinearLayout.LayoutParams lpNom = Elements.pes(1);
            lpNom.leftMargin = Elements.dp(this, 10);
            nom.setLayoutParams(lpNom);
            capcalera.addView(nom);
            if (id == actiu) {
                capcalera.addView(Elements.subratllat(this, getString(R.string.actiu), R.color.cera_verd));
            }
            t.addView(capcalera);

            String resum = getString(R.string.alumne_nivells_ca) + " " + Dades.nivellsCompletats(this, id, "ca") + "/12   "
                    + getString(R.string.alumne_nivells_en) + " " + Dades.nivellsCompletats(this, id, "en") + "/12\n"
                    + getString(R.string.alumne_dibuixos) + " " + Dades.dibuixosGuardats(this, id) + "/16   "
                    + getString(R.string.alumne_temps) + " " + Dades.minutsSetmana(this, id) + " " + getString(R.string.minuts);
            TextView txtResum = Elements.text(this, resum, 13.5f, false);
            txtResum.setPadding(0, Elements.dp(this, 6), 0, Elements.dp(this, 8));
            txtResum.setLineSpacing(0, 1.15f);
            t.addView(txtResum);

            LinearLayout botons = Elements.fila(this);
            TextCrayo jugar = Elements.boto(this, getString(R.string.fer_actiu), R.color.cera_groc);
            jugar.setOnClickListener(this);
            if (id == actiu) {
                jugar.setAlpha(0.4f);
                jugar.setClickable(false);
            }
            jugar.setLayoutParams(Elements.pes(1));
            botons.addView(jugar);
            TextCrayo editar = Elements.boto(this, getString(R.string.editar), R.color.cera_blau);
            LinearLayout.LayoutParams lpEditar = Elements.pes(1);
            lpEditar.leftMargin = Elements.dp(this, 6);
            editar.setLayoutParams(lpEditar);
            editar.setOnClickListener(this);
            botons.addView(editar);
            TextCrayo esborrar = Elements.boto(this, getString(R.string.esborrar), R.color.cera_rosa);
            LinearLayout.LayoutParams lpEsborrar = Elements.pes(1);
            lpEsborrar.leftMargin = Elements.dp(this, 6);
            esborrar.setLayoutParams(lpEsborrar);
            esborrar.setOnClickListener(this);
            if (alumnes.size() == 1) {
                esborrar.setAlpha(0.4f);
                esborrar.setClickable(false);
            }
            botons.addView(esborrar);
            t.addView(botons);

            botonsJugar.add(jugar);
            botonsEsborrar.add(esborrar);
            botonsEditar.add(editar);
            llista.addView(t);
            Joc.aparicio(t, 80 * i);
        }
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnEnrere) {
            finish();
            return;
        }
        if (view == btnAfegir) {
            obrirPerfil(-1);
            return;
        }
        for (int i = 0; i < ids.size(); i++) {
            if (view == botonsJugar.get(i)) {
                Dades.setAlumneActiu(this, ids.get(i));
                mostrarAlumnes();
            } else if (view == botonsEditar.get(i)) {
                obrirPerfil(ids.get(i));
            } else if (view == botonsEsborrar.get(i)) {
                confirmarEsborrar(ids.get(i));
            }
        }
    }

    // Navegación
    private void obrirPerfil(int id) {
        Intent i = new Intent(AlumnesActivity.this, PerfilActivity.class);
        i.putExtra("alumne", id);
        startActivity(i);
    }

    // Diálogo
    private void confirmarEsborrar(final int id) {
        AlertDialog ad;
        ad = new AlertDialog.Builder(this).create();
        ad.setTitle(getString(R.string.esborrar_alumne_titol));
        ad.setMessage(getString(R.string.esborrar_alumne_text) + " " + Dades.nomAlumne(this, id) + "?");
        ad.setButton(AlertDialog.BUTTON_POSITIVE, getString(R.string.esborrar), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
                Dades.esborrarAlumne(AlumnesActivity.this, id);
                mostrarAlumnes();
            }
        });
        ad.setButton(AlertDialog.BUTTON_NEGATIVE, getString(R.string.cancelar), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
            }
        });
        ad.show();
        CrayoDrawable.estilitzar(ad);
    }
}
