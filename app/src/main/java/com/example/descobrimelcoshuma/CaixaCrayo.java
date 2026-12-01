package com.example.descobrimelcoshuma;

import android.content.Context;
import android.util.AttributeSet;

import android.widget.FrameLayout;

public class CaixaCrayo extends FrameLayout {

    private CrayoDrawable fons;

    public CaixaCrayo(Context context) {
        this(context, null);
    }

    public CaixaCrayo(Context context, AttributeSet attrs) {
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
