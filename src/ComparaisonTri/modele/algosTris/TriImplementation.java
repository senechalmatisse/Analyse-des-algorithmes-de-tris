package ComparaisonTri.modele.algosTris;

import java.util.ArrayList;
import java.util.List;

import ComparaisonTri.modele.instrumentation.Compteurs;
import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Classe abstraite commune a tous les algorithmes de tri.
 * <p>
 * Elle gere la fiche descriptive et la memorisation des compteurs du dernier tri. Les sous-classes
 * n'implementent que {@link #executer(TableauInstrumente)}, appelee uniquement pour les tableaux
 * d'au moins deux elements (le cas des tableaux vides est ainsi traite une fois pour toutes).
 * </p>
 *
 * @see Tri
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public abstract class TriImplementation implements Tri {

    private final FicheAlgorithme fiche;
    private Compteurs derniersCompteurs;

    /**
     * @param fiche les proprietes theoriques de l'algorithme.
     */
    protected TriImplementation(FicheAlgorithme fiche) {
        this.fiche = fiche;
        this.derniersCompteurs = new Compteurs();
    }

    /**
     * Corps de l'algorithme : trie le tableau en place.
     *
     * @param tableau le tableau a trier (au moins deux elements).
     */
    protected abstract void executer(TableauInstrumente tableau);

    @Override
    public String getNomAlgo() {
        return getClass().getSimpleName();
    }

    @Override
    public FicheAlgorithme getFiche() {
        return fiche;
    }

    @Override
    public final void trier(TableauInstrumente tableau) {
        Compteurs avant = tableau.getCompteurs().copie();
        if (tableau.taille() > 1) {
            executer(tableau);
        }
        derniersCompteurs = tableau.getCompteurs().difference(avant);
    }

    @Override
    public List<Integer> trier(List<Integer> tab) {
        int[] valeurs = new int[tab.size()];
        for (int i = 0; i < valeurs.length; i++) {
            valeurs[i] = tab.get(i);
        }
        TableauInstrumente tableau = new TableauInstrumente(valeurs);
        trier(tableau);
        List<Integer> resultat = new ArrayList<>(valeurs.length);
        for (int v : tableau.versTableau()) {
            resultat.add(v);
        }
        return resultat;
    }

    @Override
    public Compteurs getDerniersCompteurs() {
        return derniersCompteurs;
    }

    @Override
    public long getNombreComparaisons() {
        return derniersCompteurs.getComparaisons();
    }

    @Override
    public long getNombreAssignations() {
        return derniersCompteurs.getEcritures();
    }

    @Override
    public String toString() {
        return getNomAlgo();
    }
}
