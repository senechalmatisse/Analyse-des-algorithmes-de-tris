package ComparaisonTri.controleur.application;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

import javax.swing.SwingWorker;

import ComparaisonTri.modele.application.EtatTache;
import ComparaisonTri.modele.application.ModeleTache;
import ComparaisonTri.modele.application.Suivi;
import ComparaisonTri.modele.application.TacheAnnulee;

/**
 * Execute un calcul du modele hors du fil de l'interface, pour qu'elle reste reactive, et relaie
 * son avancement au modele de la tache (donc a la barre de progression).
 * <p>Toutes les modifications du modele sont faites dans le fil de l'interface : les vues sont
 * notifiees la ou elles peuvent se redessiner.</p>
 *
 * @param <T> type du resultat du calcul.
 */
public abstract class TacheDeFond<T> extends SwingWorker<T, Object[]> implements Suivi {

    private final ModeleTache modele;
    private final String messageDebut;
    private volatile boolean annule;

    /**
     * @param modele       le modele de la tache.
     * @param messageDebut message affiche au lancement.
     */
    protected TacheDeFond(ModeleTache modele, String messageDebut) {
        this.modele = modele;
        this.messageDebut = messageDebut;
    }

    /** Lance la tache (a appeler depuis le fil de l'interface). */
    public void lancer() {
        modele.setEtat(EtatTache.EN_COURS, messageDebut);
        execute();
    }

    /** Demande l'arret de la tache ; le calcul s'arrete au prochain point de controle. */
    public void annuler() {
        annule = true;
    }

    @Override
    public boolean estAnnule() {
        return annule;
    }

    @Override
    public void avancer(int fait, int total, String message) {
        publish(new Object[]{fait, total, message});
    }

    @Override
    protected void process(List<Object[]> etapes) {
        if (!modele.getEtat().estEnCours() || isDone()) {
            return;
        }
        for (Object[] e : etapes) {
            etape((Integer) e[0], (Integer) e[1], (String) e[2]);
        }
        Object[] derniere = etapes.get(etapes.size() - 1);
        modele.setProgression((Integer) derniere[0], (Integer) derniere[1], (String) derniere[2]);
    }

    /**
     * Appele dans le fil de l'interface pour chaque etape publiee (journal...).
     *
     * @param fait    etapes realisees.
     * @param total   nombre d'etapes.
     * @param message description.
     */
    protected void etape(int fait, int total, String message) {
        // rien par defaut
    }

    @Override
    protected final T doInBackground() throws Exception {
        return calculer();
    }

    /**
     * Le calcul, execute hors du fil de l'interface.
     *
     * @return le resultat.
     * @throws Exception en cas d'erreur.
     */
    protected abstract T calculer() throws Exception;

    @Override
    protected final void done() {
        try {
            reussite(get());
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() == null ? e : e.getCause();
            if (cause instanceof TacheAnnulee) {
                modele.setEtat(EtatTache.ANNULE, "Calcul arr\u00eat\u00e9.");
                annulation();
            } else {
                modele.setEtat(EtatTache.ERREUR, messageErreur(cause));
                echec(cause);
            }
        } catch (InterruptedException | CancellationException e) {
            modele.setEtat(EtatTache.ANNULE, "Calcul arr\u00eat\u00e9.");
            annulation();
        }
    }

    /**
     * Appele dans le fil de l'interface quand le calcul a reussi.
     *
     * @param resultat le resultat.
     */
    protected abstract void reussite(T resultat);

    /** Appele dans le fil de l'interface quand le calcul a ete annule. */
    protected void annulation() {
        // rien par defaut
    }

    /**
     * Appele dans le fil de l'interface quand le calcul a echoue.
     *
     * @param erreur l'erreur.
     */
    protected void echec(Throwable erreur) {
        // rien par defaut
    }

    /**
     * Message d'erreur comprehensible par un utilisateur.
     *
     * @param erreur l'erreur.
     * @return le message.
     */
    static String messageErreur(Throwable erreur) {
        if (erreur instanceof OutOfMemoryError) {
            return "Pas assez de m\u00e9moire pour un calcul aussi gros : essayez avec moins d'\u00e9l\u00e9ments ou moins de tableaux.";
        }
        if (erreur instanceof IOException) {
            return "Probl\u00e8me de fichier : " + erreur.getMessage();
        }
        if (erreur instanceof IllegalArgumentException || erreur instanceof IllegalStateException) {
            return erreur.getMessage();
        }
        return "Erreur inattendue : " + erreur;
    }
}
