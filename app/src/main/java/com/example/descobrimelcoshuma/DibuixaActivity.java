package com.example.descobrimelcoshuma;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class DibuixaActivity extends AppCompatActivity implements View.OnClickListener {

    private PissarraView pissarra;
    private ImageView[] eines = new ImageView[3];
    private CaixaCrayo[] colors = new CaixaCrayo[7];
    private int[] valorsColors = {
            R.color.pintura_negre, R.color.pintura_vermell, R.color.pintura_taronja, R.color.pintura_groc,
            R.color.pintura_verd, R.color.pintura_blau, R.color.pintura_lila
    };
    private View avisGuardat;

    private int casella;
    private int einaActual;
    private int colorActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dibuixa);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnEnrere = findViewById(R.id.btnEnrere);
        ImageView btnGuardar = findViewById(R.id.btnGuardar);
        ImageView einaPaperera = findViewById(R.id.einaPaperera);
        ImageView imgGuia = findViewById(R.id.imgGuia);
        TextView txtParaula = findViewById(R.id.txtParaula);
        pissarra = findViewById(R.id.pissarra);
        avisGuardat = findViewById(R.id.avisGuardat);

        eines[0] = findViewById(R.id.einaLlapis);
        eines[1] = findViewById(R.id.einaPinzell);
        eines[2] = findViewById(R.id.einaGoma);

        colors[0] = findViewById(R.id.colorNegre);
        colors[1] = findViewById(R.id.colorVermell);
        colors[2] = findViewById(R.id.colorTaronja);
        colors[3] = findViewById(R.id.colorGroc);
        colors[4] = findViewById(R.id.colorVerd);
        colors[5] = findViewById(R.id.colorBlau);
        colors[6] = findViewById(R.id.colorLila);

        btnEnrere.setOnClickListener(this);
        btnGuardar.setOnClickListener(this);
        einaPaperera.setOnClickListener(this);
        for (int i = 0; i < eines.length; i++) {
            eines[i].setOnClickListener(this);
        }
        for (int i = 0; i < colors.length; i++) {
            colors[i].setOnClickListener(this);
            Joc.aparicio(colors[i], 100 + i * 50);
        }

        Bundle container = getIntent().getExtras();
        casella = 1;
        if (container != null) {
            casella = container.getInt("casella", 1);
        }
        txtParaula.setText(DibuixaSeleccioActivity.PARAULES[casella - 1]);
        if (casella == 1) {
            imgGuia.setVisibility(View.VISIBLE);
        }

        File fitxer = Dades.fitxerDibuix(this, Dades.alumneActiu(this), casella);
        if (fitxer.exists()) {
            Bitmap guardat = BitmapFactory.decodeFile(fitxer.getAbsolutePath());
            if (guardat != null) {
                pissarra.carregar(guardat);
            }
        }

        triarEina(0);
        triarColor(0);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Dades.iniciarTemps();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Dades.aturarTemps(this);
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnEnrere) {
            finish();
        } else if (view.getId() == R.id.btnGuardar) {
            guardar();
        } else if (view.getId() == R.id.einaPaperera) {
            pissarra.animate().alpha(0).setDuration(150).withEndAction(new Runnable() {
                @Override
                public void run() {
                    pissarra.esborrarTot();
                    pissarra.animate().alpha(1).setDuration(150);
                }
            });
            view.startAnimation(AnimationUtils.loadAnimation(this, R.anim.tremolor));
        } else if (view.getId() == R.id.einaLlapis) {
            triarEina(0);
        } else if (view.getId() == R.id.einaPinzell) {
            triarEina(1);
        } else if (view.getId() == R.id.einaGoma) {
            triarEina(2);
        } else {
            for (int i = 0; i < colors.length; i++) {
                if (view.getId() == colors[i].getId()) {
                    triarColor(i);
                }
            }
        }
    }

    // Herramientas
    private void triarEina(int eina) {
        einaActual = eina;
        for (int i = 0; i < eines.length; i++) {
            if (i == eina) {
                eines[i].animate().translationY(-14).setInterpolator(new OvershootInterpolator()).setDuration(250);
            } else {
                eines[i].animate().translationY(0).setDuration(200);
            }
        }
        aplicarPinzell();
    }

    private void triarColor(int color) {
        colorActual = color;
        for (int i = 0; i < colors.length; i++) {
            colors[i].setSeleccionat(i == color);
        }
        Joc.aparicio(colors[color], 0);
        if (einaActual == 2) {
            triarEina(0);
        } else {
            aplicarPinzell();
        }
    }

    private void aplicarPinzell() {
        if (einaActual == 0) {
            pissarra.setColor(ContextCompat.getColor(this, valorsColors[colorActual]));
            pissarra.setGruix(5);
        } else if (einaActual == 1) {
            pissarra.setColor(ContextCompat.getColor(this, valorsColors[colorActual]));
            pissarra.setGruix(16);
        } else {
            pissarra.setGoma();
            pissarra.setGruix(28);
        }
    }

    // Guardar
    private void guardar() {
        Bitmap dibuix = pissarra.getDibuix();
        if (dibuix == null) {
            return;
        }
        File fitxer = Dades.fitxerDibuix(this, Dades.alumneActiu(this), casella);
        try {
            FileOutputStream sortida = new FileOutputStream(fitxer);
            dibuix.compress(Bitmap.CompressFormat.PNG, 100, sortida);
            sortida.close();
        } catch (IOException e) {
            Toast.makeText(this, getString(R.string.error_guardar), Toast.LENGTH_SHORT).show();
            return;
        }

        So.reproduir(this, R.raw.encert);
        avisGuardat.animate().cancel();
        avisGuardat.setAlpha(1);
        avisGuardat.setVisibility(View.VISIBLE);
        Joc.aparicio(avisGuardat, 0);
        avisGuardat.animate().alpha(0).setStartDelay(1300).setDuration(300).withEndAction(new Runnable() {
            @Override
            public void run() {
                avisGuardat.setVisibility(View.GONE);
            }
        });
    }
}
