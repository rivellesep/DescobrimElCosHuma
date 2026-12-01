package com.example.descobrimelcoshuma;

import android.content.Context;
import android.media.MediaPlayer;

import java.io.File;
import java.io.IOException;

public class So {

    private static MediaPlayer mp;

    public static MediaPlayer reproduir(Context c, int audio) {
        aturar();
        mp = MediaPlayer.create(c.getApplicationContext(), audio);
        if (mp != null) {
            mp.start();
        }
        return mp;
    }

    public static MediaPlayer reproduirFitxer(File fitxer) {
        aturar();
        mp = new MediaPlayer();
        try {
            mp.setDataSource(fitxer.getAbsolutePath());
            mp.prepare();
            mp.start();
        } catch (IOException e) {
            mp.release();
            mp = null;
        }
        return mp;
    }

    public static void aturar() {
        if (mp != null) {
            mp.release();
            mp = null;
        }
    }
}
