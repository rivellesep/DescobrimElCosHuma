package com.example.descobrimelcoshuma;

import android.graphics.Color;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Base de totes les pantalles: fons de pantalla complet (edge-to-edge) amb
 * icones fosques a les barres del sistema. Els layouts fan servir
 * android:fitsSystemWindows="true" (estil @style/Pantalla) per no quedar a sota.
 */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this,
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
        super.onCreate(savedInstanceState);
    }
}
