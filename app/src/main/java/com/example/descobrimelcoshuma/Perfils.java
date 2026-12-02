package com.example.descobrimelcoshuma;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.media.ExifInterface;
import android.net.Uri;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class Perfils {

    public static final int[] AVATARS = {
            R.drawable.avatar_1, R.drawable.avatar_2, R.drawable.avatar_3, R.drawable.avatar_4,
            R.drawable.avatar_5, R.drawable.avatar_6, R.drawable.avatar_7, R.drawable.avatar_8
    };

    // Imagen
    public static Drawable imatge(Context c, int alumne) {
        File foto = Dades.fitxerFoto(c, alumne);
        if (foto.exists()) {
            Bitmap b = BitmapFactory.decodeFile(foto.getAbsolutePath());
            if (b != null) {
                return rodona(c, b);
            }
        }
        return ContextCompat.getDrawable(c, AVATARS[Dades.avatar(c, alumne) % AVATARS.length]);
    }

    public static Drawable rodona(Context c, Bitmap b) {
        RoundedBitmapDrawable d = RoundedBitmapDrawableFactory.create(c.getResources(), b);
        d.setCircular(true);
        return d;
    }

    // Foto
    public static Bitmap carregarFoto(Context c, Uri uri) {
        try {
            BitmapFactory.Options opcions = new BitmapFactory.Options();
            opcions.inJustDecodeBounds = true;
            InputStream entrada = c.getContentResolver().openInputStream(uri);
            BitmapFactory.decodeStream(entrada, null, opcions);
            entrada.close();

            int mostra = 1;
            while (opcions.outWidth / (mostra * 2) >= 500 && opcions.outHeight / (mostra * 2) >= 500) {
                mostra *= 2;
            }
            opcions = new BitmapFactory.Options();
            opcions.inSampleSize = mostra;
            entrada = c.getContentResolver().openInputStream(uri);
            Bitmap b = BitmapFactory.decodeStream(entrada, null, opcions);
            entrada.close();
            if (b == null) {
                return null;
            }

            entrada = c.getContentResolver().openInputStream(uri);
            int orientacio = new ExifInterface(entrada).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            entrada.close();
            int graus = 0;
            if (orientacio == ExifInterface.ORIENTATION_ROTATE_90) {
                graus = 90;
            } else if (orientacio == ExifInterface.ORIENTATION_ROTATE_180) {
                graus = 180;
            } else if (orientacio == ExifInterface.ORIENTATION_ROTATE_270) {
                graus = 270;
            }

            int costat = Math.min(b.getWidth(), b.getHeight());
            Matrix m = new Matrix();
            m.postRotate(graus);
            float escala = 400f / costat;
            m.postScale(escala, escala);
            return Bitmap.createBitmap(b, (b.getWidth() - costat) / 2, (b.getHeight() - costat) / 2, costat, costat, m, true);
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    public static boolean desarFoto(Context c, int alumne, Bitmap foto) {
        try {
            FileOutputStream sortida = new FileOutputStream(Dades.fitxerFoto(c, alumne));
            foto.compress(Bitmap.CompressFormat.PNG, 100, sortida);
            sortida.close();
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
