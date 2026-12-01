package com.example.descobrimelcoshuma;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class NivellsInstruccionsActivity extends AppCompatActivity implements View.OnClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_nivells_instruccions);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnEnrere = findViewById(R.id.btnEnrere);
        ImageView btnInfo = findViewById(R.id.btnInfo);
        FrameLayout btnNivell1 = findViewById(R.id.btnNivell1);
        FrameLayout btnNivell2 = findViewById(R.id.btnNivell2);
        FrameLayout btnNivell3 = findViewById(R.id.btnNivell3);

        btnEnrere.setOnClickListener(this);
        btnInfo.setOnClickListener(this);
        btnNivell1.setOnClickListener(this);
        btnNivell2.setOnClickListener(this);
        btnNivell3.setOnClickListener(this);

        // Animaciones
        findViewById(R.id.imgTitol).startAnimation(AnimationUtils.loadAnimation(this, R.anim.aparicio));
        FrameLayout[] nivells = {btnNivell1, btnNivell2, btnNivell3};
        for (int i = 0; i < nivells.length; i++) {
            Animation a = AnimationUtils.loadAnimation(this, R.anim.entrada);
            a.setStartOffset(150 + i * 120);
            nivells[i].startAnimation(a);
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
        Intent i = new Intent(NivellsInstruccionsActivity.this, InstruccionsActivity.class);
        i.putExtra("nivell", nivell);
        startActivity(i);
    }

    // Diálogo
    private void mostrarInfo() {
        AlertDialog ad;
        ad = new AlertDialog.Builder(this).create();
        ad.setTitle(getString(R.string.com_es_juga));
        ad.setMessage(getString(R.string.popup_instruccions));
        ad.setButton(AlertDialog.BUTTON_POSITIVE, getString(R.string.dacord), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
            }
        });
        ad.show();
    }
}
