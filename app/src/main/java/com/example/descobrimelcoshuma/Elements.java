package com.example.descobrimelcoshuma;

import android.animation.AnimatorInflater;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

public class Elements {

    public static int dp(Context c, float valor) {
        return (int) (valor * c.getResources().getDisplayMetrics().density);
    }

    // Tarjetas
    public static TargetaCrayo targeta(Context c, boolean vertical) {
        TargetaCrayo t = new TargetaCrayo(c);
        t.getFons().setOmbra(true);
        t.getFons().setColorFons(ContextCompat.getColor(c, R.color.paper));
        t.getFons().setGruix(dp(c, 1.9f));
        t.setOrientation(vertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        t.setGravity(vertical ? Gravity.CENTER_HORIZONTAL : Gravity.CENTER_VERTICAL);
        t.setPadding(dp(c, 14), dp(c, 10), dp(c, 18), dp(c, 15));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(c, 12);
        t.setLayoutParams(lp);
        return t;
    }

    // Textos
    public static TextView text(Context c, String valor, float mida, boolean titol) {
        TextView t = new TextView(c);
        t.setText(valor);
        t.setTextSize(mida);
        t.setTextColor(ContextCompat.getColor(c, R.color.fosc));
        t.setTypeface(ResourcesCompat.getFont(c, titol ? R.font.comic_neue_bold_italic : R.font.kalam_bold));
        t.setIncludeFontPadding(false);
        return t;
    }

    public static TextCrayo subratllat(Context c, String valor, int color) {
        TextCrayo t = new TextCrayo(c);
        t.setText(valor);
        t.setTextSize(16);
        t.setTextColor(ContextCompat.getColor(c, R.color.fosc));
        t.setTypeface(ResourcesCompat.getFont(c, R.font.kalam_bold));
        t.setIncludeFontPadding(false);
        t.getFons().setForma(CrayoDrawable.SUBRATLLAT);
        t.getFons().setColorFons(ContextCompat.getColor(c, color));
        t.setPadding(dp(c, 14), dp(c, 4), dp(c, 14), dp(c, 6));
        return t;
    }

    // Botones
    public static TextCrayo boto(Context c, String valor, int color) {
        TextCrayo b = new TextCrayo(c);
        b.setText(valor);
        b.setTextSize(14);
        b.setTextColor(ContextCompat.getColor(c, R.color.fosc));
        b.setTypeface(ResourcesCompat.getFont(c, R.font.kalam_bold));
        b.setIncludeFontPadding(false);
        b.setGravity(Gravity.CENTER);
        b.setMaxLines(1);
        b.setMinHeight(dp(c, 38));
        b.setPadding(dp(c, 10), dp(c, 6), dp(c, 13), dp(c, 10));
        int fons = ContextCompat.getColor(c, color);
        b.getFons().setForma(CrayoDrawable.PASTILLA);
        b.getFons().setColorFons(fons);
        b.getFons().setRatllat(color != R.color.white && color != R.color.paper);
        b.getFons().setOmbra(true);
        b.getFons().setGruix(dp(c, 1.8f));
        b.getFons().setColorPulsat(CrayoDrawable.colorPulsatPerDefecte(fons));
        b.setClickable(true);
        b.setFocusable(true);
        b.setStateListAnimator(AnimatorInflater.loadStateListAnimator(c, R.animator.boto_pulsat));
        return b;
    }

    // Fotos
    public static CaixaCrayo marcFoto(Context c, Drawable imatge, int mida) {
        CaixaCrayo marc = new CaixaCrayo(c);
        marc.getFons().setForma(CrayoDrawable.CERCLE);
        marc.getFons().setGruix(dp(c, 2.2f));
        marc.setColorFons(0xFFFFFFFF);
        int m = dp(c, mida);
        marc.setLayoutParams(new LinearLayout.LayoutParams(m, m));
        int p = dp(c, 6);
        marc.setPadding(p, p, p, p);

        ImageView img = new ImageView(c);
        img.setImageDrawable(imatge);
        img.setScaleType(ImageView.ScaleType.CENTER_CROP);
        marc.addView(img, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return marc;
    }

    public static LinearLayout fila(Context c) {
        LinearLayout f = new LinearLayout(c);
        f.setOrientation(LinearLayout.HORIZONTAL);
        f.setGravity(Gravity.CENTER_VERTICAL);
        f.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return f;
    }

    public static LinearLayout.LayoutParams pes(float pes) {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, pes);
    }

    public static LinearLayout.LayoutParams ajustat(Context c, int margeEsquerre, int margeSuperior) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(c, margeEsquerre);
        lp.topMargin = dp(c, margeSuperior);
        return lp;
    }
}
