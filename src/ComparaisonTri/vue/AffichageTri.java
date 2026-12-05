package ComparaisonTri.vue;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import ComparaisonTri.modele.algosTris.FicheAlgorithme;
import ComparaisonTri.modele.algosTris.Tri;
import ComparaisonTri.modele.generateur.Generateur;
import ComparaisonTri.modele.generateur.MesuresDesordre;

/**
 * La classe AffichageTri represente un JPanel dans lequel on y retrouve trois JPanel :
 * <ul>
 *  <li>Panel haut : le nom de l'algorithme, ses proprietes et la description du tableau,</li>
 *  <li>Panel centre : le JPanel ou s'affiche le tableau en train d'etre trie,</li>
 *  <li>Panel bas : un JPanel dans lequel on a tous les boutons.</li>
 * </ul>
 *
 * @see JPanel
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class AffichageTri extends JPanel {

    private static final long serialVersionUID = 1L;

    private final AffichageTableau centre;

    /**
     * @param lecteur    le lecteur de la trace du tri.
     * @param tri        l'algorithme visualise.
     * @param generateur le generateur du tableau.
     */
    public AffichageTri(LecteurTrace lecteur, Tri tri, Generateur generateur) {
        super(new BorderLayout());
        this.centre = new AffichageTableau(lecteur);

        add(creerHaut(tri, generateur), BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
        add(new BoutonGUI(centre), BorderLayout.SOUTH);
        setBackground(AffichageTableau.FOND);
    }

    /** @return le panneau d'affichage du tableau. */
    public AffichageTableau getAffichageTableau() {
        return centre;
    }

    private static JPanel creerHaut(Tri tri, Generateur generateur) {
        FicheAlgorithme f = tri.getFiche();
        MesuresDesordre m = generateur.getMesures();

        JLabel titre = new JLabel("Tri du tableau par : " + f.getNomAffiche());
        titre.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        titre.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel proprietes = new JLabel(String.format(Locale.FRANCE,
                "%s  \u2022  meilleur cas %s, moyenne %s, pire cas %s  \u2022  m\u00e9moire %s  \u2022  %s, %s",
                f.getFamille().getLibelle(), f.getMeilleurCas(), f.getCasMoyen(), f.getPireCas(), f.getMemoire(),
                f.estStable() ? "stable" : "instable", f.estAdaptatif() ? "adaptatif" : "non adaptatif"));
        proprietes.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel tableau = new JLabel(String.format(Locale.FRANCE,
                "Tableau : n = %d, %d %% de d\u00e9sordre (forme %s, r\u00e9partition %s, graine %d)  \u2022  "
                        + "inversions %.1f %%, s\u00e9quences %d, Rem %d, Ham %d, d\u00e9placement max %d",
                generateur.getTaille(), generateur.getDesordre(), generateur.getForme(), generateur.getRepartition(),
                generateur.getGraine(), 100 * m.getTauxInversions(), m.getDescentes() + 1, m.getRem(), m.getHam(),
                m.getDeplacementMax()));
        tableau.setHorizontalAlignment(SwingConstants.CENTER);
        tableau.setForeground(new Color(0x55, 0x55, 0x55));

        JPanel haut = new JPanel(new GridLayout(3, 1, 0, 2));
        haut.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        haut.setBackground(AffichageTableau.FOND);
        haut.add(titre);
        haut.add(proprietes);
        haut.add(tableau);
        return haut;
    }
}
