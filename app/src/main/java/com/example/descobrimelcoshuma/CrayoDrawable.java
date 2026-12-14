package com.example.descobrimelcoshuma;

import android.app.AlertDialog;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.Button;

import java.util.Random;

public class CrayoDrawable extends Drawable {

    public static final int RECTANGLE = 0;
    public static final int PASTILLA = 1;
    public static final int CERCLE = 2;
    public static final int SUBRATLLAT = 3;
    public static final int BANDERA_CAT = 4;
    public static final int BANDERA_UK = 5;

    private static final int FOSC = 0xFF3B2F4A;
    private static Bitmap textura;

    private int forma = RECTANGLE;
    private int colorFons = Color.WHITE;
    private int colorPulsat = 0;
    private int colorVora = FOSC;
    private int colorMarca = FOSC;
    private float gruix = dp(2);
    private float radi = dp(14);
    private boolean ombra = false;
    private boolean ratllat = false;
    private boolean discontinu = false;
    private boolean marcable = false;
    private boolean seleccionat = false;
    private boolean pulsat = false;
    private int alpha = 255;
    private long llavor = new Random().nextLong();

    private Path camiFons;
    private Path camiVora1;
    private Path camiVora2;
    private Path camiOmbra;
    private Path camiMarca1;
    private Path camiMarca2;
    private RectF rectForma = new RectF();

    private Paint pFons = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint pRatlla = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint pVora = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint pGra = new Paint(Paint.ANTI_ALIAS_FLAG);

    public CrayoDrawable() {
        pFons.setStyle(Paint.Style.FILL);
        pRatlla.setStyle(Paint.Style.STROKE);
        pRatlla.setStrokeCap(Paint.Cap.ROUND);
        pVora.setStyle(Paint.Style.STROKE);
        pVora.setStrokeCap(Paint.Cap.ROUND);
        pVora.setStrokeJoin(Paint.Join.ROUND);
        pGra.setShader(new BitmapShader(textura(), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
        pGra.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
    }

    // Atributos
    public static CrayoDrawable desDe(View vista, AttributeSet atributs) {
        CrayoDrawable d = new CrayoDrawable();
        boolean tePulsat = false;
        if (atributs != null) {
            TypedArray a = vista.getContext().obtainStyledAttributes(atributs, R.styleable.Crayo);
            d.forma = a.getInt(R.styleable.Crayo_crayoForma, RECTANGLE);
            d.colorFons = a.getColor(R.styleable.Crayo_crayoFons, Color.WHITE);
            d.colorVora = a.getColor(R.styleable.Crayo_crayoVora, FOSC);
            d.colorMarca = a.getColor(R.styleable.Crayo_crayoMarca, FOSC);
            d.gruix = a.getDimension(R.styleable.Crayo_crayoGruix, dp(2));
            d.radi = a.getDimension(R.styleable.Crayo_crayoRadi, dp(14));
            d.ombra = a.getBoolean(R.styleable.Crayo_crayoOmbra, false);
            d.ratllat = a.getBoolean(R.styleable.Crayo_crayoRatllat, false);
            d.discontinu = a.getBoolean(R.styleable.Crayo_crayoDiscontinu, false);
            d.marcable = a.getBoolean(R.styleable.Crayo_crayoMarcable, false);
            d.seleccionat = a.getBoolean(R.styleable.Crayo_crayoSeleccionat, false);
            if (a.hasValue(R.styleable.Crayo_crayoPulsat)) {
                d.colorPulsat = a.getColor(R.styleable.Crayo_crayoPulsat, 0);
                tePulsat = true;
            }
            a.recycle();
        }
        if (!tePulsat && vista.isClickable()) {
            d.colorPulsat = colorPulsatPerDefecte(d.colorFons);
        }
        return d;
    }

    public static int colorPulsatPerDefecte(int fons) {
        if (Color.red(fons) > 240 && Color.green(fons) > 240 && Color.blue(fons) > 230) {
            return 0xFFF6D77A;
        }
        return barreja(fons, FOSC, 0.18f);
    }

    public static int barreja(int a, int b, float t) {
        int r = (int) (Color.red(a) * (1 - t) + Color.red(b) * t);
        int g = (int) (Color.green(a) * (1 - t) + Color.green(b) * t);
        int bl = (int) (Color.blue(a) * (1 - t) + Color.blue(b) * t);
        return Color.rgb(r, g, bl);
    }

    // Propiedades
    public void setForma(int forma) {
        this.forma = forma;
        refer();
    }

    public void setColorFons(int color) {
        colorFons = color;
        invalidateSelf();
    }

    public int getColorFons() {
        return colorFons;
    }

    public void setColorPulsat(int color) {
        colorPulsat = color;
        invalidateSelf();
    }

    public void setColorVora(int color) {
        colorVora = color;
        invalidateSelf();
    }

    public void setGruix(float px) {
        gruix = px;
        refer();
    }

    public void setRadi(float px) {
        radi = px;
        refer();
    }

    public void setOmbra(boolean ombra) {
        this.ombra = ombra;
        refer();
    }

    public void setRatllat(boolean ratllat) {
        this.ratllat = ratllat;
        invalidateSelf();
    }

    public void setDiscontinu(boolean discontinu) {
        this.discontinu = discontinu;
        invalidateSelf();
    }

    public void setMarcable(boolean marcable) {
        this.marcable = marcable;
        refer();
    }

    public void setSeleccionat(boolean seleccionat) {
        this.seleccionat = seleccionat;
        invalidateSelf();
    }

    public boolean isSeleccionat() {
        return seleccionat;
    }

    private void refer() {
        camiFons = null;
        invalidateSelf();
    }

    // Estados
    @Override
    public boolean isStateful() {
        return colorPulsat != 0;
    }

    @Override
    protected boolean onStateChange(int[] estats) {
        boolean ara = false;
        for (int estat : estats) {
            if (estat == android.R.attr.state_pressed) {
                ara = true;
            }
        }
        if (ara != pulsat) {
            pulsat = ara;
            invalidateSelf();
            return true;
        }
        return false;
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        super.onBoundsChange(bounds);
        camiFons = null;
    }

    // Formas
    private void construir() {
        Rect b = getBounds();
        Random r = new Random(llavor);
        float ample = b.width();
        float alt = b.height();
        float amp = Math.min(dp(1.3f), Math.min(ample, alt) * 0.035f);
        if (forma == SUBRATLLAT) {
            amp = Math.min(dp(2f), alt * 0.08f);
        }
        float desp = ombra ? dp(3.5f) : 0;
        float vora = gruix / 2 + amp + (marcable ? dp(7) : 0);

        rectForma.set(b.left + vora, b.top + vora, b.right - vora - desp, b.bottom - vora - desp);

        Path base = new Path();
        if (forma == CERCLE) {
            base.addOval(rectForma, Path.Direction.CW);
        } else {
            float rr = radi;
            if (forma == PASTILLA || forma == BANDERA_CAT || forma == BANDERA_UK) {
                rr = rectForma.height() / 2;
            } else if (forma == SUBRATLLAT) {
                rr = dp(4);
            }
            rr = Math.min(rr, Math.min(rectForma.width(), rectForma.height()) / 2);
            base.addRoundRect(rectForma, rr, rr, Path.Direction.CW);
        }

        camiFons = tremolos(base, amp, r, 0f);
        camiFons.close();
        camiVora1 = tremolos(base, amp, r, 0.07f);
        camiVora2 = tremolos(base, amp * 1.4f, r, 0.04f);
        camiOmbra = new Path(camiFons);
        camiOmbra.offset(dp(3), dp(3.5f));

        RectF rectMarca = new RectF(b.left + dp(2.5f), b.top + dp(2.5f), b.right - dp(2.5f), b.bottom - dp(2.5f));
        Path oval = new Path();
        oval.addOval(rectMarca, Path.Direction.CW);
        camiMarca1 = tremolos(oval, dp(1.6f), r, 0.14f);
        camiMarca2 = tremolos(oval, dp(2.2f), r, 0.08f);
    }

    private Path tremolos(Path base, float amp, Random r, float extra) {
        PathMeasure pm = new PathMeasure(base, true);
        float llarg = pm.getLength();
        Path cami = new Path();
        if (llarg <= 0) {
            return cami;
        }
        int n = Math.max(12, (int) (llarg / dp(3)));
        float f1 = Math.max(1, Math.round(llarg / dp(80)));
        float f2 = Math.max(2, Math.round(llarg / dp(26)));
        float fase1 = r.nextFloat() * 6.283f;
        float fase2 = r.nextFloat() * 6.283f;
        float inici = r.nextFloat();
        int total = (int) (n * (1 + extra));
        float[] pos = new float[2];
        float[] tan = new float[2];
        float anteriorX = 0;
        float anteriorY = 0;
        for (int i = 0; i <= total; i++) {
            float t = (float) i / n;
            float d = ((t + inici) % 1f) * llarg;
            pm.getPosTan(d, pos, tan);
            float soroll = amp * (0.65f * (float) Math.sin(6.283f * f1 * t + fase1) + 0.35f * (float) Math.sin(6.283f * f2 * t + fase2));
            float x = pos[0] - tan[1] * soroll;
            float y = pos[1] + tan[0] * soroll;
            if (i == 0) {
                cami.moveTo(x, y);
            } else {
                cami.quadTo(anteriorX, anteriorY, (anteriorX + x) / 2, (anteriorY + y) / 2);
            }
            anteriorX = x;
            anteriorY = y;
        }
        cami.lineTo(anteriorX, anteriorY);
        return cami;
    }

    // Dibujo
    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (b.width() <= 0 || b.height() <= 0) {
            return;
        }
        if (camiFons == null) {
            construir();
        }

        int fonsBase = colorFons;
        if (pulsat && colorPulsat != 0) {
            fonsBase = colorPulsat;
        }
        if (!ratllat && forma != SUBRATLLAT && forma != BANDERA_CAT && forma != BANDERA_UK && Color.alpha(fonsBase) == 255) {
            pFons.setColor(fonsBase);
            pFons.setAlpha(alpha);
            canvas.drawPath(camiFons, pFons);
        }

        int capa = canvas.saveLayerAlpha(b.left, b.top, b.right, b.bottom, alpha);

        if (ombra) {
            pFons.setColor(FOSC);
            pFons.setAlpha(70);
            canvas.drawPath(camiOmbra, pFons);
        }

        int fons = colorFons;
        if (pulsat && colorPulsat != 0) {
            fons = colorPulsat;
        }
        dibuixarFons(canvas, fons);

        if (colorVora != 0 && forma != SUBRATLLAT) {
            pVora.setColor(colorVora);
            pVora.setStrokeWidth(gruix);
            pVora.setPathEffect(discontinu ? new DashPathEffect(new float[]{dp(7), dp(5)}, 0) : null);
            canvas.drawPath(camiVora1, pVora);
            pVora.setAlpha(120);
            pVora.setStrokeWidth(gruix * 0.7f);
            canvas.drawPath(camiVora2, pVora);
        }

        if (seleccionat) {
            pVora.setPathEffect(null);
            pVora.setColor(colorMarca);
            pVora.setStrokeWidth(dp(3.4f));
            canvas.drawPath(camiMarca1, pVora);
            pVora.setAlpha(140);
            pVora.setStrokeWidth(dp(2.2f));
            canvas.drawPath(camiMarca2, pVora);
        }

        pGra.setAlpha(255);
        canvas.drawRect(b, pGra);
        canvas.restoreToCount(capa);
    }

    private void dibuixarFons(Canvas canvas, int fons) {
        if (Color.alpha(fons) == 0 && forma != BANDERA_CAT && forma != BANDERA_UK) {
            return;
        }
        canvas.save();
        canvas.clipPath(camiFons);
        RectF f = rectForma;
        float h = f.height();

        if (forma == BANDERA_CAT) {
            pintarRatllat(canvas, 0xFFF5D24A);
            pFons.setColor(0xFFD9302F);
            float franja = h / 9f;
            for (int k = 0; k < 4; k++) {
                float y = f.top + franja * (1 + k * 2);
                canvas.drawRect(f.left - dp(4), y, f.right + dp(4), y + franja, pFons);
            }
        } else if (forma == BANDERA_UK) {
            pintarRatllat(canvas, 0xFF2A4FA3);
            Paint p = pRatlla;
            float cx = f.centerX();
            float cy = f.centerY();
            p.setAlpha(255);
            p.setStrokeCap(Paint.Cap.BUTT);
            p.setColor(Color.WHITE);
            p.setStrokeWidth(h * 0.26f);
            canvas.drawLine(cx - h * 1.6f, f.top - h * 0.2f, cx + h * 1.6f, f.bottom + h * 0.2f, p);
            canvas.drawLine(cx - h * 1.6f, f.bottom + h * 0.2f, cx + h * 1.6f, f.top - h * 0.2f, p);
            p.setColor(0xFFD9302F);
            p.setStrokeWidth(h * 0.09f);
            canvas.drawLine(cx - h * 1.6f, f.top - h * 0.2f, cx + h * 1.6f, f.bottom + h * 0.2f, p);
            canvas.drawLine(cx - h * 1.6f, f.bottom + h * 0.2f, cx + h * 1.6f, f.top - h * 0.2f, p);
            p.setColor(Color.WHITE);
            p.setStrokeWidth(h * 0.34f);
            canvas.drawLine(cx, f.top - dp(4), cx, f.bottom + dp(4), p);
            canvas.drawLine(f.left - dp(4), cy, f.right + dp(4), cy, p);
            p.setColor(0xFFD9302F);
            p.setStrokeWidth(h * 0.18f);
            canvas.drawLine(cx, f.top - dp(4), cx, f.bottom + dp(4), p);
            canvas.drawLine(f.left - dp(4), cy, f.right + dp(4), cy, p);
            p.setStrokeCap(Paint.Cap.ROUND);
        } else if (ratllat || forma == SUBRATLLAT) {
            pintarRatllat(canvas, fons);
        } else {
            pFons.setColor(fons);
            canvas.drawPath(camiFons, pFons);
        }
        canvas.restore();
    }

    private void pintarRatllat(Canvas canvas, int color) {
        RectF f = rectForma;
        pFons.setColor(color);
        pFons.setAlpha(120);
        canvas.drawPath(camiFons, pFons);

        Random r = new Random(llavor + 7);
        float alt = f.height() + dp(8);
        float esp = dp(3.1f);
        pRatlla.setColor(color);
        pRatlla.setStrokeWidth(dp(3.4f));
        for (float x = f.left - alt; x < f.right + dp(4); x += esp) {
            pRatlla.setAlpha(150 + r.nextInt(100));
            float tremol = (r.nextFloat() - 0.5f) * dp(1.5f);
            canvas.drawLine(x + tremol, f.bottom + dp(4), x + alt * 0.55f, f.top - dp(4), pRatlla);
        }
    }

    // Textura
    private static Bitmap textura() {
        if (textura == null) {
            int mida = 80;
            Random r = new Random(42);
            Bitmap petit = Bitmap.createBitmap(mida, mida, Bitmap.Config.ARGB_8888);
            for (int y = 0; y < mida; y++) {
                for (int x = 0; x < mida; x++) {
                    int a = 0;
                    float v = r.nextFloat();
                    if (v > 0.62f) {
                        a = (int) ((v - 0.62f) / 0.38f * 125);
                    }
                    petit.setPixel(x, y, Color.argb(a, 0, 0, 0));
                }
            }
            int escala = Math.max(2, Math.round(dp(1.1f)));
            textura = Bitmap.createScaledBitmap(petit, mida * escala, mida * escala, true);
        }
        return textura;
    }

    // Diálogos
    public static void estilitzar(AlertDialog ad) {
        CrayoDrawable fons = new CrayoDrawable();
        fons.radi = dp(20);
        fons.ombra = true;
        fons.colorFons = 0xFFFFFBF2;
        ad.getWindow().setBackgroundDrawable(new InsetDrawable(fons, (int) dp(18)));

        int[] botons = {AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL};
        int[] colors = {0xFFB9E29A, 0xFFF4A3AE, 0xFFF6D77A};
        for (int i = 0; i < botons.length; i++) {
            Button boto = ad.getButton(botons[i]);
            if (boto != null) {
                CrayoDrawable d = new CrayoDrawable();
                d.forma = PASTILLA;
                d.ratllat = true;
                d.colorFons = colors[i];
                d.colorPulsat = barreja(colors[i], FOSC, 0.18f);
                boto.setBackground(d);
                boto.setTextColor(FOSC);
                boto.setPadding((int) dp(20), (int) dp(6), (int) dp(20), (int) dp(8));
            }
        }
    }

    // Utilidades
    public static float dp(float valor) {
        return valor * Resources.getSystem().getDisplayMetrics().density;
    }

    @Override
    public void setAlpha(int alpha) {
        this.alpha = alpha;
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
