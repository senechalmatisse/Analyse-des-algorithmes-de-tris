from PyQt5.QtWidgets import QMessageBox


class VerifParamsVue:
    """Verification des parametres saisis dans l'interface graphique."""

    TAILLE_MAX = 50_000_000

    @staticmethod
    def champs_nonvides(taille, pourcentage):
        """
        Verifie que tous les champs obligatoires sont remplis
        et affiche un message d'erreur si ce n'est pas le cas.
        """
        if not (taille and pourcentage):
            QMessageBox.warning(None, "Champs vides", "Veuillez remplir la taille et le pourcentage de désordre.")
            return False
        return True

    @staticmethod
    def entiers(taille, pourcentage):
        """
        Verifie que taille et pourcentage sont des entiers
        et affiche un message d'erreur si ce n'est pas le cas.
        """
        if not taille.isdigit() or not pourcentage.isdigit():
            QMessageBox.warning(None, "Valeurs invalides",
                                "La taille du tableau et le pourcentage de désordre doivent être des entiers positifs.")
            return False
        return True

    @staticmethod
    def taille_valide(taille):
        """Verifie que la taille est strictement positive et raisonnable."""
        if not 1 <= int(taille) <= VerifParamsVue.TAILLE_MAX:
            QMessageBox.warning(None, "Valeur invalide",
                                f"La taille doit être comprise entre 1 et {VerifParamsVue.TAILLE_MAX:,}.".replace(",", " "))
            return False
        return True

    @staticmethod
    def pourcentage_valide(pourcentage):
        """
        Verifie que pourcentage est un pourcentage valide (compris entre 0 et 100)
        et affiche un message d'erreur si ce n'est pas le cas.
        """
        if not 0 <= int(pourcentage) <= 100:
            QMessageBox.warning(None, "Valeur invalide", "Le pourcentage de désordre doit être compris entre 0 et 100 inclus.")
            return False
        return True

    @staticmethod
    def graine_valide(graine):
        """La graine est facultative ; si elle est donnee, ce doit etre un entier."""
        if graine == "":
            return True
        try:
            int(graine)
            return True
        except ValueError:
            QMessageBox.warning(None, "Valeur invalide", "La graine doit être un entier (ou rester vide).")
            return False

    @staticmethod
    def est_valide(taille, pourcentage, graine=""):
        """Verifie si tous les parametres sont valides."""
        return (VerifParamsVue.champs_nonvides(taille, pourcentage) and
                VerifParamsVue.entiers(taille, pourcentage) and
                VerifParamsVue.taille_valide(taille) and
                VerifParamsVue.pourcentage_valide(pourcentage) and
                VerifParamsVue.graine_valide(graine))
