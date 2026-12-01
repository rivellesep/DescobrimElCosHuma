package com.example.descobrimelcoshuma;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class PissarraView extends View {

    private Bitmap dibuix;
    private Bitmap pendent;
    private Canvas llenc;
    private Paint pinzell;
    private float ultimX;
    private float ultimY;

    public PissarraView(Context context, AttributeSet attrs) {
        super(context, attrs);
        pinzell = new Paint();
        pinzell.setAntiAlias(true);
        pinzell.setStyle(Paint.Style.STROKE);
        pinzell.setStrokeCap(Paint.Cap.ROUND);
        pinzell.setStrokeJoin(Paint.Join.ROUND);
        pinzell.setColor(Color.BLACK);
        setGruix(5);
    }

    // Tamaño
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            dibuix = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            llenc = new Canvas(dibuix);
            if (pendent != null) {
                llenc.drawBitmap(Bitmap.createScaledBitmap(pendent, w, h, true), 0, 0, null);
                pendent = null;
            }
        }
    }

    // Guardar
    public void carregar(Bitmap imatge) {
        if (llenc == null) {
            pendent = imatge;
        } else {
            llenc.drawBitmap(Bitmap.createScaledBitmap(imatge, dibuix.getWidth(), dibuix.getHeight(), true), 0, 0, null);
            invalidate();
        }
    }

    public Bitmap getDibuix() {
        return dibuix;
    }

    // Dibujo
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (dibuix != null) {
            canvas.drawBitmap(dibuix, 0, 0, null);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (llenc == null) {
            return false;
        }
        float x = event.getX();
        float y = event.getY();

        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            ultimX = x;
            ultimY = y;
            llenc.drawPoint(x, y, pinzell);
        } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
            llenc.drawLine(ultimX, ultimY, x, y, pinzell);
            ultimX = x;
            ultimY = y;
        } else if (event.getAction() == MotionEvent.ACTION_UP) {
            performClick();
        }
        invalidate();
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    // Herramientas
    public void setColor(int color) {
        pinzell.setXfermode(null);
        pinzell.setColor(color);
    }

    public void setGruix(float dp) {
        pinzell.setStrokeWidth(dp * getResources().getDisplayMetrics().density);
    }

    public void setGoma() {
        pinzell.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
    }

    public void esborrarTot() {
        if (dibuix != null) {
            dibuix.eraseColor(Color.TRANSPARENT);
            invalidate();
        }
    }
}
