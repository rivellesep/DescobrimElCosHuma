package com.example.descobrimelcoshuma;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.util.ArrayList;

public class GaleriaActivity extends AppCompatActivity implements View.OnClickListener {

    private ArrayList<TargetaCrayo> targetes = new ArrayList<>();
    private ArrayList<Bitmap> imatges = new ArrayList<>();
    private ArrayList<String> paraules = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_galeria);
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

        LinearLayout fila = null;
        for (int i = 0; i < 16; i++) {
            File fitxer = Dades.fitxerDibuix(this, alumne, i + 1);
            if (!fitxer.exists()) {
                continue;
            }
            Bitmap imatge = BitmapFactory.decodeFile(fitxer.getAbsolutePath());
            if (imatge == null) {
                continue;
            }
            if (fila == null || fila.getChildCount() == 2) {
                fila = Elements.fila(this);
                llista.addView(fila);
            }
            String paraula = getString(DibuixaSeleccioActivity.PARAULES[i]);

            TargetaCrayo t = Elements.targeta(this, true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            lp.topMargin = Elements.dp(this, 12);
            lp.leftMargin = fila.getChildCount() == 0 ? 0 : Elements.dp(this, 10);
            t.setLayoutParams(lp);
            t.setClickable(true);
            t.setOnClickListener(this);

            ImageView img = new ImageView(this);
            img.setImageBitmap(imatge);
            img.setBackgroundColor(Color.WHITE);
            img.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Elements.dp(this, 150)));
            t.addView(img);

            TextView txt = Elements.text(this, paraula, 18, true);
            txt.setPadding(0, Elements.dp(this, 6), 0, 0);
            t.addView(txt);

            fila.addView(t);
            targetes.add(t);
            imatges.add(imatge);
            paraules.add(paraula);
            Joc.aparicio(t, 70 * targetes.size());
        }

        if (targetes.isEmpty()) {
            TextView buit = Elements.text(this, getString(R.string.galeria_buit), 15, false);
            buit.setPadding(0, Elements.dp(this, 16), 0, 0);
            llista.addView(buit);
        }
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnEnrere) {
            finish();
            return;
        }
        for (int i = 0; i < targetes.size(); i++) {
            if (view == targetes.get(i)) {
                mostrarGran(i);
            }
        }
    }

    // Diálogo
    private void mostrarGran(int index) {
        ImageView img = new ImageView(this);
        img.setImageBitmap(imatges.get(index));
        img.setAdjustViewBounds(true);
        img.setBackgroundColor(Color.WHITE);

        AlertDialog ad;
        ad = new AlertDialog.Builder(this).create();
        ad.setTitle(paraules.get(index));
        ad.setView(img);
        ad.setButton(AlertDialog.BUTTON_POSITIVE, getString(R.string.dacord), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
            }
        });
        ad.show();
        CrayoDrawable.estilitzar(ad);
    }
}
