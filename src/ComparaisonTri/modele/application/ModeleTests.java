package ComparaisonTri.modele.application;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Etat de l'ecran "Verifier" : tests en cours et resultats.
 * <p>Proprietes notifiees : {@code etat}, {@code progression}, {@code resultats}, {@code test}.</p>
 */
public final class ModeleTests extends ModeleTache {

    private final List<ResultatTest> resultats = new ArrayList<>();

    /** Vide la liste des resultats. */
    public void effacer() {
        resultats.clear();
        notifier("resultats", getResultats());
    }

    /**
     * Ajoute le resultat d'un test.
     *
     * @param resultat le resultat.
     */
    public void ajouter(ResultatTest resultat) {
        resultats.add(resultat);
        notifier("test", resultat);
    }

    /** @return les resultats (lecture seule). */
    public List<ResultatTest> getResultats() {
        return Collections.unmodifiableList(resultats);
    }

    /** @return le nombre de tests en echec. */
    public int nombreEchecs() {
        int n = 0;
        for (ResultatTest r : resultats) {
            n += r.estReussi() ? 0 : 1;
        }
        return n;
    }
}
