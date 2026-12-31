package fr.maison.accueil;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.widget.FrameLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Mode nuit (Réglages Orba) : de l'heure choisie jusqu'à 7 h, l'image est assombrie et réchauffée.
 * Les couleurs sont multipliées par un ton chaud : le noir reste noir (pixels OLED éteints).
 */
final class Nuit {
    private Nuit() { }

    static final String PREF = "nuit";               // 0 = désactivé, sinon heure de début
    static final int[] DEBUTS = {0, 20, 21, 22, 23};
    static final int FIN = 7;
    private static final int TON = 0xFFB8936A;       // rouge 72 %, vert 58 %, bleu 42 %

    private static boolean active = false;

    static int debut(Context c) {
        int h = c.getSharedPreferences("accueil", Context.MODE_PRIVATE).getInt(PREF, 0);
        for (int d : DEBUTS) if (d == h) return h;
        return 0;
    }

    /** Relit l'heure et le réglage ; vrai si l'état vient de changer (l'écran est alors à redessiner). */
    static boolean actualiser(Context c) {
        int d = debut(c), h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        boolean a = d != 0 && (h >= d || h < FIN);
        boolean change = a != active;
        active = a;
        return change;
    }

    /** Heure pleine dans le format choisi : « 22:00 », ou « 10 PM » en 12 h. */
    static String heure(Context c, int h) {
        Calendar k = Calendar.getInstance();
        k.set(Calendar.HOUR_OF_DAY, h);
        k.set(Calendar.MINUTE, 0);
        return new SimpleDateFormat(Langue.formatHeure(c).startsWith("H") ? "HH:mm" : "h a", Locale.getDefault()).format(k.getTime());
    }

    /** Conteneur d'un écran ou d'une fenêtre : pose l'assombrissement de repos et le ton de nuit par-dessus le contenu. */
    static class Cadre extends FrameLayout {
        private float repos = 0f;   // 0 = normal ; protection OLED : part de noir ajoutée

        Cadre(Context c) { super(c); }

        void setRepos(float r) { repos = r; invalidate(); }
        float getRepos() { return repos; }

        @Override protected void dispatchDraw(Canvas c) {
            super.dispatchDraw(c);
            if (repos > 0f) {
                int g = Math.round(255 * (1f - repos));
                c.drawColor(0xFF000000 | g << 16 | g << 8 | g, PorterDuff.Mode.MULTIPLY);
            }
            if (active) c.drawColor(TON, PorterDuff.Mode.MULTIPLY);
        }
    }
}
