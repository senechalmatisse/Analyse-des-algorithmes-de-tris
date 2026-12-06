package ComparaisonTri.vue.application;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.Icon;
import javax.swing.JToggleButton;
import javax.swing.AbstractButton;
import javax.swing.JButton;

/**
 * Bouton plat de l'application, dessine de la meme facon sur tous les systemes.
 * <p>Trois styles : {@link Style#PRINCIPAL} (l'action principale de l'ecran, une seule par
 * ecran), {@link Style#SECONDAIRE} et {@link Style#DISCRET} (lien). Le focus clavier est
 * signale par un anneau de couleur.</p>
 */
public class Bouton extends JButton {

    private static final long serialVersionUID = 1L;

    /** Style d'un bouton. */
    public enum Style {
        /** Action principale : fond de couleur. */
        PRINCIPAL,
        /** Action secondaire : fond blanc borde. */
        SECONDAIRE,
        /** Action discrete : texte de couleur, sans fond. */
        DISCRET
    }

    private final Style style;

    /**
     * @param texte le texte du bouton.
     * @param style le style.
     */
    public Bouton(String texte, Style style) {
        this(texte, null, style);
    }

    /**
     * @param texte le texte du bouton.
     * @param icone l'icone (ou null).
     * @param style le style.
     */
    public Bouton(String texte, Icon icone, Style style) {
        super(texte, icone);
        this.style = style;
        preparer(this, style == Style.PRINCIPAL ? 15 : 13, style == Style.DISCRET ? 4 : 16);
    }

    static void preparer(AbstractButton b, int hauteurTexte, int margeHorizontale) {
        b.setFont(Theme.police(Font.BOLD, 13));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(Theme.marges(8, margeHorizontale, 8, margeHorizontale));
        b.setIconTextGap(8);
    }

    @Override
    public Dimension getPreferredSize() {
        return taille(this);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    static Dimension taille(AbstractButton b) {
        FontMetrics fm = b.getFontMetrics(b.getFont());
        Insets m = b.getInsets();
        int largeur = b.getText() == null || b.getText().isEmpty() ? 0 : fm.stringWidth(b.getText());
        int hauteur = fm.getHeight();
        if (b.getIcon() != null) {
            largeur += b.getIcon().getIconWidth() + (largeur > 0 ? b.getIconTextGap() : 0);
            hauteur = Math.max(hauteur, b.getIcon().getIconHeight());
        }
        return new Dimension(largeur + m.left + m.right, Math.max(34, hauteur + m.top + m.bottom));
    }

    @Override
    protected void paintComponent(Graphics graphique) {
        Graphics2D g = (Graphics2D) graphique.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean actif = isEnabled();
        boolean survol = getModel().isRollover();
        boolean appui = getModel().isArmed() && getModel().isPressed();
        Color fond;
        Color bord = null;
        Color encre;
        switch (style) {
            case PRINCIPAL:
                fond = !actif ? new Color(0xC9D3DE) : appui || survol ? Theme.ACCENT_FONCE : Theme.ACCENT;
                encre = Color.WHITE;
                break;
            case SECONDAIRE:
                fond = !actif ? Theme.FOND : appui ? Theme.ACCENT_PALE : survol ? new Color(0xF2F6FB) : Theme.SURFACE;
                bord = actif && survol ? Theme.ACCENT : Theme.BORDURE;
                encre = actif ? Theme.ENCRE : new Color(0xA0A6AD);
                break;
            default:
                fond = survol && actif ? Theme.ACCENT_PALE : null;
                encre = actif ? Theme.ACCENT_FONCE : new Color(0xA0A6AD);
                break;
        }
        peindre(this, g, fond, bord, encre);
        g.dispose();
    }

    static void peindre(AbstractButton b, Graphics2D g, Color fond, Color bord, Color encre) {
        int l = b.getWidth();
        int h = b.getHeight();
        if (fond != null) {
            g.setColor(fond);
            g.fillRoundRect(0, 0, l - 1, h - 1, 10, 10);
        }
        if (bord != null) {
            g.setColor(bord);
            g.drawRoundRect(0, 0, l - 1, h - 1, 10, 10);
        }
        if (b.isFocusOwner()) {
            g.setColor(new Color(Theme.ACCENT.getRed(), Theme.ACCENT.getGreen(), Theme.ACCENT.getBlue(), 150));
            g.setStroke(new BasicStroke(2f));
            g.drawRoundRect(1, 1, l - 3, h - 3, 10, 10);
        }
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(b.getFont());
        FontMetrics fm = g.getFontMetrics();
        String texte = b.getText() == null ? "" : b.getText();
        int largeurTexte = texte.isEmpty() ? 0 : fm.stringWidth(texte);
        Icon icone = b.getIcon();
        int largeurIcone = icone == null ? 0 : icone.getIconWidth() + (largeurTexte > 0 ? b.getIconTextGap() : 0);
        int x;
        if (b.getHorizontalAlignment() == LEFT || b.getHorizontalAlignment() == LEADING) {
            x = b.getInsets().left;
        } else {
            x = (l - largeurTexte - largeurIcone) / 2;
        }
        if (icone != null) {
            icone.paintIcon(b, g, x, (h - icone.getIconHeight()) / 2);
            x += largeurIcone;
        }
        g.setColor(encre);
        g.drawString(texte, x, (h - fm.getHeight()) / 2 + fm.getAscent());
    }

    /**
     * Bouton a deux etats, pour les choix exclusifs presentes cote a cote (segments).
     */
    public static class Bascule extends JToggleButton {

        private static final long serialVersionUID = 1L;

        /** @param texte le texte du bouton. */
        public Bascule(String texte) {
            super(texte);
            preparer(this, 13, 12);
            setFont(Theme.police(Font.PLAIN, 13));
            setBorder(Theme.marges(6, 12, 6, 12));
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = taille(this);
            return new Dimension(d.width, 32);
        }

        @Override
        protected void paintComponent(Graphics graphique) {
            Graphics2D g = (Graphics2D) graphique.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean choisi = isSelected();
            boolean survol = getModel().isRollover();
            Color fond = choisi ? Theme.ACCENT_PALE : survol ? new Color(0xF2F6FB) : Theme.SURFACE;
            Color bord = choisi ? Theme.ACCENT : Theme.BORDURE;
            Color encre = !isEnabled() ? new Color(0xA0A6AD) : choisi ? Theme.ACCENT_FONCE : Theme.ENCRE;
            setFont(Theme.police(choisi ? Font.BOLD : Font.PLAIN, 13));
            peindre(this, g, fond, bord, encre);
            g.dispose();
        }
    }
}
