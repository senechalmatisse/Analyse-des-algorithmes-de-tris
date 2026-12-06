#!/bin/bash
#
# $Author$
#
# $RCSfile$
#
# $Date$
#
# $Revision$
#
# FONCTION : Lancement de l'application graphique "Analyse des algorithmes de tri"
#            (a ouvrir par un double-clic, ou depuis un terminal)
#
# PARAMETRES : Ce programme ne prend aucun parametre
#

V_Vc_Dossier="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
V_Vc_Fichier_Jar="${V_Vc_Dossier}/AnalyseDesTris.jar"

#
# Affiche un message d'erreur dans une fenetre si possible, sinon dans le terminal
#   1: le message
#
afficher_erreur() {
  local P_E_Vc_Message="${1}"

  echo "${P_E_Vc_Message}" >&2
  if [ -n "$(command -v osascript)" ]; then
    osascript -e "display alert \"Analyse des tris\" message \"${P_E_Vc_Message}\"" > /dev/null 2>&1
  elif [ -n "$(command -v zenity)" ]; then
    zenity --error --title="Analyse des tris" --text="${P_E_Vc_Message}" > /dev/null 2>&1
  elif [ -n "$(command -v kdialog)" ]; then
    kdialog --error "${P_E_Vc_Message}" > /dev/null 2>&1
  fi
}

if [ -z "$(command -v java)" ]; then
  afficher_erreur "Java est introuvable. Installez Java 8 ou plus recent (par exemple depuis https://adoptium.net), puis relancez."
  exit 1
fi

# Le fichier AnalyseDesTris.jar est fourni ; s'il manque, on le reconstruit (JDK necessaire)
if [ ! -f "${V_Vc_Fichier_Jar}" ]; then
  cd "${V_Vc_Dossier}/src" || exit 1
  ./construireApplication.sh
  V_N_Code_Retour=$?
  if [ "${V_N_Code_Retour}" -ne "0" ]; then
    afficher_erreur "Impossible de construire l'application : un JDK (javac) est necessaire."
    exit 1
  fi
fi

cd "${V_Vc_Dossier}" || exit 1
java -jar "${V_Vc_Fichier_Jar}"
V_N_Code_Retour=$?
exit "${V_N_Code_Retour}"
