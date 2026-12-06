package ComparaisonTri.vue.application;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import ComparaisonTri.routeur.Route;

/**
 * Barre de navigation (a gauche de la fenetre) : un bouton par ecran, puis les documents.
 */
public final class BarreLaterale extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Color SURVOL = new Color(0x263340);
    private static final Color CHOISI = new Color(0x2E3D4D);

    private final Map<Route, Element> elements = new EnumMap<>(Route.class);
    private final JPanel liens = new JPanel();
    private Route choisie;

    /** @param ecouteur appele quand l'utilisateur choisit un ecran. */
    public BarreLaterale(final Consumer<Route> ecouteur) {
        super(new BorderLayout());
        setBackground(Theme.LATERAL);
        setPreferredSize(new Dimension(212, 100));

        JPanel haut = new JPanel();
        haut.setOpaque(false);
        haut.setLayout(new BoxLayout(haut, BoxLayout.Y_AXIS));
        haut.setBorder(Theme.marges(20, 18, 16, 12));
        JLabel nom = new JLabel("Analyse des tris");
        nom.setFont(Theme.police(Font.BOLD, 17));
        nom.setForeground(Color.WHITE);
        JLabel sous = new JLabel("Efficacit\u00e9 et d\u00e9sordre");
        sous.setFont(Theme.police(Font.PLAIN, 12));
        sous.setForeground(Theme.LATERAL_TEXTE);
        haut.add(nom);
        haut.add(Box.createVerticalStrut(2));
        haut.add(sous);

        JPanel navigation = new JPanel();
        navigation.setOpaque(false);
        navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));
        navigation.setBorder(Theme.marges(4, 8, 4, 8));
        for (final Route r : Route.values()) {
            Element e = new Element(r.getLibelle(), icone(r));
            e.setToolTipText(r.getDescription());
            e.addActionListener(a -> ecouteur.accept(r));
            elements.put(r, e);
            navigation.add(e);
            navigation.add(Box.createVerticalStrut(2));
        }

        liens.setOpaque(false);
        liens.setLayout(new BoxLayout(liens, BoxLayout.Y_AXIS));
        liens.setBorder(Theme.marges(8, 8, 14, 8));
        JLabel titreLiens = new JLabel("DOCUMENTS");
        titreLiens.setFont(Theme.police(Font.BOLD, 11));
        titreLiens.setForeground(new Color(0x8A97A6));
        titreLiens.setBorder(Theme.marges(0, 10, 6, 0));
        liens.add(titreLiens);

        JPanel centre = new JPanel(new BorderLayout());
        centre.setOpaque(false);
        centre.add(navigation, BorderLayout.NORTH);
        add(haut, BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
        add(liens, BorderLayout.SOUTH);
    }

    /**
     * @param route une route.
     * @return l'icone de la route.
     */
    public static Icones.Nom nomIcone(Route route) {
        switch (route) {
            case ACCUEIL:
                return Icones.Nom.ACCUEIL;
            case COMPARER:
                return Icones.Nom.COMPARER;
            case VISUALISER:
                return Icones.Nom.VOIR;
            case EXPERIMENTER:
                return Icones.Nom.EXPERIMENTER;
            case RESULTATS:
                return Icones.Nom.RESULTATS;
            case ALGORITHMES:
                return Icones.Nom.ALGORITHMES;
            default:
                return Icones.Nom.VERIFIER;
        }
    }

    private static Icon icone(Route route) {
        return Icones.icone(nomIcone(route), 18, Theme.LATERAL_TEXTE);
    }

    /**
     * Ajoute un lien en bas de la barre (documents, aide).
     *
     * @param libelle le texte.
     * @param nom     l'icone.
     * @param action  l'action.
     */
    public void ajouterLien(String libelle, Icones.Nom nom, ActionListener action) {
        Element e = new Element(libelle, Icones.icone(nom, 16, Theme.LATERAL_TEXTE));
        e.setFont(Theme.police(Font.PLAIN, 12));
        e.addActionListener(action);
        liens.add(e);
    }

    /** @param route l'ecran a montrer comme selectionne. */
    public void selectionner(Route route) {
        choisie = route;
        for (Map.Entry<Route, Element> e : elements.entrySet()) {
            e.getValue().choisi = e.getKey() == route;
            e.getValue().repaint();
        }
    }

    /** @return l'ecran selectionne. */
    public Route getChoisie() {
        return choisie;
    }

    /** Element de navigation. */
    private static final class Element extends JButton {
        private static final long serialVersionUID = 1L;
        private boolean choisi;

        Element(String texte, Icon icone) {
            super(texte, icone);
            setFont(Theme.police(Font.PLAIN, 14));
            setForeground(Theme.LATERAL_TEXTE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setHorizontalAlignment(LEFT);
            setBorder(Theme.marges(8, 12, 8, 8));
            setIconTextGap(12);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(180, Math.max(36, fm.getHeight() + 16));
        }

        @Override
        protected void paintComponent(Graphics graphique) {
            Graphics2D g = (Graphics2D) graphique.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (choisi || getModel().isRollover()) {
                g.setColor(choisi ? CHOISI : SURVOL);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            if (choisi) {
                g.setColor(Theme.ACCENT);
                g.fillRoundRect(0, 7, 4, getHeight() - 14, 4, 4);
            }
            if (isFocusOwner()) {
                g.setColor(new Color(255, 255, 255, 70));
                g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
            }
            int x = getInsets().left;
            Icon icone = getIcon();
            if (icone != null) {
                icone.paintIcon(this, g, x, (getHeight() - icone.getIconHeight()) / 2);
                x += icone.getIconWidth() + getIconTextGap();
            }
            g.setFont(choisi ? getFont().deriveFont(Font.BOLD) : getFont());
            g.setColor(choisi ? Color.WHITE : Theme.LATERAL_TEXTE);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(getText(), x, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }
}
