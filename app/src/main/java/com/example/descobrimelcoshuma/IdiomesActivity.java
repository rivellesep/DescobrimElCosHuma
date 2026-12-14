package com.example.descobrimelcoshuma;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class IdiomesActivity extends AppCompatActivity implements View.OnClickListener {

    private TextCrayo btnCatala;
    private TextCrayo btnAngles;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_idiomes);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Idioma.entrar(this);

        ImageView btnEnrere = findViewById(R.id.btnEnrere);
        btnCatala = findViewById(R.id.btnCatala);
        btnAngles = findViewById(R.id.btnAngles);

        btnEnrere.setOnClickListener(this);
        btnCatala.setOnClickListener(this);
        btnAngles.setOnClickListener(this);

        marcarIdioma(Dades.idioma(this));

        // Animaciones
        Joc.aparicio(btnCatala, 100);
        Joc.aparicio(btnAngles, 250);
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnEnrere) {
            finish();
        } else if (view.getId() == R.id.btnCatala) {
            canviarIdioma("ca");
        } else if (view.getId() == R.id.btnAngles) {
            canviarIdioma("en");
        }
    }

    // Idioma
    private void marcarIdioma(String idioma) {
        btnCatala.setSeleccionat(idioma.equals("ca"));
        btnAngles.setSeleccionat(idioma.equals("en"));
    }

    private void canviarIdioma(String idioma) {
        marcarIdioma(idioma);
        Idioma.canviar(this, idioma, new Intent[]{new Intent(this, PerfilsActivity.class), new Intent(this, MenuActivity.class), new Intent(this, IdiomesActivity.class)});
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration novaConfiguracio) {
        super.onConfigurationChanged(novaConfiguracio);
        Idioma.configuracioCanviada(this);
    }
}
