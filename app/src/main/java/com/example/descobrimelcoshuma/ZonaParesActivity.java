package com.example.descobrimelcoshuma;

import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ZonaParesActivity extends AppCompatActivity implements View.OnClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_zona_pares);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnEnrere = findViewById(R.id.btnEnrere);
        LinearLayout llistaTargetes = findViewById(R.id.llistaTargetes);

        btnEnrere.setOnClickListener(this);

        // Animaciones
        findViewById(R.id.txtTitol).startAnimation(AnimationUtils.loadAnimation(this, R.anim.aparicio));
        for (int i = 0; i < llistaTargetes.getChildCount(); i++) {
            Animation a = AnimationUtils.loadAnimation(this, R.anim.pujar);
            a.setStartOffset(100 + i * 110);
            llistaTargetes.getChildAt(i).startAnimation(a);
        }
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnEnrere) {
            finish();
        }
    }
}
