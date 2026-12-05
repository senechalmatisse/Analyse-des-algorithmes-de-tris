package ComparaisonTri.modele.algosTris;

import java.util.List;

import ComparaisonTri.modele.instrumentation.Compteurs;
import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * L'interface Tri definit un algorithme de tri instrumente.
 * <p>
 * Le tri travaille <b>en place</b> sur un {@link TableauInstrumente} : toutes les comparaisons,
 * lectures et ecritures sont comptees par le tableau lui-meme, de la meme facon pour tous les
 * algorithmes. Les compteurs du dernier tri effectue restent disponibles via
 * {@link #getDerniersCompteurs()}.
 * </p>
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public interface Tri {

    /**
     * Renvoie l'identifiant de l'algorithme (sans espace ni accent, ex : "TriFusion").
     *
     * @return l'identifiant de l'algorithme.
     */
    String getNomAlgo();

    /**
     * Renvoie la fiche descriptive (famille, stabilite, complexites...).
     *
     * @return la fiche de l'algorithme.
     */
    FicheAlgorithme getFiche();

    /**
     * Trie le tableau instrumente en place (ordre croissant des cles).
     *
     * @param tableau le tableau a trier.
     */
    void trier(TableauInstrumente tableau);

    /**
     * Renvoie une copie triee de la liste (la liste d'origine n'est pas modifiee).
     *
     * @param tab la liste a trier.
     * @return une nouvelle liste triee.
     */
    List<Integer> trier(List<Integer> tab);

    /**
     * Renvoie les compteurs du dernier tri effectue par cette instance.
     *
     * @return les compteurs (comparaisons, lectures, ecritures...).
     */
    Compteurs getDerniersCompteurs();

    /**
     * Renvoie le nombre de comparaisons du dernier tri.
     *
     * @return le nombre de comparaisons.
     */
    long getNombreComparaisons();

    /**
     * Renvoie le nombre d'assignations (ecritures dans le tableau) du dernier tri.
     *
     * @return le nombre d'ecritures.
     */
    long getNombreAssignations();
}
