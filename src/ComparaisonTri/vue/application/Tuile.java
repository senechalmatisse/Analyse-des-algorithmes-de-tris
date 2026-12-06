package ComparaisonTri.vue.application;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Carte cliquable (accueil) : icone, titre, description et invitation a ouvrir.
 */
public final class Tuile extends JButton {

    private static final long serialVersionUID = 1L;

    /**
     * @param icone       l'icone.
     * @param titre       le titre.
     * @param description une ou deux phrases.
     * @param invitation  texte du lien (ex. "Ouvrir").
     * @param largeur     largeur du texte en pixels.
     */
    public Tuile(final Icon icone, String titre, String description, String invitation, int largeur) {
        super();
        setLayout(new BorderLayout(14, 0));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(Theme.marges(16, 16, 14, 16));
        getAccessibleContext().setAccessibleName(titre);

        JLabel pastille = new JLabel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphique) {
                Graphics2D g = (Graphics2D) graphique.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(Theme.ACCENT_PALE);
                g.fillOval(0, 0, 40, 40);
                icone.paintIcon(this, g, (40 - icone.getIconWidth()) / 2, (40 - icone.getIconHeight()) / 2);
                g.dispose();
            }
        };
        pastille.setPreferredSize(new Dimension(40, 40));
        JPanel gauche = Theme.transparent(new BorderLayout());
        gauche.add(pastille, BorderLayout.NORTH);

        JPanel textes = Theme.transparent(null);
        textes.setLayout(new BoxLayout(textes, BoxLayout.Y_AXIS));
        textes.add(Theme.sousTitre(titre));
        textes.add(Box.createVerticalStrut(4));
        textes.add(Theme.paragraphe(description, largeur, Theme.ENCRE_SECONDAIRE));
        textes.add(Box.createVerticalStrut(8));
        JLabel lien = Theme.texte(invitation + "  \u2192");
        lien.setForeground(Theme.ACCENT_FONCE);
        lien.setFont(lien.getFont().deriveFont(java.awt.Font.BOLD));
        textes.add(lien);

        add(gauche, BorderLayout.WEST);
        add(textes, BorderLayout.CENTER);
    }

    @Override
    protected void paintComponent(Graphics graphique) {
        Graphics2D g = (Graphics2D) graphique.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean survol = getModel().isRollover() || isFocusOwner();
        g.setColor(Theme.SURFACE);
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g.setColor(survol ? Theme.ACCENT : Theme.BORDURE);
        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        if (survol) {
            g.setColor(new Color(Theme.ACCENT.getRed(), Theme.ACCENT.getGreen(), Theme.ACCENT.getBlue(), 60));
            g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);
        }
        g.dispose();
    }
}
