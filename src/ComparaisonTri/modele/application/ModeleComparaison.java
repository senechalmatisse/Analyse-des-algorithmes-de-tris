package ComparaisonTri.modele.application;

/**
 * Etat de l'ecran "Comparer" : tache en cours, derniers resultats et mesure affichee.
 * <p>Proprietes notifiees : {@code etat}, {@code progression}, {@code resultats}, {@code mesure}.</p>
 */
public final class ModeleComparaison extends ModeleTache {

    private ResultatsComparaison resultats;
    private Mesure mesure = Mesure.COMPARAISONS;

    /** @return les derniers resultats, ou null. */
    public ResultatsComparaison getResultats() {
        return resultats;
    }

    /** @param nouveaux les resultats de la comparaison terminee. */
    public void setResultats(ResultatsComparaison nouveaux) {
        this.resultats = nouveaux;
        notifier("resultats", nouveaux);
    }

    /** @return la mesure affichee dans le graphique. */
    public Mesure getMesure() {
        return mesure;
    }

    /** @param nouvelle la mesure a afficher. */
    public void setMesure(Mesure nouvelle) {
        this.mesure = nouvelle;
        notifier("mesure", nouvelle);
    }
}
