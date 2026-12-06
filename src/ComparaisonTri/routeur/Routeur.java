package ComparaisonTri.routeur;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import javax.swing.JComponent;

/**
 * Routeur de l'application (le R de MVC-R) : associe chaque {@link Route} a son ecran et gere
 * la navigation, y compris le passage de donnees d'un ecran a l'autre (par exemple "voir ce tri
 * en action" depuis les resultats d'une comparaison).
 * <p>Les controleurs ne se connaissent pas entre eux : ils demandent une route au routeur.</p>
 */
public final class Routeur {

    /** Partie de la fenetre qui montre l'ecran courant. */
    public interface Afficheur {
        /**
         * @param route la route affichee.
         * @param vue   la vue de l'ecran.
         */
        void afficher(Route route, JComponent vue);
    }

    private final Afficheur afficheur;
    private final Map<Route, Destination> destinations = new EnumMap<>(Route.class);
    private final List<Consumer<Route>> ecouteurs = new ArrayList<>();
    private Route courante;

    /** @param afficheur la zone d'affichage des ecrans. */
    public Routeur(Afficheur afficheur) {
        this.afficheur = afficheur;
    }

    /**
     * @param route       la route.
     * @param destination l'ecran correspondant.
     */
    public void enregistrer(Route route, Destination destination) {
        destinations.put(route, destination);
    }

    /** @param route l'ecran a afficher. */
    public void aller(Route route) {
        aller(route, null);
    }

    /**
     * @param route    l'ecran a afficher.
     * @param contexte donnees transmises a l'ecran (ou null).
     */
    public void aller(Route route, Object contexte) {
        Destination d = destinations.get(route);
        if (d == null) {
            throw new IllegalArgumentException("Aucun \u00e9cran pour la route " + route);
        }
        courante = route;
        d.activer(contexte);
        afficheur.afficher(route, d.getVue());
        for (Consumer<Route> e : ecouteurs) {
            e.accept(route);
        }
    }

    /** @return l'ecran courant (null avant la premiere navigation). */
    public Route getCourante() {
        return courante;
    }

    /** @param ecouteur appele apres chaque changement d'ecran. */
    public void surNavigation(Consumer<Route> ecouteur) {
        ecouteurs.add(ecouteur);
    }
}
