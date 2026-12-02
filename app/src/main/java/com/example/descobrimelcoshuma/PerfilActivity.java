package com.example.descobrimelcoshuma;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PerfilActivity extends AppCompatActivity implements View.OnClickListener {

    private static final int TRIAR_FOTO = 321;

    private CaixaCrayo[] avatars = new CaixaCrayo[8];
    private ImageView imgPerfil;
    private EditText edtNom;

    private int alumne;
    private boolean primer;
    private int avatarTriat;
    private Bitmap fotoNova;
    private boolean teFoto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_perfil);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnEnrere = findViewById(R.id.btnEnrere);
        TextCrayo txtTitol = findViewById(R.id.txtTitol);
        TextView txtBenvinguda = findViewById(R.id.txtBenvinguda);
        TextView btnFoto = findViewById(R.id.btnFoto);
        TextView btnDesar = findViewById(R.id.btnDesar);
        imgPerfil = findViewById(R.id.imgPerfil);
        edtNom = findViewById(R.id.edtNom);

        avatars[0] = findViewById(R.id.avatar1);
        avatars[1] = findViewById(R.id.avatar2);
        avatars[2] = findViewById(R.id.avatar3);
        avatars[3] = findViewById(R.id.avatar4);
        avatars[4] = findViewById(R.id.avatar5);
        avatars[5] = findViewById(R.id.avatar6);
        avatars[6] = findViewById(R.id.avatar7);
        avatars[7] = findViewById(R.id.avatar8);

        btnEnrere.setOnClickListener(this);
        btnFoto.setOnClickListener(this);
        btnDesar.setOnClickListener(this);
        for (int i = 0; i < avatars.length; i++) {
            avatars[i].setOnClickListener(this);
        }

        CrayoDrawable fonsNom = new CrayoDrawable();
        fonsNom.setColorFons(ContextCompat.getColor(this, R.color.paper));
        fonsNom.setRadi(Elements.dp(this, 16));
        edtNom.setBackground(fonsNom);

        Bundle container = getIntent().getExtras();
        alumne = -1;
        primer = false;
        if (container != null) {
            alumne = container.getInt("alumne", -1);
            primer = container.getBoolean("primer", false);
        }

        if (primer) {
            btnEnrere.setVisibility(View.INVISIBLE);
            txtBenvinguda.setVisibility(View.VISIBLE);
        }

        if (alumne != -1) {
            txtTitol.setText(R.string.editar_perfil);
            edtNom.setText(Dades.nomAlumne(this, alumne));
            avatarTriat = Dades.avatar(this, alumne);
            teFoto = Dades.fitxerFoto(this, alumne).exists();
            imgPerfil.setImageDrawable(Perfils.imatge(this, alumne));
            if (!teFoto) {
                marcarAvatar(avatarTriat);
            }
        } else {
            avatarTriat = 0;
            if (Dades.hiHaAlumnes(this)) {
                avatarTriat = Dades.alumnes(this).size() % avatars.length;
            }
            triarAvatar(avatarTriat);
        }

        Joc.aparicio(imgPerfil, 100);
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnEnrere) {
            finish();
        } else if (view.getId() == R.id.btnFoto) {
            Intent i = new Intent(Intent.ACTION_GET_CONTENT);
            i.setType("image/*");
            startActivityForResult(i, TRIAR_FOTO);
        } else if (view.getId() == R.id.btnDesar) {
            desar();
        } else {
            for (int i = 0; i < avatars.length; i++) {
                if (view.getId() == avatars[i].getId()) {
                    triarAvatar(i);
                }
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case TRIAR_FOTO:
                if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                    Bitmap foto = Perfils.carregarFoto(this, data.getData());
                    if (foto != null) {
                        fotoNova = foto;
                        teFoto = true;
                        imgPerfil.setImageDrawable(Perfils.rodona(this, foto));
                        Joc.aparicio(imgPerfil, 0);
                        marcarAvatar(-1);
                    } else {
                        Toast.makeText(this, getString(R.string.error_foto), Toast.LENGTH_SHORT).show();
                    }
                }
                break;
        }
    }

    // Avatar
    private void triarAvatar(int index) {
        avatarTriat = index;
        fotoNova = null;
        teFoto = false;
        imgPerfil.setImageResource(Perfils.AVATARS[index]);
        Joc.aparicio(imgPerfil, 0);
        marcarAvatar(index);
    }

    private void marcarAvatar(int index) {
        for (int i = 0; i < avatars.length; i++) {
            avatars[i].setSeleccionat(i == index);
        }
    }

    // Guardar
    private void desar() {
        String nom = edtNom.getText().toString().trim();
        if (nom.isEmpty()) {
            edtNom.startAnimation(AnimationUtils.loadAnimation(this, R.anim.tremolor));
            Toast.makeText(this, getString(R.string.perfil_sense_nom), Toast.LENGTH_SHORT).show();
            return;
        }

        if (alumne == -1) {
            alumne = Dades.afegirAlumne(this, nom, avatarTriat);
        } else {
            Dades.setNomAlumne(this, alumne, nom);
            Dades.setAvatar(this, alumne, avatarTriat);
        }

        if (fotoNova != null) {
            Perfils.desarFoto(this, alumne, fotoNova);
        } else if (!teFoto) {
            Dades.fitxerFoto(this, alumne).delete();
        }

        if (primer) {
            Dades.setAlumneActiu(this, alumne);
            Intent i = new Intent(PerfilActivity.this, PerfilsActivity.class);
            startActivity(i);
        }
        finish();
    }
}
