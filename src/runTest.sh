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
# FONCTION : Lancement de tous les tests JUnit (algorithmes, instrumentation, generateurs)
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

# Compilation prealable si necessaire
if [ ! -f "${V_Vc_Class_Path}/Execution/ExecTest.class" ]; then
  ./compil.sh
  V_N_Code_Retour=$?
  if [ "${V_N_Code_Retour}" -ne "0" ]; then
    echo "Erreur de compilation. Veuillez corriger les erreurs avant l'execution des tests." >&2
    exit 1
  fi
fi

java -cp "${V_Vc_Class_Path}${V_Vc_Separateur}${V_Vc_Junit_Path}${V_Vc_Separateur}${V_Vc_Json_Simple_Path}" Execution.ExecTest
V_N_Code_Retour=$?
exit "${V_N_Code_Retour}"
