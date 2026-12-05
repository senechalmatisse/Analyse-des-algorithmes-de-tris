import os
import subprocess

from PyQt5.QtCore import Qt
from PyQt5.QtWidgets import (QApplication, QWidget, QPushButton, QVBoxLayout, QLabel, QDesktopWidget,
                             QInputDialog, QMessageBox)

from ComparaisonTri.vue.ComparaisonAlgorithmes import ComparaisonAlgorithmes, MESURES
from ComparaisonTri.vue.EcartType import EcartType

# Chemins relatifs au dossier src (d'ou sont lances les scripts)
CLASS_PATH = os.path.join("..", "build")
CHEMIN_JSON_SIMPLE = os.path.join("..", "lib", "json-simple-1.1.1.jar")
CLASSPATH_JAVA = CLASS_PATH + os.pathsep + CHEMIN_JSON_SIMPLE

CHEMIN_RESULTATS_MOYENS_JSON = "ComparaisonTri/modele/donnees/resultatsMoyensTris.json"
CHEMIN_RESULTATS_JSON = "ComparaisonTri/modele/donnees/resultatsTris.json"

# Liste de secours si le programme Java ne peut pas etre interroge
ALGORITHMES_PAR_DEFAUT = [
    "TriABulles", "TriCocktail", "TriPairImpair", "TriGnome", "TriAPeigne", "TriParSelection", "TriCycle",
    "TriParTas", "SmoothSort", "TriParInsertion", "TriParInsertionBinaire", "TriDeShell", "TriFusion",
    "TriFusionNaturel", "TimSort", "Quicksort", "QuicksortMedianeDe3", "Introsort", "PigeonholeSort", "TriRadixLSD",
]


def liste_algorithmes():
    """Demande au programme Java la liste a jour des algorithmes (catalogue unique)."""
    try:
        sortie = subprocess.run(["java", "-cp", CLASSPATH_JAVA, "Execution.Catalogue", "--noms"],
                                capture_output=True, text=True, timeout=30)
        noms = [ligne.strip() for ligne in sortie.stdout.splitlines() if ligne.strip()]
        return noms or ALGORITHMES_PAR_DEFAUT
    except (OSError, subprocess.SubprocessError):
        return ALGORITHMES_PAR_DEFAUT


class FenetreResultats(QWidget):
    """
    Fenetre des resultats : lance la comparaison de tous les algorithmes (programme Java) puis
    propose de visualiser un tri, de comparer les algorithmes ou d'afficher la dispersion des mesures.
    """

    def __init__(self, forme, taille, pourcentage, repartition, graine):
        super().__init__()

        self.setWindowTitle("Résultats")
        self.resize(460, 300)
        self.centrer()

        self.forme = forme
        self.taille = taille
        self.pourcentage = pourcentage
        self.repartition = repartition
        self.graine = graine

        self.init_widgets()
        self.init_layout()

        # Le calcul est lance apres l'affichage de la fenetre
        self.show()
        QApplication.processEvents()
        self.executer_programme_java()

    def init_widgets(self):
        """Initialise les widgets de la fenetre."""
        self.etiquette_resultats = QLabel(
            f"Forme du désordre : {self.forme}\n"
            f"Répartition : {self.repartition}\n"
            f"Taille du tableau : {self.taille}\n"
            f"Quantité de désordre : {self.pourcentage} %\n"
            f"Graine : {self.graine}"
        )
        self.etat = QLabel("Calcul en cours : chaque algorithme trie 20 tableaux différents...")
        self.etat.setWordWrap(True)

        self.bouton_afficher_tri = QPushButton("Visualiser un tri")
        self.bouton_comparer_tris = QPushButton("Comparer les algorithmes")
        self.bouton_ecart_type = QPushButton("Dispersion des mesures (écart-type)")
        self.bouton_afficher_tri.clicked.connect(self.lancer_affichage)
        self.bouton_comparer_tris.clicked.connect(self.lancer_comparaison)
        self.bouton_ecart_type.clicked.connect(self.lancer_ecart_type)

    def init_layout(self):
        """Initialise le layout de la fenetre."""
        layout = QVBoxLayout()
        layout.addWidget(self.etiquette_resultats)
        layout.addWidget(self.etat)
        layout.addWidget(self.bouton_afficher_tri)
        layout.addWidget(self.bouton_comparer_tris)
        layout.addWidget(self.bouton_ecart_type)
        self.setLayout(layout)

    def centrer(self):
        """Centre la fenetre sur l'ecran."""
        self.move(QDesktopWidget().availableGeometry().center() - self.rect().center())

    def executer_programme_java(self):
        """Execute la comparaison (programme Java) ; les parametres sont lus dans parametres.txt."""
        QApplication.setOverrideCursor(Qt.WaitCursor)
        try:
            resultat = subprocess.run(["java", "-cp", CLASSPATH_JAVA, "Execution.AvecInterface.ExecProgramme"],
                                      capture_output=True, text=True)
        finally:
            QApplication.restoreOverrideCursor()

        if resultat.returncode != 0:
            self.etat.setText("Erreur lors de l'exécution du programme Java.")
            QMessageBox.critical(self, "Erreur", resultat.stderr[-1500:] or "Le programme Java a échoué.")
        else:
            self.etat.setText("Calcul terminé. Résultats enregistrés dans ComparaisonTri/modele/donnees/.")

    def choisir_mesure(self, titre):
        """Boite de dialogue de choix d'une mesure ; renvoie sa cle ou None."""
        libelles = list(MESURES.values())
        choix, ok = QInputDialog.getItem(self, titre, "Mesure :", libelles, 0, False)
        if not ok:
            return None
        return list(MESURES)[libelles.index(choix)]

    def lancer_comparaison(self):
        """Histogramme des moyennes de tous les algorithmes pour la mesure choisie."""
        mesure = self.choisir_mesure("Comparaison des algorithmes")
        if mesure:
            ComparaisonAlgorithmes(CHEMIN_RESULTATS_MOYENS_JSON, mesure).afficher_histogramme(mesure)

    def lancer_ecart_type(self):
        """Boites a moustaches : dispersion de la mesure sur les differents tableaux."""
        mesure = self.choisir_mesure("Dispersion des mesures")
        if mesure:
            EcartType(CHEMIN_RESULTATS_JSON, mesure).afficher_ecart_type()

    def lancer_affichage(self):
        """Ouvre la visualisation (Java/Swing) de l'algorithme choisi sur le meme tableau."""
        algorithme, ok = QInputDialog.getItem(self, "Visualiser un tri", "Algorithme :", liste_algorithmes(), 0, False)
        if not ok:
            return
        if int(self.taille) > 2000:
            QMessageBox.information(self, "Taille importante",
                                    "Au-delà de 2 000 éléments, la visualisation est peu lisible : "
                                    "préférez une taille de 100 à 500.")
        commande = ["java", "-cp", CLASSPATH_JAVA, "ComparaisonTri.vue.FenetreVisualisation",
                    self.forme, self.taille, self.pourcentage, self.repartition, algorithme, self.graine]
        subprocess.Popen(commande)
