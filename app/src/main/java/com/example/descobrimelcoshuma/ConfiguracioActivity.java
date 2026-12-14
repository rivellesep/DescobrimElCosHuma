package com.example.descobrimelcoshuma;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ConfiguracioActivity extends AppCompatActivity implements View.OnClickListener {

    private int[] valorsLimit = {0, 15, 30, 45, 60};
    private TextCrayo[] botonsLimit = new TextCrayo[5];
    private TextCrayo btnCatala;
    private TextCrayo btnAngles;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_configuracio);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Idioma.entrar(this);

        ImageView btnEnrere = findViewById(R.id.btnEnrere);
        TextView txtTempsAvui = findViewById(R.id.txtTempsAvui);
        TextCrayo btnCanviarPin = findViewById(R.id.btnCanviarPin);
        TextCrayo btnEsborrarProgres = findViewById(R.id.btnEsborrarProgres);
        SwitchCompat swNivells = findViewById(R.id.swNivells);
        btnCatala = findViewById(R.id.btnCatala);
        btnAngles = findViewById(R.id.btnAngles);
        botonsLimit[0] = findViewById(R.id.limit0);
        botonsLimit[1] = findViewById(R.id.limit15);
        botonsLimit[2] = findViewById(R.id.limit30);
        botonsLimit[3] = findViewById(R.id.limit45);
        botonsLimit[4] = findViewById(R.id.limit60);

        btnEnrere.setOnClickListener(this);
        btnCanviarPin.setOnClickListener(this);
        btnEsborrarProgres.setOnClickListener(this);
        btnCatala.setOnClickListener(this);
        btnAngles.setOnClickListener(this);
        for (int i = 0; i < botonsLimit.length; i++) {
            botonsLimit[i].setOnClickListener(this);
        }

        int alumne = Dades.alumneActiu(this);
        txtTempsAvui.setText(getString(R.string.temps_avui) + " " + (Dades.tempsDia(this, alumne, 0) / 60000) + " " + getString(R.string.minuts));
        btnEsborrarProgres.setText(getString(R.string.esborrar_progres) + " " + Dades.nomAlumne(this, alumne));

        String idioma = Dades.idioma(this);
        btnCatala.setSeleccionat(idioma.equals("ca"));
        btnAngles.setSeleccionat(idioma.equals("en"));
        marcarLimit(Dades.limitMinuts(this));

        swNivells.setChecked(Dades.nivellsDesbloquejats(this));
        swNivells.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton boto, boolean activat) {
                Dades.setNivellsDesbloquejats(ConfiguracioActivity.this, activat);
            }
        });
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnEnrere) {
            finish();
        } else if (view.getId() == R.id.btnCatala) {
            canviarIdioma("ca");
        } else if (view.getId() == R.id.btnAngles) {
            canviarIdioma("en");
        } else if (view.getId() == R.id.btnCanviarPin) {
            canviarPin();
        } else if (view.getId() == R.id.btnEsborrarProgres) {
            confirmarEsborrar();
        } else {
            for (int i = 0; i < botonsLimit.length; i++) {
                if (view.getId() == botonsLimit[i].getId()) {
                    Dades.setLimitMinuts(this, valorsLimit[i]);
                    marcarLimit(valorsLimit[i]);
                }
            }
        }
    }

    // Opciones
    private void marcarLimit(int minuts) {
        for (int i = 0; i < botonsLimit.length; i++) {
            botonsLimit[i].setSeleccionat(valorsLimit[i] == minuts);
        }
    }

    private void canviarIdioma(String idioma) {
        btnCatala.setSeleccionat(idioma.equals("ca"));
        btnAngles.setSeleccionat(idioma.equals("en"));
        Idioma.canviar(this, idioma, new Intent[]{new Intent(this, PerfilsActivity.class), new Intent(this, MenuActivity.class), new Intent(this, ZonaParesActivity.class), new Intent(this, ConfiguracioActivity.class)});
    }

    // Diálogos
    private void canviarPin() {
        final EditText edtPin = Pin.campPin(this);
        AlertDialog ad;
        ad = new AlertDialog.Builder(this).create();
        ad.setTitle(getString(R.string.canviar_pin));
        ad.setMessage(getString(R.string.pin_crear_text));
        ad.setView(edtPin);
        ad.setButton(AlertDialog.BUTTON_POSITIVE, getString(R.string.confirmar), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
                String pin = edtPin.getText().toString();
                if (pin.length() == 4) {
                    Dades.setPin(ConfiguracioActivity.this, pin);
                    Toast.makeText(ConfiguracioActivity.this, getString(R.string.pin_canviat), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ConfiguracioActivity.this, getString(R.string.pin_quatre_xifres), Toast.LENGTH_SHORT).show();
                }
            }
        });
        ad.setButton(AlertDialog.BUTTON_NEGATIVE, getString(R.string.cancelar), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
            }
        });
        ad.show();
        CrayoDrawable.estilitzar(ad);
    }

    private void confirmarEsborrar() {
        final int alumne = Dades.alumneActiu(this);
        AlertDialog ad;
        ad = new AlertDialog.Builder(this).create();
        ad.setTitle(getString(R.string.esborrar_progres_titol));
        ad.setMessage(getString(R.string.esborrar_progres_text) + " " + Dades.nomAlumne(this, alumne) + "?");
        ad.setButton(AlertDialog.BUTTON_POSITIVE, getString(R.string.esborrar), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
                Dades.esborrarProgres(ConfiguracioActivity.this, alumne);
                Toast.makeText(ConfiguracioActivity.this, getString(R.string.progres_esborrat), Toast.LENGTH_SHORT).show();
            }
        });
        ad.setButton(AlertDialog.BUTTON_NEGATIVE, getString(R.string.cancelar), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
            }
        });
        ad.show();
        CrayoDrawable.estilitzar(ad);
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration novaConfiguracio) {
        super.onConfigurationChanged(novaConfiguracio);
        Idioma.configuracioCanviada(this);
    }
}
