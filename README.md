# CityFix — Gestion collaborative des incidents urbains (ECOCITY 2BI)

Application Java / JavaFX qui relie les citoyens aux services techniques de la commune :
le citoyen déclare un incident, l'application calcule sa priorité, l'agent le traite.

Dépôt : https://github.com/alaamarouani3-stack/CityFix-ECOCITY-2BI

---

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
```

Ajout par rapport à la synthèse : `view/Navigateur.java` (pour que les écrans changent d'écran
sans dépendre de `MainApp`) et `Lanceur.java` (lancement de secours).

---

Dossier `conception/` : scripts PlantUML (`.puml`) alignés sur le code, images des 3 diagrammes
et cahier de conception PDF modifiable.

---

## 2. Où se trouvent les concepts POO (pour la soutenance)

| Concept | Où le montrer |
|---|---|
| **Encapsulation** | Tous les attributs sont `private`. Setters avec contrôle (`setEmail`, `setProfondeurCm`...). Pas de getter pour `motDePasse` → `verifierMotDePasse()`. Pas de `setStatut()` : le statut ne change que via `Traitable`. Les listes sont renvoyées en lecture seule. |
| **Héritage (3 niveaux)** | `Signalement` → `SignalementVoirie` → `NidDePoule` / `EclairagePanne` et `Signalement` → `SignalementEnvironnement` → `FuiteEau` / `DepotSauvage`. Aussi `Utilisateur` → `Citoyen` / `AgentMunicipal`. |
| **Polymorphisme** | `calculerScorePriorite()`, `getTypeLabel()`, `getDetails()`, `getCategorie()`, `getRole()` redéfinis. Une seule `List<Signalement>` contient les 7 types ; `trierParPriorite()` appelle la bonne formule automatiquement. |
| **Interfaces** | `Priorisable` (tri + niveau d'urgence, avec méthode `default`), `Traitable` (cycle de vie, utilisé dans `changerStatut`), `Navigateur` (navigation entre écrans), `AssistantIA` (2 implémentations interchangeables). |
| **JavaFX** | 3 écrans distincts : connexion, citoyen, agent. |
| **MVC** | La vue appelle le service, le service manipule le modèle. Les règles (transitions de statut, validations) sont dans le modèle et lèvent des exceptions que la vue affiche. |

### Formules de priorité (score de 0 à 100)

| Classe | Base | Spécifique |
|---|---|---|
| Voirie | 30 si voie principale, sinon 10 | — |
| NidDePoule | base voirie | + 3 × profondeur (cm) |
| EclairagePanne | base voirie | + 8 × nb lampadaires |
| Environnement | 25 si zone sensible, sinon 10 | — |
| FuiteEau | base env. | + 2 × débit (L/min) |
| DepotSauvage | base env. | + 10 × volume (m3), + 40 si toxique |
| MobilierDegrade | base voirie | + 6 × nb éléments, + 25 si danger piétons |
| ArbreTombe | base env. | + 5 × hauteur (m), + 35 si bloque la circulation |
| AutreIncident | — | 15 × gravité (1 à 5) |

Toutes : + 1 point par jour d'attente (max 10). Niveau : ≥ 70 CRITIQUE, ≥ 40 MOYENNE, sinon FAIBLE.

---

## 3. Lancer le projet (IntelliJ IDEA)

1. Télécharger le **JavaFX SDK** (gluonhq.com/products/javafx), version proche de votre JDK, et le décompresser.
2. `File > Project Structure > Libraries > + Java` → choisir le dossier `lib` du SDK JavaFX.
3. Marquer `src` comme *Sources Root* (clic droit > Mark Directory as).
4. `Run > Edit Configurations` → classe principale `MainApp` → *Modify options > Add VM options* :
   ```
   --module-path "C:\chemin\vers\javafx-sdk\lib" --add-modules javafx.controls
   ```
5. Lancer. En cas d'erreur « JavaFX runtime components are missing », lancer `Lanceur` à la place.

**Activer la vraie IA (facultatif)**
1. Créer une clé gratuite sur https://aistudio.google.com/apikey
2. Copier `config.example.properties` en `config.properties` (à la racine du projet) et coller la clé après `gemini.cle=`.
3. Sans clé ou sans internet, l'assistant hors ligne prend le relais automatiquement.
4. `config.properties` est dans `.gitignore` : la clé ne part jamais sur GitHub.

**Comptes de test**
- Citoyen : `amira@cityfix.tn` / `1234` (ou `youssef@cityfix.tn` / `1234`)
- Agent : `agent@cityfix.tn` / `admin`

---

## 4. Répartition proposée (4 membres)

| Membre | Développement (POO) | Commits typiques |
|---|---|---|
| Membre 1 | `model.utilisateur` + `EcranConnexion` + `Navigateur` + `MainApp` + **bonus `ia` + `FenetreAssistant`** | « feat(model): hiérarchie Utilisateur », « feat(ia): assistant hors ligne » |
| Membre 2 | `model.contrat` + `StatutSignalement` + `Signalement` + `AutreIncident` | « feat(model): interfaces Priorisable et Traitable », « feat(model): type AutreIncident » |
| Membre 3 | `SignalementVoirie`, `SignalementEnvironnement` + 6 types concrets + `EcranCitoyen` | « feat(model): ajout ArbreTombe », « feat(view): formulaire dynamique » |
| Membre 4 | `service` (2 classes + données de démo) + `EcranAgent` | « feat(service): tri par priorité », « feat(view): tableau de bord agent » |

Ordre conseillé : contrat → utilisateur → signalement → service → view. Chaque membre pousse
**ses propres fichiers avec son compte**, en plusieurs petits commits (pas un seul commit final).

---

## 5. Idées d'amélioration (si le temps le permet)

- Écran 4 « Statistiques » avec un `PieChart` JavaFX utilisant `compterParCategorie()`.
- Inscription d'un nouveau citoyen depuis l'écran de connexion.
- Sauvegarde des données dans un fichier (sérialisation) pour ne pas les perdre à la fermeture.
