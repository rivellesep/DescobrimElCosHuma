package com.example.descobrimelcoshuma;

import android.content.Context;
import android.util.AttributeSet;

import android.widget.LinearLayout;

public class TargetaCrayo extends LinearLayout {

    private CrayoDrawable fons;

    public TargetaCrayo(Context context) {
        this(context, null);
    }

    public TargetaCrayo(Context context, AttributeSet attrs) {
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
