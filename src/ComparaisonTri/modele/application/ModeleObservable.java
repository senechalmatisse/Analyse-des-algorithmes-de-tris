package ComparaisonTri.modele.application;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Base des modeles de l'application (patron Observateur du MVC).
 * <p>
 * Les vues s'abonnent au modele et se mettent a jour quand il change ; elles ne modifient jamais
 * le modele elles-memes, ce role revient aux controleurs. Le modele ne depend d'aucune
 * bibliotheque graphique : les controleurs garantissent qu'il n'est modifie que depuis le fil
 * d'evenements de l'interface, si bien que les notifications y arrivent directement.
 * </p>
 */
public abstract class ModeleObservable {

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    /**
     * Abonne un ecouteur a toutes les proprietes du modele.
     *
     * @param ecouteur l'ecouteur (en general une vue).
     */
    public void ajouterEcouteur(PropertyChangeListener ecouteur) {
        support.addPropertyChangeListener(ecouteur);
    }

    /**
     * Desabonne un ecouteur.
     *
     * @param ecouteur l'ecouteur.
     */
    public void retirerEcouteur(PropertyChangeListener ecouteur) {
        support.removePropertyChangeListener(ecouteur);
    }

    /**
     * Notifie les ecouteurs d'un changement (toujours, meme si la valeur est identique).
     *
     * @param propriete le nom de la propriete modifiee.
     * @param valeur    la nouvelle valeur.
     */
    protected void notifier(String propriete, Object valeur) {
        support.firePropertyChange(propriete, null, valeur);
    }
}
