package com.example.descobrimelcoshuma;

import android.animation.AnimatorInflater;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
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

import java.util.ArrayList;

public class PerfilsActivity extends AppCompatActivity implements View.OnClickListener {

    private LinearLayout llista;
    private ArrayList<Integer> ids = new ArrayList<>();
    private ArrayList<View> targetes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_perfils);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        llista = findViewById(R.id.llista);
        View btnGestionar = findViewById(R.id.btnGestionar);
        btnGestionar.setOnClickListener(this);

        Joc.aparicio(findViewById(R.id.txtTitol), 0);
    }

    @Override
    protected void onResume() {
        super.onResume();
        mostrarPerfils();
    }

    // Perfiles
    private void mostrarPerfils() {
        llista.removeAllViews();
        ids.clear();
        targetes.clear();

        ArrayList<Integer> alumnes = Dades.alumnes(this);
        LinearLayout fila = null;
        for (int i = 0; i < alumnes.size(); i++) {
            int id = alumnes.get(i);
            if (fila == null || fila.getChildCount() == 2) {
                fila = Elements.fila(this);
                fila.setGravity(Gravity.CENTER_HORIZONTAL);
                llista.addView(fila);
            }

            TargetaCrayo t = Elements.targeta(this, true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Elements.dp(this, 150), ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = Elements.dp(this, 16);
            lp.leftMargin = fila.getChildCount() == 0 ? 0 : Elements.dp(this, 16);
            t.setLayoutParams(lp);
            t.setClickable(true);
            t.setFocusable(true);
            t.setStateListAnimator(AnimatorInflater.loadStateListAnimator(this, R.animator.boto_pulsat));
            t.setOnClickListener(this);

            t.addView(Elements.marcFoto(this, Perfils.imatge(this, id), 108));

            TextView nom = Elements.text(this, Dades.nomAlumne(this, id), 22, true);
            nom.setGravity(Gravity.CENTER);
            nom.setMaxLines(1);
            nom.setPadding(0, Elements.dp(this, 8), 0, 0);
            t.addView(nom);

            fila.addView(t);
            ids.add(id);
            targetes.add(t);
            Joc.aparicio(t, 100 + 90 * i);
        }
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnGestionar) {
            Pin.demanar(this, new Runnable() {
                @Override
                public void run() {
                    Intent i = new Intent(PerfilsActivity.this, AlumnesActivity.class);
                    startActivity(i);
                }
            });
            return;
        }
        for (int i = 0; i < targetes.size(); i++) {
            if (view == targetes.get(i)) {
                Dades.setAlumneActiu(this, ids.get(i));
                So.reproduir(this, R.raw.encert);
                Intent intent = new Intent(PerfilsActivity.this, MenuActivity.class);
                startActivity(intent);
            }
        }
    }
}
