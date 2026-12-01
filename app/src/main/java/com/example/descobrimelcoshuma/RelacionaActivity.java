package com.example.descobrimelcoshuma;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Collections;

public class RelacionaActivity extends AppCompatActivity implements View.OnClickListener, View.OnTouchListener {

    private int[] nomsParts = {
            R.string.paraula_cap, R.string.paraula_espatlla, R.string.paraula_pit, R.string.paraula_colze,
            R.string.paraula_panxa, R.string.paraula_ma, R.string.paraula_cuixa, R.string.paraula_turmell
    };
    private int[] audiosParts = {
            R.raw.cap, R.raw.espatlla, R.raw.pit, R.raw.colze,
            R.raw.panxa, R.raw.ma, R.raw.cuixa, R.raw.turmell
    };

    private ImageView[] punts = new ImageView[8];
    private ImageView[] encertsPunts = new ImageView[8];
    private View[] linies = new View[8];
    private TextView[] etiquetes = new TextView[8];
    private boolean[] relacionats = new boolean[8];

    private TextView[] paraules = new TextView[2];
    private int[] partDeParaula = {-1, -1};
    private ArrayList<Integer> pendents = new ArrayList<>();

    private TextView txtComptador;
    private FrameLayout blocParaules;
    private FrameLayout blocMoltBe;
    private FrameLayout blocEstrelles;

    private MediaPlayer mp;
    private int nivell;
    private int total;
    private int encerts;
    private float iniciX;
    private float iniciY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_relaciona);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnEnrere = findViewById(R.id.btnEnrere);
        TextView btnTornarAJugar = findViewById(R.id.btnTornarAJugar);
        txtComptador = findViewById(R.id.txtComptador);
        blocParaules = findViewById(R.id.blocParaules);
        blocMoltBe = findViewById(R.id.blocMoltBe);
        blocEstrelles = findViewById(R.id.blocEstrelles);

        punts[0] = findViewById(R.id.puntCap);
        punts[1] = findViewById(R.id.puntEspatlla);
        punts[2] = findViewById(R.id.puntPit);
        punts[3] = findViewById(R.id.puntColze);
        punts[4] = findViewById(R.id.puntPanxa);
        punts[5] = findViewById(R.id.puntMa);
        punts[6] = findViewById(R.id.puntCuixa);
        punts[7] = findViewById(R.id.puntTurmell);

        encertsPunts[0] = findViewById(R.id.encertCap);
        encertsPunts[1] = findViewById(R.id.encertEspatlla);
        encertsPunts[2] = findViewById(R.id.encertPit);
        encertsPunts[3] = findViewById(R.id.encertColze);
        encertsPunts[4] = findViewById(R.id.encertPanxa);
        encertsPunts[5] = findViewById(R.id.encertMa);
        encertsPunts[6] = findViewById(R.id.encertCuixa);
        encertsPunts[7] = findViewById(R.id.encertTurmell);

        linies[0] = findViewById(R.id.liniaCap);
        linies[1] = findViewById(R.id.liniaEspatlla);
        linies[2] = findViewById(R.id.liniaPit);
        linies[3] = findViewById(R.id.liniaColze);
        linies[4] = findViewById(R.id.liniaPanxa);
        linies[5] = findViewById(R.id.liniaMa);
        linies[6] = findViewById(R.id.liniaCuixa);
        linies[7] = findViewById(R.id.liniaTurmell);

        etiquetes[0] = findViewById(R.id.etiquetaCap);
        etiquetes[1] = findViewById(R.id.etiquetaEspatlla);
        etiquetes[2] = findViewById(R.id.etiquetaPit);
        etiquetes[3] = findViewById(R.id.etiquetaColze);
        etiquetes[4] = findViewById(R.id.etiquetaPanxa);
        etiquetes[5] = findViewById(R.id.etiquetaMa);
        etiquetes[6] = findViewById(R.id.etiquetaCuixa);
        etiquetes[7] = findViewById(R.id.etiquetaTurmell);

        paraules[0] = findViewById(R.id.paraula1);
        paraules[1] = findViewById(R.id.paraula2);

        btnEnrere.setOnClickListener(this);
        btnTornarAJugar.setOnClickListener(this);
        paraules[0].setOnTouchListener(this);
        paraules[1].setOnTouchListener(this);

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
            Intent i = new Intent(RelacionaActivity.this, RelacionaActivity.class);
            i.putExtra("nivell", nivell);
            startActivity(i);
            finish();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        aturarSo();
    }

    // Nivel
    private void prepararNivell() {
        for (int i = 0; i < punts.length; i++) {
            pendents.add(i);
            Animation a = AnimationUtils.loadAnimation(this, R.anim.aparicio);
            a.setStartOffset(i * 70);
            punts[i].startAnimation(a);
        }
        Collections.shuffle(pendents);

        total = nivell + 1;
        while (pendents.size() > total) {
            pendents.remove(pendents.size() - 1);
        }
        encerts = 0;
        actualitzarComptador();

        omplirLloc(0);
        omplirLloc(1);
    }

    private void omplirLloc(int lloc) {
        TextView paraula = paraules[lloc];
        paraula.animate().cancel();
        paraula.setTranslationX(0);
        paraula.setTranslationY(0);
        paraula.setScaleX(1);
        paraula.setScaleY(1);
        paraula.setAlpha(1);

        if (pendents.isEmpty()) {
            partDeParaula[lloc] = -1;
            paraula.setVisibility(View.INVISIBLE);
            return;
        }

        int part = pendents.remove(0);
        partDeParaula[lloc] = part;
        paraula.setText(nomsParts[part]);
        paraula.setVisibility(View.VISIBLE);
        paraula.startAnimation(AnimationUtils.loadAnimation(this, R.anim.aparicio));
    }

    private void actualitzarComptador() {
        txtComptador.setText(encerts + " / " + total);
    }

    // Arrastrar
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        int lloc = 0;
        if (view.getId() == R.id.paraula2) {
            lloc = 1;
        }
        if (partDeParaula[lloc] == -1) {
            return false;
        }

        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            iniciX = event.getRawX() - view.getTranslationX();
            iniciY = event.getRawY() - view.getTranslationY();
            view.animate().scaleX(1.12f).scaleY(1.12f).rotation(-4).setDuration(150);
        } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
            view.setTranslationX(event.getRawX() - iniciX);
            view.setTranslationY(event.getRawY() - iniciY);
            marcarPunts(event.getRawX(), event.getRawY());
        } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
            view.performClick();
            deixarParaula(lloc, event.getRawX(), event.getRawY());
        }
        return true;
    }

    private void marcarPunts(float x, float y) {
        for (int i = 0; i < punts.length; i++) {
            if (!relacionats[i]) {
                if (estaAProp(punts[i], x, y)) {
                    punts[i].animate().scaleX(1.8f).scaleY(1.8f).setDuration(120);
                } else {
                    punts[i].animate().scaleX(1).scaleY(1).setDuration(120);
                }
            }
        }
    }

    private void deixarParaula(int lloc, float x, float y) {
        marcarPunts(-1000, -1000);
        int part = partDeParaula[lloc];

        if (estaAProp(punts[part], x, y)) {
            relacionar(lloc, part);
            return;
        }

        for (int i = 0; i < punts.length; i++) {
            if (!relacionats[i] && estaAProp(punts[i], x, y)) {
                paraules[lloc].startAnimation(AnimationUtils.loadAnimation(this, R.anim.tremolor));
                reproduir(R.raw.error);
            }
        }
        paraules[lloc].animate()
                .translationX(0)
                .translationY(0)
                .scaleX(1)
                .scaleY(1)
                .rotation(0)
                .setInterpolator(new OvershootInterpolator())
                .setDuration(350);
    }

    private void relacionar(final int lloc, final int part) {
        final TextView paraula = paraules[lloc];
        partDeParaula[lloc] = -1;
        relacionats[part] = true;

        int[] posPanell = new int[2];
        int[] posPunt = new int[2];
        ((View) paraula.getParent()).getLocationOnScreen(posPanell);
        punts[part].getLocationOnScreen(posPunt);

        float centreParaulaX = posPanell[0] + paraula.getLeft() + paraula.getTranslationX() + paraula.getWidth() / 2f;
        float centreParaulaY = posPanell[1] + paraula.getTop() + paraula.getTranslationY() + paraula.getHeight() / 2f;
        float centrePuntX = posPunt[0] + punts[part].getWidth() / 2f;
        float centrePuntY = posPunt[1] + punts[part].getHeight() / 2f;

        paraula.animate()
                .translationXBy(centrePuntX - centreParaulaX)
                .translationYBy(centrePuntY - centreParaulaY)
                .scaleX(0.2f)
                .scaleY(0.2f)
                .alpha(0)
                .rotation(0)
                .setInterpolator(null)
                .setDuration(220)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        mostrarEncert(part);
                        encerts++;
                        actualitzarComptador();
                        txtComptador.startAnimation(AnimationUtils.loadAnimation(RelacionaActivity.this, R.anim.aparicio));
                        omplirLloc(lloc);
                        if (encerts == total) {
                            acabar();
                        } else {
                            reproduir(audiosParts[part]);
                        }
                    }
                });
    }

    private void mostrarEncert(int part) {
        punts[part].setVisibility(View.INVISIBLE);

        encertsPunts[part].setVisibility(View.VISIBLE);
        encertsPunts[part].startAnimation(AnimationUtils.loadAnimation(this, R.anim.aparicio));

        View linia = linies[part];
        linia.setVisibility(View.VISIBLE);
        if (part == 1 || part == 7) {
            linia.setPivotX(linia.getLayoutParams().width);
        } else {
            linia.setPivotX(0);
        }
        linia.setScaleX(0);
        linia.animate().scaleX(1).setStartDelay(150).setDuration(250);

        etiquetes[part].setVisibility(View.VISIBLE);
        Animation a = AnimationUtils.loadAnimation(this, R.anim.aparicio);
        a.setStartOffset(300);
        etiquetes[part].startAnimation(a);
    }

    private boolean estaAProp(View punt, float x, float y) {
        int[] pos = new int[2];
        punt.getLocationOnScreen(pos);
        float centreX = pos[0] + punt.getWidth() / 2f;
        float centreY = pos[1] + punt.getHeight() / 2f;
        float radi = 34 * getResources().getDisplayMetrics().density;
        float dx = x - centreX;
        float dy = y - centreY;
        return dx * dx + dy * dy <= radi * radi;
    }

    // Final
    private void acabar() {
        reproduir(R.raw.molt_be);
        txtComptador.setBackgroundResource(R.drawable.bg_comptador_complet);

        blocParaules.animate().alpha(0).translationY(80).setDuration(250).withEndAction(new Runnable() {
            @Override
            public void run() {
                blocParaules.setVisibility(View.GONE);
                blocMoltBe.setVisibility(View.VISIBLE);
                blocMoltBe.startAnimation(AnimationUtils.loadAnimation(RelacionaActivity.this, R.anim.pujar));
            }
        });

        blocEstrelles.setVisibility(View.VISIBLE);
        for (int i = 0; i < blocEstrelles.getChildCount(); i++) {
            Animation a = AnimationUtils.loadAnimation(this, R.anim.estrella);
            a.setStartOffset(i * 90);
            blocEstrelles.getChildAt(i).startAnimation(a);
        }
    }

    // Sonido
    private void reproduir(int audio) {
        aturarSo();
        mp = MediaPlayer.create(this, audio);
        if (mp != null) {
            mp.start();
        }
    }

    private void aturarSo() {
        if (mp != null) {
            mp.release();
            mp = null;
        }
    }
}
