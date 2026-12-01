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
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class DibuixaSeleccioActivity extends AppCompatActivity implements View.OnClickListener {

    private int[] paraules = {
            R.string.paraula_cara, R.string.paraula_ma, R.string.paraula_peu, R.string.paraula_ull,
            R.string.paraula_nas, R.string.paraula_boca, R.string.paraula_orella, R.string.paraula_cap,
            R.string.paraula_brac, R.string.paraula_cama, R.string.paraula_dit, R.string.paraula_panxa,
            R.string.paraula_dents, R.string.paraula_cabell, R.string.paraula_genoll, R.string.paraula_llengua
    };

    private FrameLayout[] caselles = new FrameLayout[16];
    private TextView[] textos = new TextView[16];
    private ImageView[] checks = new ImageView[16];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dibuixa_seleccio);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnEnrere = findViewById(R.id.btnEnrere);
        ImageView btnInfo = findViewById(R.id.btnInfo);

        caselles[0] = findViewById(R.id.casella1);
        caselles[1] = findViewById(R.id.casella2);
        caselles[2] = findViewById(R.id.casella3);
        caselles[3] = findViewById(R.id.casella4);
        caselles[4] = findViewById(R.id.casella5);
        caselles[5] = findViewById(R.id.casella6);
        caselles[6] = findViewById(R.id.casella7);
        caselles[7] = findViewById(R.id.casella8);
        caselles[8] = findViewById(R.id.casella9);
        caselles[9] = findViewById(R.id.casella10);
        caselles[10] = findViewById(R.id.casella11);
        caselles[11] = findViewById(R.id.casella12);
        caselles[12] = findViewById(R.id.casella13);
        caselles[13] = findViewById(R.id.casella14);
        caselles[14] = findViewById(R.id.casella15);
        caselles[15] = findViewById(R.id.casella16);

        textos[0] = findViewById(R.id.txtCasella1);
        textos[1] = findViewById(R.id.txtCasella2);
        textos[2] = findViewById(R.id.txtCasella3);
        textos[3] = findViewById(R.id.txtCasella4);
        textos[4] = findViewById(R.id.txtCasella5);
        textos[5] = findViewById(R.id.txtCasella6);
        textos[6] = findViewById(R.id.txtCasella7);
        textos[7] = findViewById(R.id.txtCasella8);
        textos[8] = findViewById(R.id.txtCasella9);
        textos[9] = findViewById(R.id.txtCasella10);
        textos[10] = findViewById(R.id.txtCasella11);
        textos[11] = findViewById(R.id.txtCasella12);
        textos[12] = findViewById(R.id.txtCasella13);
        textos[13] = findViewById(R.id.txtCasella14);
        textos[14] = findViewById(R.id.txtCasella15);
        textos[15] = findViewById(R.id.txtCasella16);

        checks[0] = findViewById(R.id.checkCasella1);
        checks[1] = findViewById(R.id.checkCasella2);
        checks[2] = findViewById(R.id.checkCasella3);
        checks[3] = findViewById(R.id.checkCasella4);
        checks[4] = findViewById(R.id.checkCasella5);
        checks[5] = findViewById(R.id.checkCasella6);
        checks[6] = findViewById(R.id.checkCasella7);
        checks[7] = findViewById(R.id.checkCasella8);
        checks[8] = findViewById(R.id.checkCasella9);
        checks[9] = findViewById(R.id.checkCasella10);
        checks[10] = findViewById(R.id.checkCasella11);
        checks[11] = findViewById(R.id.checkCasella12);
        checks[12] = findViewById(R.id.checkCasella13);
        checks[13] = findViewById(R.id.checkCasella14);
        checks[14] = findViewById(R.id.checkCasella15);
        checks[15] = findViewById(R.id.checkCasella16);

        btnEnrere.setOnClickListener(this);
        btnInfo.setOnClickListener(this);
        for (int i = 0; i < caselles.length; i++) {
            textos[i].setText(paraules[i]);
            caselles[i].setOnClickListener(this);
            Animation a = AnimationUtils.loadAnimation(this, R.anim.aparicio);
            a.setStartOffset(i * 40);
            caselles[i].startAnimation(a);
        }
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnEnrere) {
            finish();
        } else if (view.getId() == R.id.btnInfo) {
            mostrarInfo();
        } else {
            for (int i = 0; i < caselles.length; i++) {
                if (view.getId() == caselles[i].getId()) {
                    obrirDibuix(i + 1);
                }
            }
        }
    }

    // Navegación
    private void obrirDibuix(int casella) {
        Intent i = new Intent(DibuixaSeleccioActivity.this, DibuixaActivity.class);
        i.putExtra("casella", casella);
        i.putExtra("paraula", getString(paraules[casella - 1]));
        startActivityForResult(i, 123);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case 123:
                if (resultCode == RESULT_OK && data != null) {
                    int casella = data.getIntExtra("casella", 0);
                    if (casella > 0) {
                        checks[casella - 1].setVisibility(View.VISIBLE);
                        checks[casella - 1].startAnimation(AnimationUtils.loadAnimation(this, R.anim.estrella));
                    }
                }
                break;
        }
    }

    // Diálogo
    private void mostrarInfo() {
        AlertDialog ad;
        ad = new AlertDialog.Builder(this).create();
        ad.setTitle(getString(R.string.com_es_juga));
        ad.setMessage(getString(R.string.popup_dibuixa));
        ad.setButton(AlertDialog.BUTTON_POSITIVE, getString(R.string.dacord), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
            }
        });
        ad.show();
    }
}
