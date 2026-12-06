package ComparaisonTri.vue;

import ComparaisonTri.modele.instrumentation.LecteurTrace;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.JPanel;

import ComparaisonTri.modele.instrumentation.Observateur;

/**
 * Panneau qui dessine le tableau en cours de tri sous forme de barres verticales.
 * <p>Code couleur (inspire de "The Sound of Sorting") :</p>
 * <ul>
 *   <li>jaune : elements compares ;</li>
 *   <li>rouge : elements ecrits ou echanges ;</li>
 *   <li>bleu clair : elements lus ;</li>
 *   <li>vert : tableau trie (fin du tri).</li>
 * </ul>
 *
 * @see JPanel
 */
public class AffichageTableau extends JPanel {

    private static final long serialVersionUID = 1L;

    public static final Color FOND = new Color(0xFC, 0xFC, 0xFB);
    public static final Color BARRE = new Color(0x5B, 0x6B, 0x7F);
    public static final Color COMPARAISON = new Color(0xE8, 0xA3, 0x17);
    public static final Color ECRITURE = new Color(0xD6, 0x45, 0x45);
    public static final Color LECTURE = new Color(0x7F, 0xB3, 0xE0);
    public static final Color TRIE = new Color(0x3C, 0x9D, 0x5D);
    public static final Color TEXTE = new Color(0x22, 0x22, 0x22);

    /** Nombre maximal d'operations recentes mises en evidence. */
    private static final int MARQUES_MAX = 48;

    private final LecteurTrace lecteur;

    /** Titre affiche en haut a droite (captures d'ecran), ou null. */
    private String titre;

    /** Indices et types des dernieres operations a mettre en evidence. */
    private final int[] marquesIndice = new int[MARQUES_MAX];
    private final int[] marquesType = new int[MARQUES_MAX];
    private int nombreMarques;

    /**
     * @param lecteur le lecteur de trace a afficher.
     */
    public AffichageTableau(LecteurTrace lecteur) {
        this.lecteur = lecteur;
        setBackground(FOND);
        setPreferredSize(new Dimension(1200, 600));
    }

    /**
     * @param titre titre affiche en haut a droite du panneau (utile pour les captures), ou null.
     */
    public void setTitre(String titre) {
        this.titre = titre;
        repaint();
    }

    /** @return le lecteur de trace affiche. */
    public LecteurTrace getLecteur() {
        return lecteur;
    }

    /**
     * Met en evidence les operations comprises entre deux positions de la trace
     * (en general, celles rejouees depuis le dernier affichage).
     *
     * @param debut premiere operation (incluse).
     * @param fin   derniere operation (exclue).
     */
    public void marquerOperations(int debut, int fin) {
        nombreMarques = 0;
        int premier = Math.max(debut, fin - MARQUES_MAX / 2);
        for (int k = premier; k < fin && nombreMarques < MARQUES_MAX - 1; k++) {
            int type = lecteur.type(k);
            switch (type) {
                case Observateur.COMPARAISON:
                    ajouterMarque(lecteur.a(k), type);
                    ajouterMarque(lecteur.b(k), type);
                    break;
                case Observateur.ECHANGE:
                    ajouterMarque(lecteur.a(k), Observateur.ECRITURE);
                    ajouterMarque(lecteur.b(k), Observateur.ECRITURE);
                    break;
                case Observateur.ECRITURE:
                case Observateur.LECTURE:
                    ajouterMarque(lecteur.a(k), type);
                    break;
                default:
                    break; // memoire auxiliaire : pas de case du tableau a mettre en evidence
            }
        }
        repaint();
    }

    /** Supprime les mises en evidence. */
    public void effacerMarques() {
        nombreMarques = 0;
        repaint();
    }

    private void ajouterMarque(int indice, int type) {
        if (indice >= 0 && nombreMarques < MARQUES_MAX) {
            marquesIndice[nombreMarques] = indice;
            marquesType[nombreMarques] = type;
            nombreMarques++;
        }
    }

    @Override
    protected void paintComponent(Graphics graphique) {
        super.paintComponent(graphique);
        Graphics2D g = (Graphics2D) graphique;
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int largeur = getWidth();
        int hauteur = getHeight();
        int margeGauche = 16;
        int margeDroite = 16;
        int margeHaut = 56;
        int margeBas = 16;
        int zoneLargeur = largeur - margeGauche - margeDroite;
        int zoneHauteur = hauteur - margeHaut - margeBas;
        int n = lecteur.taille();
        if (n == 0 || zoneLargeur <= 0 || zoneHauteur <= 0) {
            return;
        }

        double pas = zoneLargeur / (double) n;
        int ecart = pas >= 4 ? 1 : 0;
        boolean termine = lecteur.estTermine();

        // Barres
        for (int i = 0; i < n; i++) {
            int x = margeGauche + (int) Math.floor(i * pas);
            int xSuivant = margeGauche + (int) Math.floor((i + 1) * pas);
            int l = Math.max(1, xSuivant - x - ecart);
            int h = Math.max(1, (int) Math.round(zoneHauteur * (lecteur.valeur(i) + 1) / (double) (lecteur.getValeurMax() + 1)));
            g.setColor(termine ? TRIE : BARRE);
            g.fillRect(x, margeHaut + zoneHauteur - h, l, h);
        }

        // Mises en evidence (les ecritures sont dessinees en dernier pour rester visibles)
        if (!termine) {
            int[] ordre = {Observateur.LECTURE, Observateur.COMPARAISON, Observateur.ECRITURE};
            for (int type : ordre) {
                for (int m = 0; m < nombreMarques; m++) {
                    if (marquesType[m] != type) {
                        continue;
                    }
                    int i = marquesIndice[m];
                    if (i >= n) {
                        continue;
                    }
                    int x = margeGauche + (int) Math.floor(i * pas);
                    int xSuivant = margeGauche + (int) Math.floor((i + 1) * pas);
                    int l = Math.max(2, xSuivant - x - ecart);
                    int h = Math.max(1, (int) Math.round(zoneHauteur * (lecteur.valeur(i) + 1) / (double) (lecteur.getValeurMax() + 1)));
                    g.setColor(type == Observateur.ECRITURE ? ECRITURE : type == Observateur.COMPARAISON ? COMPARAISON : LECTURE);
                    g.fillRect(x, margeHaut + zoneHauteur - h, l, h);
                }
            }
        }

        // Compteurs
        // espace insecable classique (certaines polices n'ont pas l'espace fine des versions recentes de Java)
        java.text.DecimalFormatSymbols symboles = java.text.DecimalFormatSymbols.getInstance(Locale.FRANCE);
        symboles.setGroupingSeparator('\u00a0');
        NumberFormat format = new java.text.DecimalFormat("#,##0", symboles);
        g.setColor(TEXTE);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        FontMetrics fm = g.getFontMetrics();
        String ligne1 = "Comparaisons : " + format.format(lecteur.getComparaisons())
                + "     Lectures : " + format.format(lecteur.getLectures())
                + "     \u00c9critures : " + format.format(lecteur.getEcritures())
                + "     M\u00e9moire auxiliaire : " + format.format(lecteur.getAccesAuxiliaires());
        String ligne2 = "Op\u00e9ration " + format.format(lecteur.getPosition()) + " / " + format.format(lecteur.nombreEtapes())
                + (lecteur.estTronquee() ? "   (trace tronqu\u00e9e : tableau trop grand)" : "")
                + (termine ? "   \u2013   Tableau tri\u00e9" : "");
        g.drawString(ligne1, margeGauche, 8 + fm.getAscent());
        g.setColor(new Color(0x55, 0x55, 0x55));
        g.drawString(ligne2, margeGauche, 8 + fm.getAscent() + fm.getHeight());
        if (titre != null) {
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
            FontMetrics fmTitre = g.getFontMetrics();
            g.setColor(TEXTE);
            int xTitre = largeur - margeDroite - fmTitre.stringWidth(titre);
            int yTitre = 8 + fmTitre.getAscent();
            // panneau etroit (mode duel) : le titre descend d'une ligne pour ne pas chevaucher les compteurs
            if (margeGauche + fm.stringWidth(ligne1) + 20 > xTitre) {
                yTitre += fm.getHeight();
                if (margeGauche + fm.stringWidth(ligne2) + 20 > xTitre) {
                    xTitre = Math.max(margeGauche, xTitre);
                    yTitre += fm.getHeight();
                }
            }
            g.drawString(titre, xTitre, yTitre);
        }

        // Ligne de base
        g.setColor(new Color(0xD0, 0xD0, 0xD0));
        g.setStroke(new BasicStroke(1f));
        g.drawLine(margeGauche, margeHaut + zoneHauteur, margeGauche + zoneLargeur, margeHaut + zoneHauteur);
    }
}
