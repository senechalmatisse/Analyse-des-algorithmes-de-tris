package ComparaisonTri.controleur.application;

import java.awt.Desktop;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import ComparaisonTri.vue.application.FenetreTexte;

/**
 * Ouvre les documents du projet (PDF, pages HTML, dossiers, images) avec les applications du
 * systeme, et affiche les textes Markdown (README) directement dans l'application.
 */
public final class OuvreurDocuments {

    private final Window parent;

    /** @param parent la fenetre principale (pour les messages). */
    public OuvreurDocuments(Window parent) {
        this.parent = parent;
    }

    /**
     * Ouvre un fichier ou un dossier.
     *
     * @param fichier le fichier.
     */
    public void ouvrir(final File fichier) {
        if (fichier == null || !fichier.exists()) {
            JOptionPane.showMessageDialog(parent, "Le fichier suivant est introuvable :\n"
                    + (fichier == null ? "?" : fichier.getAbsolutePath()), "Fichier introuvable",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (fichier.getName().toLowerCase().endsWith(".md")) {
            try {
                String texte = new String(Files.readAllBytes(fichier.toPath()), StandardCharsets.UTF_8);
                afficherTexte(fichier.getName(), texte);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(parent, "Impossible de lire " + fichier.getName() + " : " + e.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }
        // l'ouverture peut prendre un moment : hors du fil de l'interface
        Thread t = new Thread(() -> {
            if (!parDesktop(fichier) && !parCommande(fichier.getAbsolutePath())) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(parent,
                        "Aucune application n'a pu ouvrir ce fichier. Vous pouvez l'ouvrir vous-m\u00eame :\n"
                                + fichier.getAbsolutePath(), "Ouverture impossible", JOptionPane.INFORMATION_MESSAGE));
            }
        }, "ouverture-document");
        t.setDaemon(true);
        t.start();
    }

    /**
     * Ouvre une adresse web dans le navigateur.
     *
     * @param adresse l'adresse.
     */
    public void ouvrirLien(final String adresse) {
        Thread t = new Thread(() -> {
            boolean ok = false;
            try {
                if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    Desktop.getDesktop().browse(new URI(adresse));
                    ok = true;
                }
            } catch (Exception e) {
                ok = false;
            }
            if (!ok && !parCommande(adresse)) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(parent,
                        "Ouvrez cette adresse dans votre navigateur :\n" + adresse, "Lien", JOptionPane.INFORMATION_MESSAGE));
            }
        }, "ouverture-lien");
        t.setDaemon(true);
        t.start();
    }

    /**
     * Affiche un texte Markdown dans une fenetre de l'application.
     *
     * @param titre le titre.
     * @param texte le texte.
     */
    public void afficherTexte(String titre, String texte) {
        new FenetreTexte(parent, titre, texte, lien -> {
            if (lien.startsWith("http")) {
                ouvrirLien(lien);
            }
        }).setVisible(true);
    }

    private static boolean parDesktop(File fichier) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(fichier);
                return true;
            }
        } catch (Exception e) {
            // pas d'application associee : on essaie la commande du systeme
        }
        return false;
    }

    private static boolean parCommande(String chemin) {
        String os = System.getProperty("os.name", "").toLowerCase();
        String[] commande;
        if (os.contains("win")) {
            commande = new String[]{"rundll32", "url.dll,FileProtocolHandler", chemin};
        } else if (os.contains("mac")) {
            commande = new String[]{"open", chemin};
        } else {
            commande = new String[]{"xdg-open", chemin};
        }
        try {
            Process p = new ProcessBuilder(commande).redirectErrorStream(true).start();
            p.getInputStream().close();
            return !p.waitFor(5, TimeUnit.SECONDS) || p.exitValue() == 0;
        } catch (IOException e) {
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
