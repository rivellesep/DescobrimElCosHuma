package com.example.descobrimelcoshuma;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class Joc {

    // Navegación
    public static Class<?> classeJoc(String joc) {
        if (joc.equals("pronunciacio")) {
            return PronunciacioActivity.class;
        } else if (joc.equals("relaciona")) {
            return RelacionaActivity.class;
        } else if (joc.equals("puzzle")) {
            return PuzzleActivity.class;
        }
        return InstruccionsActivity.class;
    }

    public static void obrirNivell(AppCompatActivity activitat, String joc, int nivell) {
        if (!comprovarTemps(activitat)) {
            return;
        }
        Intent i = new Intent(activitat, classeJoc(joc));
        i.putExtra("joc", joc);
        i.putExtra("nivell", nivell);
        activitat.startActivity(i);
    }

    // Tiempo
    public static boolean comprovarTemps(final AppCompatActivity activitat) {
        if (!Dades.tempsEsgotat(activitat)) {
            return true;
        }
        AlertDialog ad;
        ad = new AlertDialog.Builder(activitat).create();
        ad.setTitle(activitat.getString(R.string.temps_esgotat_titol));
        ad.setMessage(activitat.getString(R.string.temps_esgotat_text));
        ad.setButton(AlertDialog.BUTTON_POSITIVE, activitat.getString(R.string.dacord), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
            }
        });
        ad.show();
        CrayoDrawable.estilitzar(ad);
        return false;
    }

    // Final
    public static void acabar(AppCompatActivity activitat, String joc, int nivell, int encerts, int errors) {
        Dades.completarNivell(activitat, joc, nivell);
        Dades.sumarPartida(activitat, joc, encerts, errors);
        So.reproduir(activitat, R.raw.molt_be);

        View blocMoltBe = activitat.findViewById(R.id.blocMoltBe);
        ViewGroup blocEstrelles = activitat.findViewById(R.id.blocEstrelles);
        TextView txtProposta = activitat.findViewById(R.id.txtProposta);
        View btnSeguentNivell = activitat.findViewById(R.id.btnSeguentNivell);

        if (nivell >= 3) {
            btnSeguentNivell.setVisibility(View.GONE);
        }

        if (Dades.propostes(activitat)) {
            String[] propostes = activitat.getResources().getStringArray(R.array.propostes_text);
            txtProposta.setText(activitat.getString(R.string.proposta_per_casa) + " " + propostes[new Random().nextInt(propostes.length)]);
            txtProposta.setVisibility(View.VISIBLE);
        } else {
            txtProposta.setVisibility(View.GONE);
        }

        blocMoltBe.setVisibility(View.VISIBLE);
        blocMoltBe.startAnimation(AnimationUtils.loadAnimation(activitat, R.anim.pujar));

        blocEstrelles.setVisibility(View.VISIBLE);
        for (int i = 0; i < blocEstrelles.getChildCount(); i++) {
            Animation a = AnimationUtils.loadAnimation(activitat, R.anim.estrella);
            a.setStartOffset(i * 90);
            blocEstrelles.getChildAt(i).startAnimation(a);
        }
    }

    public static void tornarAJugar(AppCompatActivity activitat, String joc, int nivell) {
        Intent i = new Intent(activitat, classeJoc(joc));
        i.putExtra("joc", joc);
        i.putExtra("nivell", nivell);
        activitat.startActivity(i);
        activitat.finish();
    }

    public static void seguentNivell(AppCompatActivity activitat, String joc, int nivell) {
        if (!comprovarTemps(activitat)) {
            return;
        }
        tornarAJugar(activitat, joc, nivell + 1);
    }

    // Efectos
    public static void aparicio(View vista, int retard) {
        Animation a = AnimationUtils.loadAnimation(vista.getContext(), R.anim.aparicio);
        a.setStartOffset(retard);
        vista.startAnimation(a);
    }
}
