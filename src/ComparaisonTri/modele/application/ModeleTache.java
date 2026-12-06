package ComparaisonTri.modele.application;

/**
 * Base des modeles qui suivent une tache longue : etat, avancement, message et temps restant.
 * <p>Proprietes notifiees : {@code etat} et {@code progression}.</p>
 */
public abstract class ModeleTache extends ModeleObservable {

    private EtatTache etat = EtatTache.PRET;
    private int fait;
    private int total = 1;
    private String message = "";
    private long debutNanos;

    /** @return l'etat de la tache. */
    public EtatTache getEtat() {
        return etat;
    }

    /** @return le message d'etat (etape en cours, erreur...). */
    public String getMessage() {
        return message;
    }

    /** @return l'avancement entre 0 et 1. */
    public double getAvancement() {
        return total <= 0 ? 0 : Math.min(1.0, fait / (double) total);
    }

    /** @return le temps ecoule depuis le debut de la tache, en secondes. */
    public double getSecondesEcoulees() {
        return debutNanos == 0 ? 0 : (System.nanoTime() - debutNanos) / 1e9;
    }

    /**
     * Estimation du temps restant, a partir du rythme observe.
     *
     * @return le temps restant en secondes, ou -1 si on ne peut pas encore l'estimer.
     */
    public double getSecondesRestantes() {
        double a = getAvancement();
        double ecoule = getSecondesEcoulees();
        if (!etat.estEnCours() || a < 0.02 || ecoule < 2) {
            return -1;
        }
        return ecoule * (1 - a) / a;
    }

    /**
     * Change l'etat ; le passage a {@link EtatTache#EN_COURS} remet l'avancement a zero.
     *
     * @param nouvelEtat l'etat.
     * @param texte      le message associe.
     */
    public void setEtat(EtatTache nouvelEtat, String texte) {
        if (nouvelEtat == EtatTache.EN_COURS) {
            debutNanos = System.nanoTime();
            fait = 0;
            total = 1;
        }
        this.etat = nouvelEtat;
        this.message = texte;
        notifier("etat", nouvelEtat);
    }

    /**
     * @param nombreFait  etapes realisees.
     * @param nombreTotal etapes au total.
     * @param texte       etape en cours.
     */
    public void setProgression(int nombreFait, int nombreTotal, String texte) {
        this.fait = nombreFait;
        this.total = nombreTotal;
        this.message = texte;
        notifier("progression", getAvancement());
    }
}
