package ComparaisonTri.modele.application;

import java.io.File;

/**
 * Etat de l'ecran "Experimenter" : campagne en cours, fichier produit, analyse Python.
 * <p>Proprietes notifiees : {@code etat}, {@code progression}, {@code fichier}, {@code journal}.</p>
 */
public final class ModeleExperience extends ModeleTache {

    private File fichier;
    private final StringBuilder journal = new StringBuilder();

    /** @return le fichier CSV de la derniere campagne, ou null. */
    public File getFichier() {
        return fichier;
    }

    /** @param nouveau le fichier CSV produit. */
    public void setFichier(File nouveau) {
        this.fichier = nouveau;
        notifier("fichier", nouveau);
    }

    /** @return le journal des operations (texte). */
    public String getJournal() {
        return journal.toString();
    }

    /**
     * Ajoute une ligne au journal.
     *
     * @param ligne la ligne.
     */
    public void journaliser(String ligne) {
        journal.append(ligne).append('\n');
        notifier("journal", ligne);
    }
}
