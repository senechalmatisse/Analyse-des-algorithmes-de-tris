package ComparaisonTri.vue.application.graphiques;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.JComponent;

import ComparaisonTri.vue.application.Theme;

/**
 * Affiche une image (figure PNG) en l'ajustant a la place disponible, sans la deformer.
 */
public final class VisionneuseImage extends JComponent {

    private static final long serialVersionUID = 1L;

    private BufferedImage image;
    private String message = "";

    /** Cree une visionneuse vide. */
    public VisionneuseImage() {
        setOpaque(true);
        setBackground(Theme.SURFACE);
    }

    /**
     * @param fichier l'image a afficher (ou null pour vider).
     * @param messageVide texte affiche s'il n'y a pas d'image.
     */
    public void afficher(File fichier, String messageVide) {
        image = null;
        message = messageVide;
        if (fichier != null) {
            try {
                image = ImageIO.read(fichier);
                if (image == null) {
                    message = "Format d'image non reconnu : " + fichier.getName();
                }
            } catch (IOException e) {
                message = "Impossible de lire l'image : " + e.getMessage();
            }
        }
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(500, 360);
    }

    @Override
    protected void paintComponent(Graphics graphique) {
        Graphics2D g = (Graphics2D) graphique.create();
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());
        if (image == null) {
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(Theme.police(Font.PLAIN, 13));
            g.setColor(Theme.ENCRE_SECONDAIRE);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(message, Math.max(8, (getWidth() - fm.stringWidth(message)) / 2), getHeight() / 2);
        } else {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            double echelle = Math.min(1.0, Math.min((getWidth() - 16) / (double) image.getWidth(),
                    (getHeight() - 16) / (double) image.getHeight()));
            int l = (int) Math.round(image.getWidth() * echelle);
            int h = (int) Math.round(image.getHeight() * echelle);
            g.drawImage(image, (getWidth() - l) / 2, (getHeight() - h) / 2, l, h, null);
        }
        g.dispose();
    }
}
