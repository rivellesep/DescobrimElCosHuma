package com.example.descobrimelcoshuma;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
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

    private int[] imatges = {R.drawable.puzzle_cara, R.drawable.puzzle_cos, R.drawable.puzzle_tot};
    private int[] files = {2, 3, 5};
    private static final int COLUMNES = 2;
    private String[][] partsFiles = {
            {"cap", "cap"},
            {"pit", "panxa", "cuixa"},
            {"cap", "pit", "panxa", "cuixa", "turmell"}
    };
    private float[] rotacions = {6, -4};

    private CaixaCrayo[] forats;
    private Bitmap[] trossos;
    private boolean[] omplerts;
    private CaixaCrayo[] peces = new CaixaCrayo[2];
    private ImageView[] imatgesSafata = new ImageView[2];
    private int[] pecaDeSafata = {-1, -1};
    private ArrayList<Integer> pendents = new ArrayList<>();

    private TextView txtComptador;
    private FrameLayout blocSafata;
    private FrameLayout capaForats;
    private ImageView imgPuzzle;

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
        capaForats = findViewById(R.id.capaForats);
        imgPuzzle = findViewById(R.id.imgPuzzle);

        peces[0] = findViewById(R.id.peca1);
        peces[1] = findViewById(R.id.peca2);
        imatgesSafata[0] = findViewById(R.id.imgPeca1);
        imatgesSafata[1] = findViewById(R.id.imgPeca2);

        btnEnrere.setOnClickListener(this);
        btnTornarAJugar.setOnClickListener(this);
        btnSeguentNivell.setOnClickListener(this);
        peces[0].setOnTouchListener(this);
        peces[1].setOnTouchListener(this);

        int[] detalls = {R.string.puzzle_completat_cara, R.string.puzzle_completat_cos, R.string.puzzle_completat};
        colorForat = ContextCompat.getColor(this, R.color.cera_crema);
        colorForatActiu = ContextCompat.getColor(this, R.color.cera_groc);

        Bundle container = getIntent().getExtras();
        nivell = 1;
        if (container != null) {
            nivell = container.getInt("nivell", 1);
        }
        imgPuzzle.setImageResource(imatges[nivell - 1]);
        imgPuzzle.setVisibility(View.INVISIBLE);
        txtMoltBeDetall.setText(detalls[nivell - 1]);
        peces[0].setVisibility(View.INVISIBLE);
        peces[1].setVisibility(View.INVISIBLE);

        capaForats.post(new Runnable() {
            @Override
            public void run() {
                prepararNivell();
            }
        });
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
        int numFiles = files[nivell - 1];
        total = numFiles * COLUMNES;
        forats = new CaixaCrayo[total];
        trossos = new Bitmap[total];
        omplerts = new boolean[total];

        int ample = capaForats.getWidth();
        int alt = capaForats.getHeight();
        int ampleCel = ample / COLUMNES;
        int altCel = alt / numFiles;
        Bitmap original = BitmapFactory.decodeResource(getResources(), imatges[nivell - 1]);
        Bitmap imatge = Bitmap.createScaledBitmap(original, ampleCel * COLUMNES, altCel * numFiles, true);

        for (int i = 0; i < total; i++) {
            int fila = i / COLUMNES;
            int col = i % COLUMNES;
            trossos[i] = Bitmap.createBitmap(imatge, col * ampleCel, fila * altCel, ampleCel, altCel);

            CaixaCrayo forat = new CaixaCrayo(this);
            forat.getFons().setRadi(Elements.dp(this, 4));
            forat.getFons().setGruix(Elements.dp(this, 1.6f));
            forat.getFons().setDiscontinu(true);
            forat.getFons().setColorVora(ContextCompat.getColor(this, R.color.fosc_suau));
            forat.setColorFons(colorForat);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ampleCel, altCel);
            lp.leftMargin = col * ampleCel;
            lp.topMargin = fila * altCel;
            forat.setLayoutParams(lp);

            TextView interrogant = Elements.text(this, getString(R.string.interrogant), 28, true);
            interrogant.setTextColor(ContextCompat.getColor(this, R.color.fosc_suau));
            interrogant.setGravity(Gravity.CENTER);
            forat.addView(interrogant, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            capaForats.addView(forat);
            forats[i] = forat;
            pendents.add(i);
            Joc.aparicio(forat, i * 60);
        }

        Collections.shuffle(pendents);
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
        imatgesSafata[lloc].setImageBitmap(trossos[index]);

        float maxAmple = Elements.dp(this, 146);
        float maxAlt = Elements.dp(this, 96);
        float proporcio = (float) trossos[index].getWidth() / trossos[index].getHeight();
        int ample = (int) maxAmple;
        int alt = (int) (ample / proporcio);
        if (alt > maxAlt) {
            alt = (int) maxAlt;
            ample = (int) (alt * proporcio);
        }
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) peca.getLayoutParams();
        lp.width = ample + peca.getPaddingLeft() + peca.getPaddingRight();
        lp.height = alt + peca.getPaddingTop() + peca.getPaddingBottom();
        peca.setLayoutParams(lp);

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
            if (!omplerts[i]) {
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
            if (!omplerts[i] && estaDins(forats[i], x, y)) {
                forats[i].startAnimation(AnimationUtils.loadAnimation(this, R.anim.tremolor));
                So.reproduir(this, R.raw.error);
                errors++;
                Dades.sumarErrorPart(this, partsFiles[nivell - 1][index / COLUMNES]);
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

        int[] posPare = new int[2];
        int[] posForat = new int[2];
        ((View) peca.getParent()).getLocationOnScreen(posPare);
        forat.getLocationOnScreen(posForat);

        float centrePecaX = posPare[0] + peca.getLeft() + peca.getTranslationX() + peca.getWidth() / 2f;
        float centrePecaY = posPare[1] + peca.getTop() + peca.getTranslationY() + peca.getHeight() / 2f;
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
                        forat.setBackground(new BitmapDrawable(getResources(), trossos[index]));
                        forat.setScaleX(1.08f);
                        forat.setScaleY(1.08f);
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
        imgPuzzle.setAlpha(0f);
        imgPuzzle.setVisibility(View.VISIBLE);
        imgPuzzle.animate().alpha(1).setDuration(400);
        capaForats.animate().alpha(0).setDuration(400);
        blocSafata.animate().alpha(0).translationY(80).setDuration(250).withEndAction(new Runnable() {
            @Override
            public void run() {
                blocSafata.setVisibility(View.GONE);
                Joc.acabar(PuzzleActivity.this, "puzzle", nivell, total, errors);
            }
        });
    }
}
