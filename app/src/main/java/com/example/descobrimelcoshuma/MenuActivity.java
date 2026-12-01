package com.example.descobrimelcoshuma;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MenuActivity extends AppCompatActivity implements View.OnClickListener {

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

        btnPronunciacio.setOnClickListener(this);
        btnRelaciona.setOnClickListener(this);
        btnDibuixa.setOnClickListener(this);
        btnPuzzle.setOnClickListener(this);
        btnInstruccions.setOnClickListener(this);
        btnFamilia.setOnClickListener(this);
        btnAjustos.setOnClickListener(this);

        // Animaciones
        findViewById(R.id.imgTitol).startAnimation(AnimationUtils.loadAnimation(this, R.anim.entrada));
        ImageView[] activitats = {btnPronunciacio, btnRelaciona, btnDibuixa, btnPuzzle, btnInstruccions};
        for (int i = 0; i < activitats.length; i++) {
            Animation a = AnimationUtils.loadAnimation(this, R.anim.aparicio);
            a.setStartOffset(150 + i * 90);
            activitats[i].startAnimation(a);
        }
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnPronunciacio) {
            Intent i = new Intent(MenuActivity.this, NivellsPronunciacioActivity.class);
            startActivity(i);
        } else if (view.getId() == R.id.btnRelaciona) {
            Intent i = new Intent(MenuActivity.this, NivellsRelacionaActivity.class);
            startActivity(i);
        } else if (view.getId() == R.id.btnDibuixa) {
            Intent i = new Intent(MenuActivity.this, DibuixaSeleccioActivity.class);
            startActivity(i);
        } else if (view.getId() == R.id.btnPuzzle) {
            Intent i = new Intent(MenuActivity.this, NivellsPuzzleActivity.class);
            startActivity(i);
        } else if (view.getId() == R.id.btnInstruccions) {
            Intent i = new Intent(MenuActivity.this, NivellsInstruccionsActivity.class);
            startActivity(i);
        } else if (view.getId() == R.id.btnFamilia) {
            mostrarContrasenya();
        } else if (view.getId() == R.id.btnAjustos) {
            Intent i = new Intent(MenuActivity.this, IdiomesActivity.class);
            startActivity(i);
        }
    }

    // Diálogo
    private void mostrarContrasenya() {
        AlertDialog ad;
        ad = new AlertDialog.Builder(this).create();
        ad.setTitle(getString(R.string.contrasenya));
        EditText edtContrasenya = new EditText(this);
        ad.setView(edtContrasenya);
        ad.setButton(AlertDialog.BUTTON_POSITIVE, getString(R.string.confirmar), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
                Intent i = new Intent(MenuActivity.this, ZonaParesActivity.class);
                startActivity(i);
            }
        });
        ad.show();
    }
}
