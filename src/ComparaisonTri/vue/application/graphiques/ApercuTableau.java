package ComparaisonTri.vue.application.graphiques;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Arrays;

import javax.swing.JComponent;

import ComparaisonTri.vue.application.Formats;
import ComparaisonTri.vue.application.Theme;

/**
 * Apercu d'un petit tableau : une barre par element, en couleur si l'element n'est pas a sa
 * place. On voit ainsi d'un coup d'oeil la quantite et la repartition du desordre.
 */
public final class ApercuTableau extends JComponent {

    private static final long serialVersionUID = 1L;

    /** Couleur d'un element a sa place. */
    public static final Color EN_PLACE = new Color(0xB4BEC9);
    /** Couleur d'un element deplace. */
    public static final Color DEPLACE = new Color(0xF47230);

    private int[] valeurs = new int[0];
    private boolean[] deplace = new boolean[0];
    private int nombreDeplaces;

    /** Cree un apercu vide. */
    public ApercuTableau() {
        setOpaque(true);
        setBackground(Theme.SURFACE);
    }

    /** @param tableau le tableau a montrer. */
    public void setTableau(int[] tableau) {
        this.valeurs = tableau.clone();
        int[] trie = tableau.clone();
        Arrays.sort(trie);
        deplace = new boolean[tableau.length];
        nombreDeplaces = 0;
        for (int i = 0; i < tableau.length; i++) {
            deplace[i] = tableau[i] != trie[i];
            nombreDeplaces += deplace[i] ? 1 : 0;
        }
        setToolTipText(Formats.entier(nombreDeplaces) + " \u00e9l\u00e9ment(s) sur " + Formats.entier(tableau.length)
                + " ne sont pas \u00e0 leur place");
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(240, 92);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(120, 92);
    }

    @Override
    protected void paintComponent(Graphics graphique) {
        Graphics2D g = (Graphics2D) graphique.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setFont(Theme.police(Font.PLAIN, 11));
        FontMetrics fm = g.getFontMetrics();
        int hauteurLegende = fm.getHeight() + 4;
        int n = valeurs.length;
        if (n > 0) {
            int max = 1;
            int min = Integer.MAX_VALUE;
            for (int v : valeurs) {
                max = Math.max(max, v);
                min = Math.min(min, v);
            }
            int hauteur = getHeight() - hauteurLegende - 2;
            int colonnes = Math.min(n, Math.max(1, getWidth()));
            double largeur = getWidth() / (double) colonnes;
            for (int c = 0; c < colonnes; c++) {
                // une colonne regroupe plusieurs elements quand le tableau est grand : on montre leur
                // valeur moyenne, en couleur si l'un d'eux n'est pas a sa place
                int debut = (int) ((long) c * n / colonnes);
                int fin = (int) ((long) (c + 1) * n / colonnes);
                double somme = 0;
                boolean unDeplace = false;
                for (int i = debut; i < fin; i++) {
                    somme += valeurs[i];
                    unDeplace |= deplace[i];
                }
                double moyenne = somme / Math.max(1, fin - debut);
                double fraction = max == min ? 1 : 0.08 + 0.92 * (moyenne - min) / (max - min);
                int h = (int) Math.round(fraction * hauteur);
                int x = (int) Math.round(c * largeur);
                int l = Math.max(1, (int) Math.round((c + 1) * largeur) - x - (largeur >= 4 ? 1 : 0));
                g.setColor(unDeplace ? DEPLACE : EN_PLACE);
                g.fillRect(x, hauteur - h, l, h);
            }
        }
        // legende
        int y = getHeight() - fm.getDescent() - 1;
        int x = 0;
        g.setColor(EN_PLACE);
        g.fillRect(x, y - fm.getAscent() + 2, 9, 9);
        g.setColor(Theme.ENCRE_SECONDAIRE);
        g.drawString("\u00e0 sa place", x + 13, y);
        x += 13 + fm.stringWidth("\u00e0 sa place") + 14;
        g.setColor(DEPLACE);
        g.fillRect(x, y - fm.getAscent() + 2, 9, 9);
        g.setColor(Theme.ENCRE_SECONDAIRE);
        g.drawString("pas \u00e0 sa place (" + Formats.entier(nombreDeplaces) + " sur " + Formats.entier(n) + ")", x + 13, y);
        g.dispose();
    }
}
