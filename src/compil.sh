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
# FONCTION : Compilation de toutes les sources Java du projet (programme puis tests)
#
# PARAMETRES : Ce programme ne prend aucun parametre
#              Il doit etre lance depuis le dossier src
#

# Dossier des fichiers .class, bibliotheques et fichiers de travail
V_Vc_Class_Path="../build"
V_Vc_Json_Simple_Path="../lib/json-simple-1.1.1.jar"
V_Vc_Junit_Path="../lib/junit-4.9.jar"
V_Vc_Liste_Sources="${V_Vc_Class_Path}/sources.txt"
V_Vc_Liste_Tests="${V_Vc_Class_Path}/tests.txt"

# Separateur de classpath (";" sous Windows avec Git Bash ou Cygwin, ":" ailleurs)
case "$(uname -s)" in
  MINGW*|CYGWIN*|MSYS*) V_Vc_Separateur=";" ;;
  *) V_Vc_Separateur=":" ;;
esac

#
# Compile une liste de fichiers sources
#   1: le classpath
#   2: le fichier contenant la liste des sources
#
compiler() {
  local P_E_Vc_Classpath="${1}"
  local P_E_Vc_Liste="${2}"

  javac -encoding UTF-8 -nowarn -cp "${P_E_Vc_Classpath}" -d "${V_Vc_Class_Path}" @"${P_E_Vc_Liste}"
  return $?
}

# Verification de la presence du compilateur Java
if [ -z "$(command -v javac)" ]; then
  echo "Erreur : javac est introuvable. Installez un JDK (version 8 ou plus)." >&2
  exit 1
fi

mkdir -p "${V_Vc_Class_Path}"

# 1. Programme (sans les tests) ; JUnit sert aussi a l'ecran "Verifier" de l'application
find ComparaisonTri Execution -name '*.java' ! -path '*Tests/*' ! -name 'ExecTest.java' > "${V_Vc_Liste_Sources}"
compiler "${V_Vc_Json_Simple_Path}${V_Vc_Separateur}${V_Vc_Junit_Path}" "${V_Vc_Liste_Sources}"
V_N_Code_Retour=$?
if [ "${V_N_Code_Retour}" -ne "0" ]; then
  echo "Erreur de compilation du programme." >&2
  exit 1
fi

# 2. Tests (JUnit 4)
find ComparaisonTri -path '*Tests/*' -name '*.java' > "${V_Vc_Liste_Tests}"
echo "Execution/ExecTest.java" >> "${V_Vc_Liste_Tests}"
compiler "${V_Vc_Class_Path}${V_Vc_Separateur}${V_Vc_Junit_Path}${V_Vc_Separateur}${V_Vc_Json_Simple_Path}" "${V_Vc_Liste_Tests}"
V_N_Code_Retour=$?
if [ "${V_N_Code_Retour}" -ne "0" ]; then
  echo "Erreur de compilation des tests." >&2
  exit 1
fi

rm -f "${V_Vc_Liste_Sources}" "${V_Vc_Liste_Tests}"
echo "Compilation reussie (classes dans ${V_Vc_Class_Path})."
exit 0
