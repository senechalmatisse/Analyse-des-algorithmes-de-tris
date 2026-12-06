package ComparaisonTri.modele.application;

import java.io.File;
import java.net.URI;

/**
 * Emplacements des fichiers du projet (resultats, rapport, documentation...).
 * <p>
 * Le dossier racine du projet est retrouve a partir de l'emplacement du programme (le fichier
 * {@code AnalyseDesTris.jar} ou le dossier des classes compilees), puis du dossier courant : on
 * remonte l'arborescence jusqu'a trouver un dossier contenant {@code resultats} ou {@code src} et
 * {@code rapport}. L'application fonctionne aussi sans ce dossier (comparaison, visualisation,
 * tests), seules les fonctions qui lisent ou ecrivent des fichiers du projet sont alors limitees.
 * </p>
 */
public final class CheminsProjet {

    private static final int PROFONDEUR_MAX = 5;

    private final File racine;
    private final boolean trouve;

    private CheminsProjet(File racine, boolean trouve) {
        this.racine = racine;
        this.trouve = trouve;
    }

    /**
     * Retrouve le dossier du projet.
     *
     * @param ancre une classe du programme (sert a localiser le .jar ou le dossier des classes).
     * @return les chemins du projet.
     */
    public static CheminsProjet detecter(Class<?> ancre) {
        File depuisProgramme = null;
        try {
            URI uri = ancre.getProtectionDomain().getCodeSource().getLocation().toURI();
            depuisProgramme = new File(uri);
        } catch (Exception e) {
            // emplacement inconnu (securite, classe chargee autrement) : on se rabat sur le dossier courant
        }
        File[] departs = {depuisProgramme, new File(System.getProperty("user.dir"))};
        for (File depart : departs) {
            File racine = chercher(depart);
            if (racine != null) {
                return new CheminsProjet(racine, true);
            }
        }
        return new CheminsProjet(new File(System.getProperty("user.dir")).getAbsoluteFile(), false);
    }

    /**
     * Utilise un dossier choisi par l'utilisateur.
     *
     * @param dossier le dossier.
     * @return les chemins, ou null si le dossier ne ressemble pas au projet.
     */
    public static CheminsProjet depuis(File dossier) {
        File racine = chercher(dossier);
        return racine == null ? null : new CheminsProjet(racine, true);
    }

    private static File chercher(File depart) {
        File dossier = depart == null ? null : depart.getAbsoluteFile();
        if (dossier != null && dossier.isFile()) {
            dossier = dossier.getParentFile();
        }
        for (int k = 0; dossier != null && k < PROFONDEUR_MAX; k++) {
            boolean resultats = new File(dossier, "resultats").isDirectory();
            boolean sources = new File(dossier, "src").isDirectory() && new File(dossier, "rapport").isDirectory();
            if (resultats || sources) {
                return dossier;
            }
            dossier = dossier.getParentFile();
        }
        return null;
    }

    /** @return vrai si le dossier du projet a ete trouve. */
    public boolean estTrouve() {
        return trouve;
    }

    /** @return le dossier racine du projet (ou le dossier courant s'il n'a pas ete trouve). */
    public File getRacine() {
        return racine;
    }

    /** @return le dossier des resultats. */
    public File resultats() {
        return new File(racine, "resultats");
    }

    /** @return le fichier de la campagne de mesures presentee dans le rapport. */
    public File campagneRapport() {
        return new File(resultats(), "campagne.csv");
    }

    /** @return le dossier des figures du rapport. */
    public File figuresRapport() {
        return new File(resultats(), "figures");
    }

    /** @return le dossier ou l'application enregistre les experiences de l'utilisateur. */
    public File mesExperiences() {
        return new File(resultats(), "mes_experiences");
    }

    /** @return le rapport au format PDF. */
    public File rapportPDF() {
        return new File(new File(racine, "rapport"), "rapport.pdf");
    }

    /** @return le fichier README du projet. */
    public File readme() {
        return new File(racine, "README.md");
    }

    /** @return la page d'accueil de la documentation technique (Javadoc). */
    public File javadoc() {
        return new File(new File(new File(racine, "docs"), "api"), "index.html");
    }

    /** @return le script Python qui produit les figures d'une campagne. */
    public File scriptAnalyse() {
        return new File(racine, "src" + File.separator + "ComparaisonTri" + File.separator + "vue" + File.separator
                + "AnalyseExperimentale.py");
    }
}
