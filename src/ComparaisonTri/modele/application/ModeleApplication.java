package ComparaisonTri.modele.application;

/**
 * Etat global de l'application : emplacement du dossier du projet.
 * <p>Propriete notifiee : {@code chemins}.</p>
 */
public final class ModeleApplication extends ModeleObservable {

    private CheminsProjet chemins;

    /** @param chemins les chemins detectes au demarrage. */
    public ModeleApplication(CheminsProjet chemins) {
        this.chemins = chemins;
    }

    /** @return les chemins du projet. */
    public CheminsProjet getChemins() {
        return chemins;
    }

    /** @param nouveaux les chemins choisis par l'utilisateur. */
    public void setChemins(CheminsProjet nouveaux) {
        this.chemins = nouveaux;
        notifier("chemins", nouveaux);
    }
}
