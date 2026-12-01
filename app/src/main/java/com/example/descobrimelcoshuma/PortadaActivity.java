package com.example.descobrimelcoshuma;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.os.LocaleListCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PortadaActivity extends AppCompatActivity implements View.OnClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!Dades.idiomaTriat(this)) {
            Dades.setIdiomaTriat(this);
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ca"));
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_portada);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ConstraintLayout main = findViewById(R.id.main);
        main.setOnClickListener(this);

        // Animaciones
        findViewById(R.id.txtTitol).startAnimation(AnimationUtils.loadAnimation(this, R.anim.flotar));
        findViewById(R.id.txtComencar).startAnimation(AnimationUtils.loadAnimation(this, R.anim.pols));
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.main) {
            Intent i = new Intent(PortadaActivity.this, MenuActivity.class);
            startActivity(i);
            finish();
        }
    }
}
