package fr.maison.accueil;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * Reprise des réglages entre les deux Orba d'une même télé : la version GitHub (fr.maison.accueil)
 * et la version Google Play (com.orbatech.launcher). Pour Android ce sont deux applis différentes,
 * aux données séparées. La nouvelle demande les réglages à l'autre (startActivityForResult vers
 * ExportReglages), qui ne répond qu'à l'autre Orba. Tout reste sur la télé : aucun fichier, aucun réseau.
 */
final class Reprise {
    private Reprise() { }

    /** Les deux noms de paquet d'Orba (le code Java, lui, reste dans fr.maison.accueil). */
    static final String[] PAQUETS = {"fr.maison.accueil", "com.orbatech.launcher"};
    static final String EXPORT = "fr.maison.accueil.ExportReglages";
    static final String EXTRA = "reglages";

    /** Réglages propres à chaque installation : jamais repris (l'accord pour la touche Accueil se donne dans chaque appli). */
    private static final List<String> PROPRES = Arrays.asList("accord_accueil", "assistant", "dernier_demarrage");

    /** L'autre Orba installée sur la télé, ou null. */
    static String autre(Context c) {
        for (String p : PAQUETS) {
            if (p.equals(c.getPackageName())) continue;
            try { c.getPackageManager().getPackageInfo(p, 0); return p; }
            catch (PackageManager.NameNotFoundException ignored) { }
        }
        return null;
    }

    /** Vrai si l'autre Orba sait envoyer ses réglages (version 3.13 ou plus). */
    static boolean saitExporter(Context c, String paquet) {
        try { c.getPackageManager().getActivityInfo(new ComponentName(paquet, EXPORT), 0); return true; }
        catch (PackageManager.NameNotFoundException e) { return false; }
    }

    static Intent demande(String paquet) {
        return new Intent().setComponent(new ComponentName(paquet, EXPORT));
    }

    /** Tous les réglages d'Orba dans un Bundle (types conservés). */
    static Bundle exporter(Context c) {
        Bundle b = new Bundle();
        for (Map.Entry<String, ?> e : c.getSharedPreferences("accueil", Context.MODE_PRIVATE).getAll().entrySet()) {
            String k = e.getKey();
            Object v = e.getValue();
            if (PROPRES.contains(k) || v == null) continue;
            if (v instanceof String) b.putString(k, (String) v);
            else if (v instanceof Integer) b.putInt(k, (Integer) v);
            else if (v instanceof Boolean) b.putBoolean(k, (Boolean) v);
            else if (v instanceof Long) b.putLong(k, (Long) v);
            else if (v instanceof Float) b.putFloat(k, (Float) v);
            else if (v instanceof java.util.Set) {
                ArrayList<String> l = new ArrayList<>();
                for (Object o : (java.util.Set<?>) v) l.add(String.valueOf(o));
                b.putStringArrayList(k, l);
            }
        }
        return b;
    }

    /** Remplace les réglages par ceux reçus ; renvoie le nombre de réglages repris. */
    static int importer(Context c, Bundle b) {
        if (b == null) return 0;
        SharedPreferences.Editor ed = c.getSharedPreferences("accueil", Context.MODE_PRIVATE).edit();
        int n = 0;
        for (String k : b.keySet()) {
            if (PROPRES.contains(k)) continue;
            Object v = b.get(k);
            if (v instanceof String) ed.putString(k, (String) v);
            else if (v instanceof Integer) ed.putInt(k, (Integer) v);
            else if (v instanceof Boolean) ed.putBoolean(k, (Boolean) v);
            else if (v instanceof Long) ed.putLong(k, (Long) v);
            else if (v instanceof Float) ed.putFloat(k, (Float) v);
            else if (v instanceof ArrayList) {
                HashSet<String> s = new HashSet<>();
                for (Object o : (ArrayList<?>) v) s.add(String.valueOf(o));
                ed.putStringSet(k, s);
            } else continue;
            n++;
        }
        ed.commit();   // écrit tout de suite : l'écran est reconstruit juste après
        return n;
    }
}
