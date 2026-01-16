#!/bin/bash

echo "Démarrage du projet..."

mvn clean compile   

if [ $? -ne 0 ]; then
    echo "Erreur lors de la première commande."
    exit 1
fi

echo "Première étape terminée. Lancement de la suite..."

mvn exec:java -Dexec.mainClass="fr.insa.gei.application.Main"