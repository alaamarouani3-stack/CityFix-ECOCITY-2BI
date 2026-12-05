 CityFix — Gestion collaborative des incidents urbains (ECOCITY 2BI)

Application Java / JavaFX qui relie les citoyens aux services techniques de la commune :
le citoyen déclare un incident, l'application calcule sa priorité, l'agent le traite.

Dépôt : https://github.com/alaamarouani3-stack/CityFix-ECOCITY-2BI


 1. Arborescence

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
│       ├── SignalementEnvironnement.java abstraite (niv. 2) : zoneSensible
│       ├── MobilierDegrade.java          (niv. 3) : nombreElements, dangerPietons
│       ├── FuiteEau.java                 (niv. 3) : debitEstime
│       ├── DepotSauvage.java             (niv. 3) : volumeM3, dechetsToxiques
│       ├── ArbreTombe.java               (niv. 3) : hauteurEstimeeM, bloqueCirculation
│       └── AutreIncident.java            (niv. 2) : natureIncident, gravite (cas non prévus)
├── service/                     LOGIQUE APPLICATIVE
│   ├── GestionSignalements.java authentifier, creerSignalement, listerParCitoyen,
│   │                            trierParPriorite, filtrerParStatut, filtrerParCategorie, changerStatut
│   └── StatistiquesService.java compterTotal, compterParStatut, calculerTauxResolution,
│                                compterParCategorie, calculerScoreMoyenOuverts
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


Dossier `conception/` : scripts PlantUML (`.puml`) alignés sur le code, images des 3 diagrammes
et cahier de conception PDF.

