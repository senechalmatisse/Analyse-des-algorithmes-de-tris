package ComparaisonTri.controleur.application;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;

import ComparaisonTri.modele.application.CheminsProjet;
import ComparaisonTri.modele.application.DonneesCampagne;
import ComparaisonTri.modele.application.EtatTache;
import ComparaisonTri.modele.application.Mesure;
import ComparaisonTri.modele.application.ModeleApplication;
import ComparaisonTri.modele.application.ModeleResultats;
import ComparaisonTri.modele.application.ServicePython;
import ComparaisonTri.routeur.Destination;
import ComparaisonTri.vue.application.EcranResultats;

/**
 * Controleur de l'ecran "Resultats".
 */
public final class ControleurResultats implements EcranResultats.Actions, Destination {

    private final ModeleResultats modele;
    private final ModeleApplication application;
    private final EcranResultats vue;
    private final OuvreurDocuments ouvreur;
    private final ServicePython python = new ServicePython();
    private final List<File> fichiersOuverts = new ArrayList<>();
    private boolean pythonLance;
    private TacheDeFond<Integer> tache;

    /**
     * @param modele      le modele de l'ecran.
     * @param application l'etat global (dossier du projet).
     * @param vue         la vue.
     * @param ouvreur     l'ouvreur de documents.
     */
    public ControleurResultats(ModeleResultats modele, ModeleApplication application, EcranResultats vue,
                               OuvreurDocuments ouvreur) {
        this.modele = modele;
        this.application = application;
        this.vue = vue;
        this.ouvreur = ouvreur;
        vue.setActions(this);
    }

    @Override
    public JComponent getVue() {
        return vue;
    }

    @Override
    public void activer(Object contexte) {
        actualiserFichiers();
        if (contexte instanceof File) {
            choisirFichier((File) contexte);
        } else if (modele.getDonnees() == null && !modele.getFichiers().isEmpty()) {
            choisirFichier(modele.getFichiers().get(0));
        }
        if (!pythonLance) {
            pythonLance = true;
            rechercherPython();
        }
    }

    /** Recherche les fichiers de mesures disponibles (rapport, experiences, fichiers ouverts). */
    public void actualiserFichiers() {
        CheminsProjet c = application.getChemins();
        List<File> liste = new ArrayList<>();
        if (c.campagneRapport().isFile()) {
            liste.add(c.campagneRapport());
        }
        File[] experiences = c.mesExperiences().listFiles((d, nom) -> nom.toLowerCase().endsWith(".csv"));
        if (experiences != null) {
            Arrays.sort(experiences, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
            liste.addAll(Arrays.asList(experiences));
        }
        for (File f : fichiersOuverts) {
            if (!liste.contains(f)) {
                liste.add(f);
            }
        }
        modele.setFichiers(liste);
    }

    private void rechercherPython() {
        new SwingWorker<String[], Void>() {
            @Override
            protected String[] doInBackground() {
                return python.detecter();
            }

            @Override
            protected void done() {
                try {
                    modele.setPython(get());
                } catch (Exception e) {
                    modele.setPython(null);
                }
            }
        }.execute();
    }

    @Override
    public void choisirFichier(final File fichier) {
        if (modele.getDonnees() != null && fichier.equals(modele.getDonnees().getFichier())) {
            return;
        }
        new SwingWorker<DonneesCampagne, Void>() {
            @Override
            protected DonneesCampagne doInBackground() throws IOException {
                return DonneesCampagne.charger(fichier);
            }

            @Override
            protected void done() {
                try {
                    DonneesCampagne d = get();
                    if (!modele.getFichiers().contains(fichier)) {
                        fichiersOuverts.add(fichier);
                        actualiserFichiers();
                    }
                    modele.setDonnees(d);
                    modele.setDossierFigures(dossierFigures(fichier));
                } catch (Exception e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    JOptionPane.showMessageDialog(vue, "Impossible d'ouvrir " + fichier.getName() + " :\n"
                            + cause.getMessage(), "Fichier illisible", JOptionPane.WARNING_MESSAGE);
                    actualiserFichiers();
                }
            }
        }.execute();
    }

    /** Dossier de sortie de l'analyse Python d'un fichier (sous-dossiers figures et tableaux). */
    private File dossierAnalyse(File csv) {
        if (csv.equals(application.getChemins().campagneRapport())) {
            return application.getChemins().resultats();
        }
        return new File(csv.getParentFile(), csv.getName().replaceAll("\\.csv$", ""));
    }

    private File dossierFigures(File csv) {
        return new File(dossierAnalyse(csv), "figures");
    }

    @Override
    public void ouvrirAutreFichier() {
        JFileChooser choix = new JFileChooser(application.getChemins().resultats());
        choix.setDialogTitle("Ouvrir un fichier de mesures");
        choix.setFileFilter(new FileNameExtensionFilter("Fichier de mesures (CSV)", "csv"));
        if (choix.showOpenDialog(vue) == JFileChooser.APPROVE_OPTION) {
            choisirFichier(choix.getSelectedFile());
        }
    }

    @Override
    public void choisirExperience(String experience) {
        modele.setExperience(experience);
    }

    @Override
    public void choisirMesure(Mesure mesure) {
        modele.setMesure(mesure);
    }

    @Override
    public void choisirFiltre(String dimension, String valeur) {
        modele.setFiltre(dimension, valeur);
    }

    @Override
    public void basculerAlgorithme(String algorithme) {
        if (!modele.basculer(algorithme)) {
            JOptionPane.showMessageDialog(vue, "Huit courbes au plus peuvent \u00eatre affich\u00e9es en m\u00eame temps : d\u00e9cochez "
                    + "d'abord un algorithme.", "Trop de courbes", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    @Override
    public void choisirEchelleLog(boolean log) {
        modele.setEchelleLog(log);
    }

    @Override
    public void exporterImage() {
        JFileChooser choix = new JFileChooser(application.getChemins().mesExperiences().isDirectory()
                ? application.getChemins().mesExperiences() : new File(System.getProperty("user.home")));
        choix.setDialogTitle("Enregistrer le graphique");
        choix.setFileFilter(new FileNameExtensionFilter("Image PNG", "png"));
        choix.setSelectedFile(new File("graphique_" + modele.getExperience() + "_" + modele.getMesure().getColonneCSV()
                + ".png"));
        if (choix.showSaveDialog(vue) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File f = choix.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".png")) {
            f = new File(f.getParentFile(), f.getName() + ".png");
        }
        try {
            vue.getGraphique().exporterPNG(f);
            JOptionPane.showMessageDialog(vue, "Image enregistr\u00e9e :\n" + f.getAbsolutePath(), "Image enregistr\u00e9e",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(vue, "Impossible d'enregistrer l'image : " + e.getMessage(), "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void produireFigures() {
        final String[] commande = modele.getPython();
        final DonneesCampagne d = modele.getDonnees();
        final File script = application.getChemins().scriptAnalyse();
        if (commande == null || d == null) {
            return;
        }
        if (!script.isFile()) {
            JOptionPane.showMessageDialog(vue, "Le script d'analyse est introuvable :\n" + script.getAbsolutePath(),
                    "Script introuvable", JOptionPane.WARNING_MESSAGE);
            return;
        }
        final File dossier = dossierAnalyse(d.getFichier());
        tache = new TacheDeFond<Integer>(modele, "Production des figures avec Python\u2026") {
            @Override
            protected Integer calculer() throws IOException {
                return python.analyser(commande, script, d.getFichier(), dossier,
                        ligne -> avancer(0, 1, "Python : " + ligne), this);
            }

            @Override
            protected void reussite(Integer code) {
                if (code == 0) {
                    modele.setEtat(EtatTache.TERMINE, "Figures produites dans " + dossier.getAbsolutePath());
                    modele.setDossierFigures(new File(dossier, "figures"));
                } else {
                    modele.setEtat(EtatTache.ERREUR, "Le script Python s'est arr\u00eat\u00e9 sur une erreur (code " + code
                            + "). Dernier message : " + modele.getMessage());
                }
            }
        };
        tache.lancer();
    }

    @Override
    public void annulerFigures() {
        if (tache != null) {
            tache.annuler();
        }
    }

    @Override
    public void ouvrirDossierFigures() {
        File d = modele.getDossierFigures();
        if (d != null && !d.isDirectory()) {
            d = d.getParentFile();
        }
        ouvreur.ouvrir(d != null && d.isDirectory() ? d : application.getChemins().resultats());
    }

    @Override
    public void ouvrirFigure(File figure) {
        ouvreur.ouvrir(figure);
    }

    /** @return vrai si une analyse Python est en cours. */
    public boolean estOccupe() {
        return modele.getEtat().estEnCours();
    }

    /** Arrete l'analyse en cours (fermeture de l'application). */
    public void arreter() {
        annulerFigures();
    }
}
