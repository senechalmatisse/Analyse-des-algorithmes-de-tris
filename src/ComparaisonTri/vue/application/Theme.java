package ComparaisonTri.vue.application;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.Border;

/**
 * Charte graphique de l'application : couleurs, polices, marges et composants de base.
 * <p>Toutes les vues passent par cette classe : changer une couleur ici la change partout.</p>
 */
public final class Theme {

    /** Fond de la fenetre. */
    public static final Color FOND = new Color(0xF4F5F7);
    /** Fond des cartes et des graphiques. */
    public static final Color SURFACE = Color.WHITE;
    /** Bordures et separateurs. */
    public static final Color BORDURE = new Color(0xDFE3E8);
    /** Texte principal. */
    public static final Color ENCRE = new Color(0x191919);
    /** Texte secondaire. */
    public static final Color ENCRE_SECONDAIRE = new Color(0x5F6368);
    /** Couleur d'accent (actions principales, selection). */
    public static final Color ACCENT = new Color(0x257DE0);
    /** Accent fonce (survol, appui). */
    public static final Color ACCENT_FONCE = new Color(0x1A62B5);
    /** Accent tres clair (fonds selectionnes). */
    public static final Color ACCENT_PALE = new Color(0xE8F1FC);
    /** Fond de la barre de navigation. */
    public static final Color LATERAL = new Color(0x1D2733);
    /** Texte de la barre de navigation. */
    public static final Color LATERAL_TEXTE = new Color(0xC5CED8);
    /** Etat reussi. */
    public static final Color SUCCES = new Color(0x1E7F34);
    /** Etat en erreur. */
    public static final Color ERREUR = new Color(0xC5221F);
    /** Avertissement. */
    public static final Color AVERTISSEMENT = new Color(0x9A5B00);
    /** Fond d'un message d'avertissement. */
    public static final Color AVERTISSEMENT_PALE = new Color(0xFFF4DC);
    /** Grille des graphiques. */
    public static final Color GRILLE = new Color(0xE7E7E7);
    /** Axes des graphiques. */
    public static final Color AXE = new Color(0xC2C2C2);

    /** Couleurs des courbes, dans l'ordre d'attribution (palette verifiee pour les daltoniens). */
    public static final Color[] SERIES = {
        new Color(0x257DE0), new Color(0xF47230), new Color(0x00B894), new Color(0xF2A600),
        new Color(0xEE7FAC), new Color(0x008A17), new Color(0x6A4CE2), new Color(0xEC4647)
    };

    /** Langue de l'interface. */
    public static final Locale LANGUE = Locale.FRANCE;

    private static final String FAMILLE = Font.SANS_SERIF;

    private Theme() {
    }

    /**
     * Installe l'apparence de l'application (Nimbus, adapte a la charte).
     * A appeler avant de creer le moindre composant.
     */
    public static void installer() {
        JComponent.setDefaultLocale(Locale.FRENCH);
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.put("control", FOND);
                    UIManager.put("nimbusBase", new Color(0x3B4A5C));
                    UIManager.put("nimbusBlueGrey", new Color(0xB8C2CD));
                    UIManager.put("nimbusFocus", ACCENT);
                    UIManager.put("nimbusSelectionBackground", ACCENT);
                    UIManager.put("nimbusSelection", ACCENT);
                    UIManager.put("nimbusOrange", ACCENT);
                    UIManager.put("text", ENCRE);
                    UIManager.setLookAndFeel(info.getClassName());
                    UIManager.getLookAndFeelDefaults().put("defaultFont", police(Font.PLAIN, 13));
                    UIManager.getLookAndFeelDefaults().put("Table.alternateRowColor", new Color(0xF7F8FA));
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // apparence par defaut de Java : l'application reste utilisable
        }
    }

    /**
     * @param style  {@link Font#PLAIN} ou {@link Font#BOLD}.
     * @param taille taille en points.
     * @return la police de l'interface.
     */
    public static Font police(int style, float taille) {
        return new Font(FAMILLE, style, Math.round(taille));
    }

    /**
     * @param texte le titre d'un ecran.
     * @return l'etiquette.
     */
    public static JLabel titre(String texte) {
        return etiquette(texte, police(Font.BOLD, 22), ENCRE);
    }

    /**
     * @param texte le titre d'une section.
     * @return l'etiquette.
     */
    public static JLabel sousTitre(String texte) {
        return etiquette(texte, police(Font.BOLD, 15), ENCRE);
    }

    /**
     * @param texte un texte court.
     * @return l'etiquette.
     */
    public static JLabel texte(String texte) {
        return etiquette(texte, police(Font.PLAIN, 13), ENCRE);
    }

    /**
     * @param texte une legende, une aide.
     * @return l'etiquette en texte secondaire.
     */
    public static JLabel legende(String texte) {
        return etiquette(texte, police(Font.PLAIN, 12), ENCRE_SECONDAIRE);
    }

    /**
     * Paragraphe sur plusieurs lignes (texte brut, coupe a la largeur donnee).
     *
     * @param texte   le texte (sans balises).
     * @param largeur largeur maximale en pixels.
     * @param couleur couleur du texte.
     * @return l'etiquette.
     */
    public static JLabel paragraphe(String texte, int largeur, Color couleur) {
        JLabel l = etiquette(html(texte, largeur), police(Font.PLAIN, 13), couleur);
        l.setVerticalAlignment(JLabel.TOP);
        return l;
    }

    /**
     * Met un texte au format HTML de Swing, coupe a une largeur donnee.
     *
     * @param texte   le texte ; les retours a la ligne sont conserves et {@code **gras**} est interprete.
     * @param largeur largeur maximale en pixels.
     * @return le texte HTML.
     */
    public static String html(String texte, int largeur) {
        String t = texte.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\n", "<br>").replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>")
                .replaceAll(" ([%:?!\u00bb])", "&nbsp;$1").replace("\u00ab ", "\u00ab&nbsp;");
        // le moteur HTML de Swing compte les "px" en points (1/72 de pouce) : on convertit
        return "<html><div style='width:" + Math.round(largeur * 0.75) + "px'>" + t + "</div></html>";
    }

    private static JLabel etiquette(String texte, Font police, Color couleur) {
        JLabel l = new JLabel(texte);
        l.setFont(police);
        l.setForeground(couleur);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    /**
     * @param haut   marge du haut.
     * @param gauche marge de gauche.
     * @param bas    marge du bas.
     * @param droite marge de droite.
     * @return une bordure vide.
     */
    public static Border marges(int haut, int gauche, int bas, int droite) {
        return BorderFactory.createEmptyBorder(haut, gauche, bas, droite);
    }

    /**
     * Carte : panneau blanc borde, pour regrouper des elements.
     *
     * @param layout disposition du contenu.
     * @return le panneau.
     */
    public static JPanel carte(java.awt.LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(SURFACE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDURE), marges(14, 16, 14, 16)));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    /**
     * Ascenseur sans bordure (Nimbus en dessine une autour de la zone visible par defaut).
     *
     * @param contenu le contenu.
     * @return le panneau a ascenseur.
     */
    public static javax.swing.JScrollPane defilement(java.awt.Component contenu) {
        javax.swing.JScrollPane s = new javax.swing.JScrollPane(contenu);
        s.setBorder(BorderFactory.createEmptyBorder());
        s.setViewportBorder(BorderFactory.createEmptyBorder());
        s.getVerticalScrollBar().setUnitIncrement(16);
        s.getHorizontalScrollBar().setUnitIncrement(16);
        return s;
    }

    /**
     * Couleurs de selection lisibles pour une liste (fond bleu tres clair, texte fonce).
     *
     * @param liste la liste.
     */
    public static void styliser(javax.swing.JList<?> liste) {
        liste.setSelectionBackground(ACCENT_PALE);
        liste.setSelectionForeground(ENCRE);
        liste.setBackground(SURFACE);
    }

    /**
     * Couleurs de selection lisibles pour un tableau.
     *
     * @param tableau le tableau.
     */
    public static void styliser(javax.swing.JTable tableau) {
        tableau.setSelectionBackground(ACCENT_PALE);
        tableau.setSelectionForeground(ENCRE);
        tableau.setBackground(SURFACE);
        tableau.getTableHeader().setFont(police(Font.BOLD, 12));
    }

    /**
     * Ecriture des complexites avec exposants (O(n^2) devient O(n^2)).
     *
     * @param complexite la complexite.
     * @return le texte a afficher.
     */
    public static String complexite(String complexite) {
        return complexite.replace("^2", "\u00b2").replace("^3", "\u00b3");
    }

    /**
     * Ascenseur avec une bordure fine (tableaux, listes).
     *
     * @param contenu le contenu.
     * @return le panneau a ascenseur.
     */
    public static javax.swing.JScrollPane defilementBorde(java.awt.Component contenu) {
        javax.swing.JScrollPane s = defilement(contenu);
        s.setBorder(BorderFactory.createLineBorder(BORDURE));
        return s;
    }

    /**
     * Panneau transparent (laisse voir le fond).
     *
     * @param layout disposition du contenu.
     * @return le panneau.
     */
    public static JPanel transparent(java.awt.LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    /**
     * Encadre d'information (fond colore pale, texte fonce).
     *
     * @param texte   le message.
     * @param largeur largeur du texte.
     * @param fond    couleur de fond.
     * @param encre   couleur du texte.
     * @return le panneau.
     */
    public static JPanel encadre(String texte, int largeur, Color fond, Color encre) {
        JPanel p = new JPanel(new java.awt.BorderLayout());
        p.setBackground(fond);
        p.setBorder(marges(10, 12, 10, 12));
        p.add(paragraphe(texte, largeur, encre));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }
}
