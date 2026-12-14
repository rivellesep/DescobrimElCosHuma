package com.example.descobrimelcoshuma;

import android.content.Intent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public class Idioma {

    private static boolean canviant = false;
    private static Intent[] pilaPendent;

    // Transición
    public static void canviar(final AppCompatActivity activitat, final String idioma, final Intent[] pila) {
        if (idioma.equals(Dades.idioma(activitat))) {
            return;
        }
        final View contingut = activitat.findViewById(android.R.id.content);
        contingut.animate()
                .alpha(0)
                .scaleX(0.94f)
                .scaleY(0.94f)
                .setDuration(260)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        canviant = true;
                        pilaPendent = pila;
                        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(idioma));
                        contingut.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                reiniciar(activitat);
                            }
                        }, 700);
                    }
                });
    }

    public static void configuracioCanviada(AppCompatActivity activitat) {
        reiniciar(activitat);
    }

    private static void reiniciar(AppCompatActivity activitat) {
        if (pilaPendent == null) {
            return;
        }
        Intent[] pila = pilaPendent;
        pilaPendent = null;
        pila[0].addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activitat.startActivities(pila);
        activitat.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    public static void entrar(AppCompatActivity activitat) {
        if (!canviant) {
            return;
        }
        canviant = false;
        View contingut = activitat.findViewById(android.R.id.content);
        contingut.setAlpha(0);
        contingut.setScaleX(1.06f);
        contingut.setScaleY(1.06f);
        contingut.animate()
                .alpha(1)
                .scaleX(1)
                .scaleY(1)
                .setStartDelay(60)
                .setDuration(340)
                .setInterpolator(new DecelerateInterpolator());
    }
}
