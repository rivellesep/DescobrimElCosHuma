package com.example.descobrimelcoshuma;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AnimationUtils;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.os.LocaleListCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PortadaActivity extends AppCompatActivity {

    private static final int DURADA_CARREGA = 2200;

    private ValueAnimator carrega;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!Dades.idiomaTriat(this)) {
            Dades.setIdiomaTriat(this);
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ca"));
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_portada);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        final View barraCarrega = findViewById(R.id.barraCarrega);
        final View farcitCarrega = findViewById(R.id.farcitCarrega);

        // Animaciones
        findViewById(R.id.txtTitol).startAnimation(AnimationUtils.loadAnimation(this, R.anim.aparicio));
        Joc.aparicio(barraCarrega, 200);

        barraCarrega.post(new Runnable() {
            @Override
            public void run() {
                int ample = barraCarrega.getWidth() - barraCarrega.getPaddingLeft() - barraCarrega.getPaddingRight();
                carrega = ValueAnimator.ofInt(farcitCarrega.getHeight(), ample);
                carrega.setDuration(DURADA_CARREGA);
                carrega.setStartDelay(300);
                carrega.setInterpolator(new AccelerateDecelerateInterpolator());
                carrega.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(ValueAnimator animacio) {
                        ViewGroup.LayoutParams lp = farcitCarrega.getLayoutParams();
                        lp.width = (int) animacio.getAnimatedValue();
                        farcitCarrega.setLayoutParams(lp);
                        if (animacio.getAnimatedFraction() >= 1f) {
                            entrar();
                        }
                    }
                });
                carrega.start();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (carrega != null) {
            carrega.removeAllUpdateListeners();
            carrega.cancel();
        }
    }

    // Navegación
    private void entrar() {
        if (isFinishing()) {
            return;
        }
        Intent i;
        if (Dades.hiHaAlumnes(this)) {
            i = new Intent(PortadaActivity.this, PerfilsActivity.class);
        } else {
            i = new Intent(PortadaActivity.this, PerfilActivity.class);
            i.putExtra("primer", true);
        }
        startActivity(i);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
