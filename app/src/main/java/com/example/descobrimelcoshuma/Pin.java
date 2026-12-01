package com.example.descobrimelcoshuma;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Pin {

    // Diálogo
    public static void demanar(final AppCompatActivity activitat, final Runnable siEsCorrecte) {
        final boolean crear = Dades.pin(activitat).isEmpty();

        AlertDialog ad;
        ad = new AlertDialog.Builder(activitat).create();
        if (crear) {
            ad.setTitle(activitat.getString(R.string.pin_crear_titol));
            ad.setMessage(activitat.getString(R.string.pin_crear_text));
        } else {
            ad.setTitle(activitat.getString(R.string.pin_titol));
            ad.setMessage(activitat.getString(R.string.pin_text));
        }
        final EditText edtPin = campPin(activitat);
        ad.setView(edtPin);
        ad.setButton(AlertDialog.BUTTON_POSITIVE, activitat.getString(R.string.confirmar), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
                String pin = edtPin.getText().toString();
                if (crear) {
                    if (pin.length() == 4) {
                        Dades.setPin(activitat, pin);
                        siEsCorrecte.run();
                    } else {
                        Toast.makeText(activitat, activitat.getString(R.string.pin_quatre_xifres), Toast.LENGTH_SHORT).show();
                    }
                } else if (pin.equals(Dades.pin(activitat))) {
                    siEsCorrecte.run();
                } else {
                    Toast.makeText(activitat, activitat.getString(R.string.pin_incorrecte), Toast.LENGTH_SHORT).show();
                }
            }
        });
        ad.setButton(AlertDialog.BUTTON_NEGATIVE, activitat.getString(R.string.cancelar), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
            }
        });
        ad.show();
        CrayoDrawable.estilitzar(ad);
    }

    public static EditText campPin(AppCompatActivity activitat) {
        EditText edtPin = new EditText(activitat);
        edtPin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        edtPin.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
        edtPin.setGravity(Gravity.CENTER);
        edtPin.setTextSize(26);
        edtPin.setLetterSpacing(0.5f);
        return edtPin;
    }
}
