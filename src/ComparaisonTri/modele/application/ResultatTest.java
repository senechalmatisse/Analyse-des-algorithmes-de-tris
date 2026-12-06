package ComparaisonTri.modele.application;

/**
 * Resultat d'un test unitaire.
 */
public final class ResultatTest {

    private final String groupe;
    private final String nom;
    private final boolean reussi;
    private final String message;
    private final double dureeSecondes;

    /**
     * @param groupe        libelle du groupe de tests (classe de test).
     * @param nom           nom du test (methode).
     * @param reussi        vrai si le test est reussi.
     * @param message       message d'erreur (null si reussi).
     * @param dureeSecondes duree du test.
     */
    public ResultatTest(String groupe, String nom, boolean reussi, String message, double dureeSecondes) {
        this.groupe = groupe;
        this.nom = nom;
        this.reussi = reussi;
        this.message = message;
        this.dureeSecondes = dureeSecondes;
    }

    /** @return le groupe du test. */
    public String getGroupe() {
        return groupe;
    }

    /** @return le nom du test. */
    public String getNom() {
        return nom;
    }

    /** @return vrai si le test est reussi. */
    public boolean estReussi() {
        return reussi;
    }

    /** @return le message d'erreur, ou null. */
    public String getMessage() {
        return message;
    }

    /** @return la duree du test en secondes. */
    public double getDureeSecondes() {
        return dureeSecondes;
    }
}
