# CityFix — Gestion collaborative des incidents urbains (ECOCITY 2BI)

Application Java / JavaFX qui relie les citoyens aux services techniques de la commune :
le citoyen déclare un incident, l'application calcule sa priorité, l'agent le traite.

## 1. Arborescence

```
src/
├── MainApp.java                 Point d'entrée JavaFX + navigation (implémente Navigateur)
├── Lanceur.java                 Lancement de secours si "JavaFX runtime components are missing"
├── model/                       DONNÉES + RÈGLES MÉTIER
│   ├── contrat/
│   │   ├── Priorisable.java     interface : calculerScorePriorite(), getNiveauUrgence()
│   │   └── Traitable.java       interface : demarrerTraitement(), cloturer(), rejeter()
│   ├── utilisateur/
│   │   ├── Utilisateur.java     abstraite : id, nom, email, motDePasse, verifierMotDePasse(), getRole()
│   │   ├── Citoyen.java         quartier, signalementsCrees, ajouterSignalement()
│   │   └── AgentMunicipal.java  matricule, serviceAffectation, interventions
│   └── signalement/
│       ├── StatutSignalement.java        enum : SOUMIS, EN_COURS, RESOLU, REJETE
│       ├── Signalement.java              abstraite (niv. 1) implémente Priorisable + Traitable
│       ├── SignalementVoirie.java        abstraite (niv. 2) : voiePrincipale
│       ├── NidDePoule.java               (niv. 3) : profondeurCm
│       ├── EclairagePanne.java           (niv. 3) : nombreLampadaires
│       ├── MobilierDegrade.java          (niv. 3) : nombreElements, dangerPietons
│       ├── SignalementEnvironnement.java abstraite (niv. 2) : zoneSensible
│       ├── FuiteEau.java                 (niv. 3) : debitEstime
│       ├── DepotSauvage.java             (niv. 3) : volumeM3, dechetsToxiques
│       ├── ArbreTombe.java               (niv. 3) : hauteurEstimeeM, bloqueCirculation
│       └── AutreIncident.java            (niv. 2) : natureIncident, gravite (cas non prévus)
├── service/                     LOGIQUE APPLICATIVE
│   ├── GestionSignalements.java authentifier, creerSignalement, listerParCitoyen,
│   │                            trierParPriorite, filtrerParStatut, filtrerParCategorie, changerStatut
│   └── StatistiquesService.java compterTotal, compterParStatut, calculerTauxResolution,
│                                compterUrgencesCritiques, compterParCategorie
├── ia/                          BONUS : ASSISTANT INTELLIGENT
│   ├── AssistantIA.java         interface : repondre, suggererType, resumerPourAgent
│   ├── AssistantRegles.java     version hors ligne (mots-clés), toujours disponible
│   ├── AssistantGemini.java     vraie IA (API Gemini), repli automatique hors ligne
│   └── FabriqueAssistant.java   choisit l'assistant selon config.properties
└── view/                        INTERFACE JAVAFX (aucun calcul métier ici)
    ├── Navigateur.java          interface : changer d'écran
    ├── EcranConnexion.java      écran 1 : connexion
    ├── EcranCitoyen.java        écran 2 : formulaire dynamique + suivi + bouton Assistant IA
    ├── FenetreAssistant.java    fenêtre de discussion avec l'assistant
    └── EcranAgent.java          écran 3 : tableau trié, filtres, actions, compteurs, Résumé IA
```

## 2. Conception

Le dossier `conception/` contient les 5 diagrammes (réalisés avec draw.io), leur fichier source et le cahier de conception PDF.


## Lancer l'application

Prérequis : Java 21 ou plus et le SDK JavaFX (https://openjfx.io).

1. Ouvrir le dossier dans IntelliJ IDEA.
2. Ajouter JavaFX : File > Project Structure > Libraries > + > Java,
   choisir le dossier lib du SDK JavaFX.
3. Lancer la classe Lanceur (flèche verte à côté de main).

Si une erreur « JavaFX runtime components are missing » apparaît, ajouter dans
Run > Edit Configurations > VM options :
--module-path "chemin\vers\javafx-sdk\lib" --add-modules javafx.controls

Comptes de test :
- Citoyen : amira@cityfix.tn / 1234
- Citoyen : youssef@cityfix.tn / 1234
- Agent : agent@cityfix.tn / admin

Assistant IA (facultatif) : copier config.example.properties en
config.properties et renseigner gemini.cle. Sans clé, l'assistant
fonctionne hors ligne.


Périmètre et perspectives. Cette version couvre l'ensemble des besoins décrits dans notre cahier de conception : connexion,
déclaration d'incidents de 7 types, calcul de priorité, cycle de vie des statuts avec règles de transition, tri, filtres,
statistiques et assistant IA. Nous avons volontairement limité le périmètre pour rester fidèles au cahier déposé et nous concentrer
sur la maîtrise de la POO (héritage, interfaces, polymorphisme, encapsulation, exceptions).

Évolutions envisagées : inscription des citoyens, profil modifiable avec changement de mot de passe,
notifications lors des changements de statut, sauvegarde des données dans un fichier ou une base de données,
hachage des mots de passe, tests unitaires. L'architecture en couches permet de les ajouter sans modifier l'existant :
une classe Notification, des méthodes dans GestionSignalements, de nouveaux écrans.