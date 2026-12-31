package fr.maison.accueil;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * Sauvegarde des réglages dans Téléchargements/Orba/orba-reglages.json, sans aucune autorisation (Android 10+).
 * Orba relit elle-même son fichier tant qu'elle n'a pas été désinstallée. Après une désinstallation, Android ne
 * le lui montre plus : il s'ouvre alors avec Orba depuis un gestionnaire de fichiers (RestaurerActivity).
 */
final class Sauvegarde {
    private Sauvegarde() { }

    static final String FICHIER = "orba-reglages.json";
    private static final String DOSSIER = "Download/Orba/";
    private static final int TAILLE_MAX = 256 * 1024;

    static boolean possible() { return Build.VERSION.SDK_INT >= 29; }

    /** Le dernier fichier écrit par cette Orba, ou null. */
    private static Uri existant(Context c) {
        try (Cursor k = c.getContentResolver().query(MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                new String[]{MediaStore.MediaColumns._ID},
                MediaStore.MediaColumns.RELATIVE_PATH + "=? AND " + MediaStore.MediaColumns.DISPLAY_NAME + " LIKE 'orba-reglages%'",
                new String[]{DOSSIER}, MediaStore.MediaColumns.DATE_MODIFIED + " DESC")) {
            return k != null && k.moveToFirst()
                    ? ContentUris.withAppendedId(MediaStore.Downloads.EXTERNAL_CONTENT_URI, k.getLong(0)) : null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    static boolean ecrire(Context c) {
        if (!possible()) return false;
        ContentResolver r = c.getContentResolver();
        try {
            byte[] octets = versJson(Reprise.exporter(c)).getBytes(StandardCharsets.UTF_8);
            Uri u = existant(c);
            if (u != null && deposer(r, u, octets)) return true;
            ContentValues v = new ContentValues();   // premier fichier, ou ancien fichier supprimé à la main
            v.put(MediaStore.MediaColumns.DISPLAY_NAME, FICHIER);
            v.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
            v.put(MediaStore.MediaColumns.RELATIVE_PATH, DOSSIER);
            u = r.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
            return u != null && deposer(r, u, octets);
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean deposer(ContentResolver r, Uri u, byte[] octets) {
        try (OutputStream o = r.openOutputStream(u, "wt")) {
            if (o == null) return false;
            o.write(octets);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Réglages du fichier écrit par cette Orba ; null s'il n'existe pas, n'est plus visible ou est illisible. */
    static Bundle lire(Context c) {
        Uri u = possible() ? existant(c) : null;
        return u == null ? null : lire(c, u);
    }

    static Bundle lire(Context c, Uri u) {
        try (InputStream in = c.getContentResolver().openInputStream(u)) {
            if (in == null) return null;
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            byte[] t = new byte[8192];
            for (int n; (n = in.read(t)) > 0; ) {
                b.write(t, 0, n);
                if (b.size() > TAILLE_MAX) return null;
            }
            return deJson(new String(b.toByteArray(), StandardCharsets.UTF_8));
        } catch (Exception e) {
            return null;
        }
    }

    private static String versJson(Bundle b) throws Exception {
        JSONObject r = new JSONObject();
        for (String k : b.keySet()) {
            Object v = b.get(k);
            r.put(k, v instanceof ArrayList ? new JSONArray((ArrayList<?>) v) : v);
        }
        return new JSONObject().put("orba", 1).put("reglages", r).toString(2);
    }

    /** null si ce n'est pas une sauvegarde d'Orba. Les clés et les types sont ensuite vérifiés par Reprise.importer. */
    private static Bundle deJson(String s) throws Exception {
        JSONObject j = new JSONObject(s);
        if (j.optInt("orba") != 1) return null;
        JSONObject r = j.getJSONObject("reglages");
        Bundle b = new Bundle();
        for (java.util.Iterator<String> i = r.keys(); i.hasNext(); ) {
            String k = i.next();
            Object v = r.get(k);
            if (v instanceof String) b.putString(k, (String) v);
            else if (v instanceof Integer) b.putInt(k, (Integer) v);
            else if (v instanceof Boolean) b.putBoolean(k, (Boolean) v);
            else if (v instanceof JSONArray) {
                ArrayList<String> l = new ArrayList<>();
                for (int n = 0; n < ((JSONArray) v).length(); n++) l.add(((JSONArray) v).getString(n));
                b.putStringArrayList(k, l);
            }
        }
        return b.isEmpty() ? null : b;
    }
}
