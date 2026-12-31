package fr.maison.accueil;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

/**
 * Ouvre une sauvegarde d'Orba depuis un gestionnaire de fichiers (« Ouvrir avec » ou « Partager »).
 * Ne change rien elle-même : l'accueil demande toujours confirmation avant de remplacer les réglages.
 */
public class RestaurerActivity extends Activity {
    static Bundle enAttente = null;   // réglages lus, à confirmer sur l'accueil

    @Override protected void attachBaseContext(android.content.Context base) { super.attachBaseContext(Langue.appliquer(base)); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Uri u = null;
        try {
            u = Intent.ACTION_SEND.equals(getIntent().getAction())
                    ? (Uri) getIntent().getParcelableExtra(Intent.EXTRA_STREAM) : getIntent().getData();
        } catch (RuntimeException ignored) { }
        // « content: » seulement : un chemin de fichier pourrait viser les données privées d'Orba
        Bundle r = u != null && "content".equals(u.getScheme()) ? Sauvegarde.lire(this, u) : null;
        if (r == null) {
            Toast.makeText(this, R.string.msg_fichier_invalide, Toast.LENGTH_LONG).show();
        } else {
            enAttente = r;
            startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }
        finish();
    }
}
