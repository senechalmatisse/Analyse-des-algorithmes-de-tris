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
# FONCTION : Lancement de l'application graphique complete (accueil, comparaison,
#            visualisation, experiences, resultats, algorithmes, tests)
#
# PARAMETRES : Ce programme ne prend aucun parametre
#              Il doit etre lance depuis le dossier src
#

V_Vc_Class_Path="../build"
V_Vc_Json_Simple_Path="../lib/json-simple-1.1.1.jar"
V_Vc_Junit_Path="../lib/junit-4.9.jar"

case "$(uname -s)" in
  MINGW*|CYGWIN*|MSYS*) V_Vc_Separateur=";" ;;
  *) V_Vc_Separateur=":" ;;
esac

if [ -z "$(command -v java)" ]; then
  echo "Erreur : java est introuvable. Installez Java 8 ou plus recent." >&2
  exit 1
fi

# Compilation si necessaire
if [ ! -f "${V_Vc_Class_Path}/Execution/Application.class" ]; then
  ./compil.sh
  V_N_Code_Retour=$?
  if [ "${V_N_Code_Retour}" -ne "0" ]; then
    echo "Erreur de compilation : l'application ne peut pas etre lancee." >&2
    exit 1
  fi
fi

java -cp "${V_Vc_Class_Path}${V_Vc_Separateur}${V_Vc_Json_Simple_Path}${V_Vc_Separateur}${V_Vc_Junit_Path}" \
  Execution.Application
V_N_Code_Retour=$?
exit "${V_N_Code_Retour}"
