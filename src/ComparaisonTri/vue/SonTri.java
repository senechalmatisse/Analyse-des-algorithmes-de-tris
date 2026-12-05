package ComparaisonTri.vue;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Sonorisation du tri, a la maniere de "The Sound of Sorting" : chaque element accede produit une
 * note dont la hauteur depend de sa valeur (grave = petite valeur, aigu = grande valeur).
 * <p>
 * La synthese se fait dans un fil d'execution dedie, pour ne jamais bloquer l'interface. Si la
 * machine n'a pas de sortie audio, {@link #creer()} renvoie {@code null} et la case "Son" est
 * simplement desactivee.
 * </p>
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public final class SonTri {

    private static final float ECHANTILLONNAGE = 22050f;
    private static final double FREQUENCE_MIN = 120.0;
    private static final double FREQUENCE_MAX = 1200.0;

    private final SourceDataLine ligne;
    private final BlockingQueue<double[]> notes = new ArrayBlockingQueue<>(3);
    private volatile boolean actif = true;

    private SonTri(SourceDataLine ligne) {
        this.ligne = ligne;
        Thread fil = new Thread(new Runnable() {
            @Override
            public void run() {
                boucleSynthese();
            }
        }, "son-du-tri");
        fil.setDaemon(true);
        fil.start();
    }

    /**
     * Ouvre la sortie audio.
     *
     * @return l'objet son, ou {@code null} si aucune sortie audio n'est disponible.
     */
    public static SonTri creer() {
        try {
            AudioFormat format = new AudioFormat(ECHANTILLONNAGE, 16, 1, true, false);
            SourceDataLine ligne = AudioSystem.getSourceDataLine(format);
            ligne.open(format, (int) (ECHANTILLONNAGE * 0.1) * 2);
            ligne.start();
            return new SonTri(ligne);
        } catch (Exception | LinkageError e) {
            return null;
        }
    }

    /**
     * Demande la lecture de notes correspondant a des valeurs (sans bloquer).
     *
     * @param valeurs   les valeurs des elements accedes.
     * @param valeurMax la plus grande valeur du tableau.
     * @param dureeMs   la duree de la note en millisecondes.
     */
    public void jouer(int[] valeurs, int valeurMax, int dureeMs) {
        if (!actif || valeurs.length == 0) {
            return;
        }
        double[] description = new double[valeurs.length + 1];
        description[0] = dureeMs;
        for (int i = 0; i < valeurs.length; i++) {
            description[i + 1] = FREQUENCE_MIN + (FREQUENCE_MAX - FREQUENCE_MIN) * valeurs[i] / Math.max(1.0, valeurMax);
        }
        notes.offer(description); // si la file est pleine, la note est ignoree
    }

    /** Arrete le son et libere la sortie audio. */
    public void fermer() {
        actif = false;
        ligne.stop();
        ligne.close();
    }

    private void boucleSynthese() {
        double[] phases = new double[8];
        while (actif) {
            try {
                double[] description = notes.poll(200, TimeUnit.MILLISECONDS);
                if (description == null) {
                    continue;
                }
                int echantillons = (int) (ECHANTILLONNAGE * description[0] / 1000.0);
                int voix = Math.min(phases.length, description.length - 1);
                byte[] tampon = new byte[2 * echantillons];
                int fondu = Math.max(1, echantillons / 8);
                for (int s = 0; s < echantillons; s++) {
                    double somme = 0;
                    for (int v = 0; v < voix; v++) {
                        phases[v] += 2 * Math.PI * description[v + 1] / ECHANTILLONNAGE;
                        // onde triangulaire, plus "retro" et moins agressive qu'un signal carre
                        somme += 2 / Math.PI * Math.asin(Math.sin(phases[v]));
                    }
                    double enveloppe = Math.min(1.0, Math.min(s, echantillons - s) / (double) fondu);
                    int valeur = (int) (6000 * enveloppe * somme / Math.max(1, voix));
                    tampon[2 * s] = (byte) valeur;
                    tampon[2 * s + 1] = (byte) (valeur >> 8);
                }
                ligne.write(tampon, 0, tampon.length);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (RuntimeException e) {
                actif = false;
            }
        }
    }
}
