import random
import sys

from PyQt5.QtWidgets import (QApplication, QWidget, QPushButton, QVBoxLayout, QLabel, QLineEdit,
                             QDesktopWidget, QComboBox, QFormLayout)

from ComparaisonTri.controleur.VerifParamsVue import VerifParamsVue
from ComparaisonTri.vue.FenetreResultats import FenetreResultats

# Libelle affiche -> code compris par le programme Java
FORMES = {
    "Mélange (chaque élément choisi change de place)": "mel",
    "Décroissant (bloc à l'envers)": "dec",
    "Alterné (grand, petit, grand, petit...)": "alt",
    "Local (petits déplacements)": "loc",
    "Éléments étrangers (ajouts dans un tableau trié)": "ext",
}

REPARTITIONS = {
    "Début du tableau": "debut",
    "Milieu du tableau": "milieu",
    "Fin du tableau": "fin",
    "Plusieurs zones (4)": "zones",
    "Partout (uniforme)": "uniforme",
}


class FenetrePrincipale(QWidget):
    """
    Fenetre principale : saisie des parametres du generateur de tableaux.
    Le desordre est decrit par sa quantite (pourcentage d'elements deplaces), sa repartition
    (ou se trouvent ces elements) et sa forme (comment ils sont permutes).
    """

    def __init__(self):
        super().__init__()

        self.setWindowTitle("Analyse des algorithmes de tri")
        self.resize(520, 320)
        self.centrer()

        self.initWidgets()
        self.initLayout()

    def initWidgets(self):
        """Initialise les widgets de la fenetre."""
        self.combo_forme = QComboBox()
        self.combo_forme.addItems(list(FORMES))

        self.combo_repartition = QComboBox()
        self.combo_repartition.addItems(list(REPARTITIONS))
        self.combo_repartition.setCurrentText("Partout (uniforme)")

        self.taille = QLineEdit("1000")
        self.pourcentage = QLineEdit("30")
        self.graine = QLineEdit(str(random.randint(1, 10 ** 6)))
        self.graine.setToolTip("Même graine = même tableau (pour reproduire une expérience). Laisser vide pour un tirage aléatoire.")

        self.bouton = QPushButton("Lancer la comparaison")
        self.bouton.clicked.connect(self.afficher_resultats)

        self.aide = QLabel("Conseil : pour la visualisation, une taille de 100 à 500 éléments est la plus lisible.")
        self.aide.setWordWrap(True)

    def initLayout(self):
        """Initialise le layout de la fenetre."""
        formulaire = QFormLayout()
        formulaire.addRow("Taille du tableau :", self.taille)
        formulaire.addRow("Quantité de désordre (%) :", self.pourcentage)
        formulaire.addRow("Répartition du désordre :", self.combo_repartition)
        formulaire.addRow("Forme du désordre :", self.combo_forme)
        formulaire.addRow("Graine (facultatif) :", self.graine)

        layout = QVBoxLayout()
        layout.addLayout(formulaire)
        layout.addWidget(self.aide)
        layout.addWidget(self.bouton)
        self.setLayout(layout)

    def centrer(self):
        """Centre la fenetre principale sur l'ecran."""
        self.move(QDesktopWidget().availableGeometry().center() - self.rect().center())

    def afficher_resultats(self):
        """Affiche la fenetre des resultats avec les parametres entres."""
        forme = FORMES[self.combo_forme.currentText()]
        repartition = REPARTITIONS[self.combo_repartition.currentText()]
        taille = self.taille.text().replace(" ", "")
        pourcentage = self.pourcentage.text().replace(" ", "")
        graine = self.graine.text().replace(" ", "")

        if not VerifParamsVue.est_valide(taille, pourcentage, graine):
            return

        if graine == "":
            graine = str(random.randint(1, 10 ** 6))
            self.graine.setText(graine)

        self.sauvegarde_parametres(forme, taille, pourcentage, repartition, graine)

        self.fenetre_resultats = FenetreResultats(forme, taille, pourcentage, repartition, graine)
        self.fenetre_resultats.show()

    def sauvegarde_parametres(self, forme, taille, pourcentage, repartition, graine):
        """Sauvegarde les parametres dans le fichier lu par le programme Java."""
        with open("Execution/Configuration/parametres.txt", "w", encoding="utf-8") as fichier:
            for parametre in [forme, taille, pourcentage, repartition, graine]:
                fichier.write(f"{parametre}\n")

    def closeEvent(self, event):
        """Ferme toutes les fenetres a la fermeture de la fenetre principale."""
        QApplication.closeAllWindows()


if __name__ == "__main__":
    app = QApplication(sys.argv)
    fenetrePrincipale = FenetrePrincipale()
    fenetrePrincipale.show()
    sys.exit(app.exec_())
