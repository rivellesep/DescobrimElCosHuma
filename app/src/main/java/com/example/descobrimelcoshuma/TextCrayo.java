package com.example.descobrimelcoshuma;

import android.content.Context;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatTextView;

public class TextCrayo extends AppCompatTextView {

    private CrayoDrawable fons;

    public TextCrayo(Context context) {
        this(context, null);
    }

    public TextCrayo(Context context, AttributeSet attrs) {
        super(context, attrs);
        fons = CrayoDrawable.desDe(this, attrs);
        setBackground(fons);
    }

    public CrayoDrawable getFons() {
        return fons;
    }

    public void setColorFons(int color) {
        fons.setColorFons(color);
    }

    public void setSeleccionat(boolean seleccionat) {
        fons.setSeleccionat(seleccionat);
    }
}
