package ComparaisonTri.modele.application;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Lance le script d'analyse Python ({@code AnalyseExperimentale.py}) qui produit les figures et
 * tableaux d'une campagne. Python est facultatif : l'application affiche ses propres graphiques.
 */
public final class ServicePython {

    private static final String[][] CANDIDATS = {{"python3"}, {"python"}, {"py", "-3"}};
    private static final String MODULES = "import matplotlib, pandas, numpy";

    /**
     * Cherche une installation de Python disposant de matplotlib, pandas et numpy.
     *
     * @return la commande a utiliser, ou null si aucune ne convient.
     */
    public String[] detecter() {
        for (String[] candidat : CANDIDATS) {
            List<String> commande = new ArrayList<>(Arrays.asList(candidat));
            commande.add("-c");
            commande.add(MODULES);
            try {
                Process p = new ProcessBuilder(commande).redirectErrorStream(true).start();
                p.getInputStream().close();
                if (p.waitFor(60, TimeUnit.SECONDS) && p.exitValue() == 0) {
                    return candidat;
                }
                p.destroy();
            } catch (IOException e) {
                // commande absente : on essaie la suivante
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        return null;
    }

    /**
     * Produit les figures et tableaux d'une campagne.
     *
     * @param python  la commande Python (voir {@link #detecter()}).
     * @param script  le script AnalyseExperimentale.py.
     * @param csv     le fichier de la campagne.
     * @param dossier le dossier de sortie (sous-dossiers figures et tableaux).
     * @param sortie  recoit chaque ligne affichee par le script.
     * @param suivi   annulation.
     * @return le code de retour du script (0 si tout s'est bien passe).
     * @throws IOException  si le script ne peut pas etre lance.
     * @throws TacheAnnulee si l'utilisateur annule.
     */
    public int analyser(String[] python, File script, File csv, File dossier, final Consumer<String> sortie, Suivi suivi)
            throws IOException {
        List<String> commande = new ArrayList<>(Arrays.asList(python));
        commande.add(script.getAbsolutePath());
        commande.add(csv.getAbsolutePath());
        commande.add(dossier.getAbsolutePath());
        ProcessBuilder constructeur = new ProcessBuilder(commande).redirectErrorStream(true);
        constructeur.environment().put("MPLBACKEND", "Agg");
        constructeur.environment().put("PYTHONIOENCODING", "utf-8");
        final Process processus = constructeur.start();
        Thread lecture = new Thread(new Runnable() {
            @Override
            public void run() {
                try (BufferedReader lecteur = new BufferedReader(new InputStreamReader(processus.getInputStream(),
                        StandardCharsets.UTF_8))) {
                    String ligne;
                    while ((ligne = lecteur.readLine()) != null) {
                        sortie.accept(ligne);
                    }
                } catch (IOException e) {
                    // processus arrete
                }
            }
        }, "sortie-python");
        lecture.setDaemon(true);
        lecture.start();
        try {
            while (!processus.waitFor(200, TimeUnit.MILLISECONDS)) {
                if (suivi.estAnnule()) {
                    processus.destroy();
                    throw new TacheAnnulee();
                }
            }
            lecture.join(2000);
            return processus.exitValue();
        } catch (InterruptedException e) {
            processus.destroy();
            Thread.currentThread().interrupt();
            throw new TacheAnnulee();
        }
    }
}
