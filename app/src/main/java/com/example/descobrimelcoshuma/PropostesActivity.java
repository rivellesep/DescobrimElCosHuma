package com.example.descobrimelcoshuma;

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

public class PropostesActivity extends AppCompatActivity implements View.OnClickListener {

    private int[] colors = {R.color.cera_rosa, R.color.cera_groc, R.color.cera_verd, R.color.cera_lila, R.color.cera_turquesa, R.color.cera_blau};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_propostes);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnEnrere = findViewById(R.id.btnEnrere);
        TextView txtSubtitol = findViewById(R.id.txtSubtitol);
        LinearLayout llista = findViewById(R.id.llista);

        btnEnrere.setOnClickListener(this);
        txtSubtitol.setText(R.string.propostes_intro);

        String[] titols = getResources().getStringArray(R.array.propostes_titol);
        String[] textos = getResources().getStringArray(R.array.propostes_text);
        for (int i = 0; i < titols.length; i++) {
            TargetaCrayo t = Elements.targeta(this, true);
            TextCrayo titol = Elements.subratllat(this, titols[i], colors[i % colors.length]);
            TextView text = Elements.text(this, textos[i], 14, false);
            text.setPadding(0, Elements.dp(this, 8), 0, 0);
            t.addView(titol);
            t.addView(text);
            llista.addView(t);
            Joc.aparicio(t, 80 * i);
        }
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnEnrere) {
            finish();
        }
    }
}
