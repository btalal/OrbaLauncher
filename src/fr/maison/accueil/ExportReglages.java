package fr.maison.accueil;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/**
 * Envoie les réglages d'Orba à l'autre Orba installée (GitHub ↔ Google Play), et à elle seule :
 * l'appelant doit l'avoir demandé par startActivityForResult (sinon getCallingPackage() est nul).
 * Aucun écran : l'activité répond puis se ferme aussitôt.
 */
public class ExportReglages extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        String appelant = getCallingPackage();
        boolean autreOrba = false;
        for (String p : Reprise.PAQUETS) if (p.equals(appelant) && !p.equals(getPackageName())) autreOrba = true;
        if (autreOrba) setResult(RESULT_OK, new Intent().putExtra(Reprise.EXTRA, Reprise.exporter(this)));
        else setResult(RESULT_CANCELED);
        finish();
    }
}
