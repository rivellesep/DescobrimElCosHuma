package com.example.descobrimelcoshuma;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.Map;

public class Dades {

    public static final String[] JOCS = {"pronunciacio", "relaciona", "puzzle", "instruccions"};
    public static final String[] IDIOMES = {"ca", "en"};

    private static long iniciTemps = 0;

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("descobrim", Context.MODE_PRIVATE);
    }

    private static String clau(int alumne) {
        return "a" + alumne + "_";
    }

    public static String idioma(Context c) {
        return c.getString(R.string.codi_idioma);
    }

    // Alumnos
    private static ArrayList<Integer> llegirIds(Context c) {
        ArrayList<Integer> ids = new ArrayList<>();
        String llista = prefs(c).getString("alumnes", "");
        if (!llista.isEmpty()) {
            for (String part : llista.split(",")) {
                ids.add(Integer.parseInt(part));
            }
        }
        return ids;
    }

    private static void desarIds(Context c, ArrayList<Integer> ids) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(ids.get(i));
        }
        prefs(c).edit().putString("alumnes", sb.toString()).apply();
    }

    public static ArrayList<Integer> alumnes(Context c) {
        ArrayList<Integer> ids = llegirIds(c);
        if (ids.isEmpty()) {
            afegirAlumne(c, c.getString(R.string.alumne_per_defecte));
            ids = llegirIds(c);
        }
        return ids;
    }

    public static boolean hiHaAlumnes(Context c) {
        return !llegirIds(c).isEmpty();
    }

    public static int afegirAlumne(Context c, String nom, int avatar) {
        int id = afegirAlumne(c, nom);
        setAvatar(c, id, avatar);
        return id;
    }

    public static void setNomAlumne(Context c, int alumne, String nom) {
        prefs(c).edit().putString("nom_" + alumne, nom).apply();
    }

    public static int avatar(Context c, int alumne) {
        return prefs(c).getInt("avatar_" + alumne, (alumne - 1) % 8);
    }

    public static void setAvatar(Context c, int alumne, int avatar) {
        prefs(c).edit().putInt("avatar_" + alumne, avatar).apply();
    }

    public static int afegirAlumne(Context c, String nom) {
        SharedPreferences p = prefs(c);
        int id = p.getInt("seguent_id", 1);
        ArrayList<Integer> ids = llegirIds(c);
        ids.add(id);
        desarIds(c, ids);
        p.edit().putInt("seguent_id", id + 1).putString("nom_" + id, nom).apply();
        return id;
    }

    public static String nomAlumne(Context c, int alumne) {
        return prefs(c).getString("nom_" + alumne, "");
    }

    public static int alumneActiu(Context c) {
        ArrayList<Integer> ids = alumnes(c);
        int actiu = prefs(c).getInt("actiu", -1);
        if (!ids.contains(actiu)) {
            actiu = ids.get(0);
        }
        return actiu;
    }

    public static void setAlumneActiu(Context c, int alumne) {
        prefs(c).edit().putInt("actiu", alumne).apply();
    }

    public static void esborrarAlumne(Context c, int alumne) {
        ArrayList<Integer> ids = llegirIds(c);
        ids.remove(Integer.valueOf(alumne));
        desarIds(c, ids);
        esborrarProgres(c, alumne);
        fitxerFoto(c, alumne).delete();
        prefs(c).edit().remove("nom_" + alumne).remove("avatar_" + alumne).apply();
    }

    public static void esborrarProgres(Context c, int alumne) {
        SharedPreferences p = prefs(c);
        SharedPreferences.Editor e = p.edit();
        for (Map.Entry<String, ?> entrada : p.getAll().entrySet()) {
            if (entrada.getKey().startsWith(clau(alumne))) {
                e.remove(entrada.getKey());
            }
        }
        e.apply();
        File[] fitxers = c.getFilesDir().listFiles();
        if (fitxers != null) {
            for (File f : fitxers) {
                if (f.getName().startsWith("dibuix_" + alumne + "_") || f.getName().startsWith("grav_" + alumne + "_")) {
                    f.delete();
                }
            }
        }
    }

    // Progreso
    public static boolean nivellCompletat(Context c, int alumne, String idioma, String joc, int nivell) {
        return prefs(c).getBoolean(clau(alumne) + idioma + "_nivell_" + joc + "_" + nivell, false);
    }

    public static boolean nivellCompletat(Context c, String joc, int nivell) {
        return nivellCompletat(c, alumneActiu(c), idioma(c), joc, nivell);
    }

    public static void completarNivell(Context c, String joc, int nivell) {
        prefs(c).edit().putBoolean(clau(alumneActiu(c)) + idioma(c) + "_nivell_" + joc + "_" + nivell, true).apply();
    }

    public static boolean nivellObert(Context c, String joc, int nivell) {
        return nivell == 1 || nivellsDesbloquejats(c) || nivellCompletat(c, joc, nivell - 1);
    }

    public static boolean jocCompletat(Context c, String joc) {
        for (int n = 1; n <= 3; n++) {
            if (!nivellCompletat(c, joc, n)) {
                return false;
            }
        }
        return true;
    }

    public static int nivellsCompletats(Context c, int alumne, String idioma, String joc) {
        int total = 0;
        for (int n = 1; n <= 3; n++) {
            if (nivellCompletat(c, alumne, idioma, joc, n)) {
                total++;
            }
        }
        return total;
    }

    public static int nivellsCompletats(Context c, int alumne, String idioma) {
        int total = 0;
        for (String joc : JOCS) {
            total += nivellsCompletats(c, alumne, idioma, joc);
        }
        return total;
    }

    public static int dibuixosGuardats(Context c, int alumne) {
        int total = 0;
        for (int i = 1; i <= 16; i++) {
            if (fitxerDibuix(c, alumne, i).exists()) {
                total++;
            }
        }
        return total;
    }

    // Estadísticas
    private static void sumar(SharedPreferences.Editor e, SharedPreferences p, String clau, int quantitat) {
        e.putInt(clau, p.getInt(clau, 0) + quantitat);
    }

    public static void sumarPartida(Context c, String joc, int encerts, int errors) {
        SharedPreferences p = prefs(c);
        SharedPreferences.Editor e = p.edit();
        String base = clau(alumneActiu(c)) + idioma(c) + "_";
        sumar(e, p, base + "partides_" + joc, 1);
        sumar(e, p, base + "encerts_" + joc, encerts);
        sumar(e, p, base + "errors_" + joc, errors);
        String dia = clau(alumneActiu(c)) + "dia_" + dia(0) + "_";
        sumar(e, p, dia + "partides", 1);
        sumar(e, p, dia + "encerts", encerts);
        sumar(e, p, dia + "errors", errors);
        e.apply();
    }

    public static void sumarErrorPart(Context c, String part) {
        SharedPreferences p = prefs(c);
        SharedPreferences.Editor e = p.edit();
        sumar(e, p, clau(alumneActiu(c)) + idioma(c) + "_errpart_" + part, 1);
        e.apply();
    }

    public static int partides(Context c, int alumne, String idioma, String joc) {
        return prefs(c).getInt(clau(alumne) + idioma + "_partides_" + joc, 0);
    }

    public static int encerts(Context c, int alumne, String idioma, String joc) {
        return prefs(c).getInt(clau(alumne) + idioma + "_encerts_" + joc, 0);
    }

    public static int errors(Context c, int alumne, String idioma, String joc) {
        return prefs(c).getInt(clau(alumne) + idioma + "_errors_" + joc, 0);
    }

    public static int errorsPart(Context c, int alumne, String part) {
        int total = 0;
        for (String idioma : IDIOMES) {
            total += prefs(c).getInt(clau(alumne) + idioma + "_errpart_" + part, 0);
        }
        return total;
    }

    public static int valorDia(Context c, int alumne, int faDies, String camp) {
        return prefs(c).getInt(clau(alumne) + "dia_" + dia(faDies) + "_" + camp, 0);
    }

    // Tiempo
    public static void iniciarTemps() {
        iniciTemps = System.currentTimeMillis();
    }

    public static void aturarTemps(Context c) {
        if (iniciTemps == 0) {
            return;
        }
        long transcorregut = System.currentTimeMillis() - iniciTemps;
        iniciTemps = 0;
        String clau = clau(alumneActiu(c)) + "temps_" + dia(0);
        SharedPreferences p = prefs(c);
        p.edit().putLong(clau, p.getLong(clau, 0) + transcorregut).apply();
    }

    public static long tempsDia(Context c, int alumne, int faDies) {
        return prefs(c).getLong(clau(alumne) + "temps_" + dia(faDies), 0);
    }

    public static int minutsSetmana(Context c, int alumne) {
        long total = 0;
        for (int i = 0; i < 7; i++) {
            total += tempsDia(c, alumne, i);
        }
        return (int) (total / 60000);
    }

    public static boolean tempsEsgotat(Context c) {
        int limit = limitMinuts(c);
        return limit > 0 && tempsDia(c, alumneActiu(c), 0) >= limit * 60000L;
    }

    public static String dia(int faDies) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -faDies);
        return new SimpleDateFormat("yyyyMMdd", Locale.ROOT).format(cal.getTime());
    }

    public static int diaSetmana(int faDies) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -faDies);
        return cal.get(Calendar.DAY_OF_WEEK);
    }

    // Configuración
    public static String pin(Context c) {
        return prefs(c).getString("pin", "");
    }

    public static void setPin(Context c, String pin) {
        prefs(c).edit().putString("pin", pin).apply();
    }

    public static int limitMinuts(Context c) {
        return prefs(c).getInt("limit_minuts", 0);
    }

    public static void setLimitMinuts(Context c, int minuts) {
        prefs(c).edit().putInt("limit_minuts", minuts).apply();
    }

    public static boolean nivellsDesbloquejats(Context c) {
        return prefs(c).getBoolean("nivells_desbloquejats", false);
    }

    public static void setNivellsDesbloquejats(Context c, boolean valor) {
        prefs(c).edit().putBoolean("nivells_desbloquejats", valor).apply();
    }

    public static boolean propostes(Context c) {
        return prefs(c).getBoolean("propostes", true);
    }

    public static void setPropostes(Context c, boolean valor) {
        prefs(c).edit().putBoolean("propostes", valor).apply();
    }

    public static boolean idiomaTriat(Context c) {
        return prefs(c).getBoolean("idioma_triat", false);
    }

    public static void setIdiomaTriat(Context c) {
        prefs(c).edit().putBoolean("idioma_triat", true).apply();
    }

    // Archivos
    public static File fitxerFoto(Context c, int alumne) {
        return new File(c.getFilesDir(), "foto_" + alumne + ".png");
    }

    public static File fitxerDibuix(Context c, int alumne, int casella) {
        return new File(c.getFilesDir(), "dibuix_" + alumne + "_" + casella + ".png");
    }

    public static File fitxerGravacio(Context c, int alumne, String idioma, String paraula) {
        return new File(c.getFilesDir(), "grav_" + alumne + "_" + idioma + "_" + paraula + ".m4a");
    }
}
