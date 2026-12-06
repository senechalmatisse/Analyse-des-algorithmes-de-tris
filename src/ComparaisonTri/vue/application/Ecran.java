package ComparaisonTri.vue.application;

import java.awt.BorderLayout;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * Base des ecrans : titre, phrase d'explication et contenu.
 */
public abstract class Ecran extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JPanel entete = Theme.transparent(new BorderLayout());

    /**
     * @param titre     le titre de l'ecran.
     * @param sousTitre une phrase qui dit a quoi sert l'ecran.
     */
    protected Ecran(String titre, String sousTitre) {
        super(new BorderLayout());
        setBackground(Theme.FOND);
        JPanel textes = Theme.transparent(null);
        textes.setLayout(new BoxLayout(textes, BoxLayout.Y_AXIS));
        textes.add(Theme.titre(titre));
        textes.add(Box.createVerticalStrut(4));
        textes.add(Theme.legende(sousTitre));
        entete.add(textes, BorderLayout.CENTER);
        entete.setBorder(Theme.marges(20, 28, 14, 28));
        add(entete, BorderLayout.NORTH);
    }

    /**
     * Place un element a droite du titre (bouton d'aide, actions globales...).
     *
     * @param composant l'element.
     */
    protected void setActionsEntete(JComponent composant) {
        entete.add(composant, BorderLayout.EAST);
    }

    /**
     * @param contenu le contenu de l'ecran (place sous le titre, avec les marges de l'ecran).
     */
    protected void setContenu(JComponent contenu) {
        JPanel marge = Theme.transparent(new BorderLayout());
        marge.setBorder(Theme.marges(0, 28, 20, 28));
        marge.add(contenu, BorderLayout.CENTER);
        add(marge, BorderLayout.CENTER);
    }

    /**
     * Ascenseur vertical sans bordure, pour une colonne de formulaire.
     *
     * @param contenu le contenu.
     * @return le panneau a ascenseur.
     */
    protected static JScrollPane defilement(JComponent contenu) {
        JScrollPane s = Theme.defilement(new PanneauDefilant(contenu));
        s.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        s.setOpaque(false);
        s.getViewport().setOpaque(false);
        return s;
    }
}
