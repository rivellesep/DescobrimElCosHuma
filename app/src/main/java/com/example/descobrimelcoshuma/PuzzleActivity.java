package com.example.descobrimelcoshuma;

import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Collections;

public class PuzzleActivity extends AppCompatActivity implements View.OnClickListener, View.OnTouchListener {

    private int[] imatgesPeces = {
            R.drawable.peca_f1_c1, R.drawable.peca_f1_c2,
            R.drawable.peca_f2_c1, R.drawable.peca_f2_c2,
            R.drawable.peca_f3_c1, R.drawable.peca_f3_c2,
            R.drawable.peca_f4_c1, R.drawable.peca_f4_c2,
            R.drawable.peca_f5_c1, R.drawable.peca_f5_c2
    };
    private String[] partsFiles = {"cap", "pit", "panxa", "cuixa", "turmell"};
    private float[] rotacions = {6, -4};

    private CaixaCrayo[] forats = new CaixaCrayo[10];
    private boolean[] omplerts = new boolean[10];
    private CaixaCrayo[] peces = new CaixaCrayo[2];
    private ImageView[] imatgesSafata = new ImageView[2];
    private int[] pecaDeSafata = {-1, -1};
    private ArrayList<Integer> pendents = new ArrayList<>();

    private TextView txtComptador;
    private FrameLayout blocSafata;

    private int nivell;
    private int total;
    private int encerts;
    private int errors;
    private float iniciX;
    private float iniciY;
    private int colorForat;
    private int colorForatActiu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_puzzle);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnEnrere = findViewById(R.id.btnEnrere);
        TextView btnTornarAJugar = findViewById(R.id.btnTornarAJugar);
        TextView btnSeguentNivell = findViewById(R.id.btnSeguentNivell);
        TextView txtMoltBeDetall = findViewById(R.id.txtMoltBeDetall);
        txtComptador = findViewById(R.id.txtComptador);
        blocSafata = findViewById(R.id.blocSafata);

        forats[0] = findViewById(R.id.forat1);
        forats[1] = findViewById(R.id.forat2);
        forats[2] = findViewById(R.id.forat3);
        forats[3] = findViewById(R.id.forat4);
        forats[4] = findViewById(R.id.forat5);
        forats[5] = findViewById(R.id.forat6);
        forats[6] = findViewById(R.id.forat7);
        forats[7] = findViewById(R.id.forat8);
        forats[8] = findViewById(R.id.forat9);
        forats[9] = findViewById(R.id.forat10);

        peces[0] = findViewById(R.id.peca1);
        peces[1] = findViewById(R.id.peca2);
        imatgesSafata[0] = findViewById(R.id.imgPeca1);
        imatgesSafata[1] = findViewById(R.id.imgPeca2);

        btnEnrere.setOnClickListener(this);
        btnTornarAJugar.setOnClickListener(this);
        btnSeguentNivell.setOnClickListener(this);
        peces[0].setOnTouchListener(this);
        peces[1].setOnTouchListener(this);

        txtMoltBeDetall.setText(R.string.puzzle_completat);
        colorForat = ContextCompat.getColor(this, R.color.cera_crema);
        colorForatActiu = ContextCompat.getColor(this, R.color.cera_groc);

        Bundle container = getIntent().getExtras();
        nivell = 1;
        if (container != null) {
            nivell = container.getInt("nivell", 1);
        }

        prepararNivell();
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnEnrere) {
            finish();
        } else if (view.getId() == R.id.btnTornarAJugar) {
            Joc.tornarAJugar(this, "puzzle", nivell);
        } else if (view.getId() == R.id.btnSeguentNivell) {
            Joc.seguentNivell(this, "puzzle", nivell);
        }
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
        So.aturar();
    }

    // Nivel
    private void prepararNivell() {
        int primera = 0;
        int ultima = 9;
        if (nivell == 1) {
            ultima = 3;
        } else if (nivell == 2) {
            primera = 4;
        }

        for (int i = 0; i < forats.length; i++) {
            if (i >= primera && i <= ultima) {
                pendents.add(i);
                Joc.aparicio(forats[i], (i - primera) * 60);
            } else {
                forats[i].setVisibility(View.GONE);
            }
        }

        Collections.shuffle(pendents);
        total = pendents.size();
        encerts = 0;
        errors = 0;
        actualitzarComptador();

        omplirSafata(0);
        omplirSafata(1);
    }

    private void omplirSafata(int lloc) {
        CaixaCrayo peca = peces[lloc];
        peca.animate().cancel();
        peca.setTranslationX(0);
        peca.setTranslationY(0);
        peca.setScaleX(1);
        peca.setScaleY(1);
        peca.setRotation(rotacions[lloc]);

        if (pendents.isEmpty()) {
            pecaDeSafata[lloc] = -1;
            peca.setVisibility(View.INVISIBLE);
            return;
        }

        int index = pendents.remove(0);
        pecaDeSafata[lloc] = index;
        imatgesSafata[lloc].setImageResource(imatgesPeces[index]);
        peca.setVisibility(View.VISIBLE);
        Joc.aparicio(peca, 0);
    }

    private void actualitzarComptador() {
        txtComptador.setText(encerts + " / " + total);
    }

    // Arrastrar
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        int lloc = 0;
        if (view.getId() == R.id.peca2) {
            lloc = 1;
        }
        if (pecaDeSafata[lloc] == -1) {
            return false;
        }

        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            iniciX = event.getRawX() - view.getTranslationX();
            iniciY = event.getRawY() - view.getTranslationY();
            view.animate().rotation(0).scaleX(1.1f).scaleY(1.1f).setDuration(150);
        } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
            view.setTranslationX(event.getRawX() - iniciX);
            view.setTranslationY(event.getRawY() - iniciY);
            marcarForats(event.getRawX(), event.getRawY());
        } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
            view.performClick();
            deixarPeca(lloc, event.getRawX(), event.getRawY());
        }
        return true;
    }

    private void marcarForats(float x, float y) {
        for (int i = 0; i < forats.length; i++) {
            if (forats[i].getVisibility() == View.VISIBLE && !omplerts[i]) {
                if (estaDins(forats[i], x, y)) {
                    forats[i].setColorFons(colorForatActiu);
                } else {
                    forats[i].setColorFons(colorForat);
                }
            }
        }
    }

    private void deixarPeca(int lloc, float x, float y) {
        marcarForats(-1, -1);
        int index = pecaDeSafata[lloc];

        if (estaDins(forats[index], x, y)) {
            encaixar(lloc, index);
            return;
        }

        for (int i = 0; i < forats.length; i++) {
            if (forats[i].getVisibility() == View.VISIBLE && !omplerts[i] && estaDins(forats[i], x, y)) {
                forats[i].startAnimation(AnimationUtils.loadAnimation(this, R.anim.tremolor));
                So.reproduir(this, R.raw.error);
                errors++;
                Dades.sumarErrorPart(this, partsFiles[index / 2]);
            }
        }
        tornarASafata(lloc);
    }

    private void tornarASafata(int lloc) {
        peces[lloc].animate()
                .translationX(0)
                .translationY(0)
                .scaleX(1)
                .scaleY(1)
                .rotation(rotacions[lloc])
                .setInterpolator(new OvershootInterpolator())
                .setDuration(350);
    }

    private void encaixar(final int lloc, final int index) {
        final CaixaCrayo peca = peces[lloc];
        final CaixaCrayo forat = forats[index];
        pecaDeSafata[lloc] = -1;

        int[] posSafata = new int[2];
        int[] posForat = new int[2];
        ((View) peca.getParent()).getLocationOnScreen(posSafata);
        forat.getLocationOnScreen(posForat);

        float centrePecaX = posSafata[0] + peca.getLeft() + peca.getTranslationX() + peca.getWidth() / 2f;
        float centrePecaY = posSafata[1] + peca.getTop() + peca.getTranslationY() + peca.getHeight() / 2f;
        float centreForatX = posForat[0] + forat.getWidth() / 2f;
        float centreForatY = posForat[1] + forat.getHeight() / 2f;

        peca.animate()
                .translationXBy(centreForatX - centrePecaX)
                .translationYBy(centreForatY - centrePecaY)
                .scaleX((float) forat.getWidth() / peca.getWidth())
                .scaleY((float) forat.getHeight() / peca.getHeight())
                .rotation(0)
                .setInterpolator(null)
                .setDuration(180)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        forat.removeAllViews();
                        forat.setBackgroundResource(imatgesPeces[index]);
                        forat.setScaleX(1.12f);
                        forat.setScaleY(1.12f);
                        forat.animate().scaleX(1).scaleY(1).setInterpolator(new OvershootInterpolator()).setDuration(300);
                        omplerts[index] = true;
                        encerts++;
                        actualitzarComptador();
                        Joc.aparicio(txtComptador, 0);
                        omplirSafata(lloc);
                        if (encerts == total) {
                            acabar();
                        } else {
                            So.reproduir(PuzzleActivity.this, R.raw.encert);
                        }
                    }
                });
    }

    private boolean estaDins(View vista, float x, float y) {
        int[] pos = new int[2];
        vista.getLocationOnScreen(pos);
        return x >= pos[0] && x <= pos[0] + vista.getWidth() && y >= pos[1] && y <= pos[1] + vista.getHeight();
    }

    // Final
    private void acabar() {
        ((TextCrayo) txtComptador).setColorFons(ContextCompat.getColor(this, R.color.verd));
        blocSafata.animate().alpha(0).translationY(80).setDuration(250).withEndAction(new Runnable() {
            @Override
            public void run() {
                blocSafata.setVisibility(View.GONE);
                Joc.acabar(PuzzleActivity.this, "puzzle", nivell, total, errors);
            }
        });
    }
}
