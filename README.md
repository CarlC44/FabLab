# Fablab — Application de gestion d'un fablab en Java

Projet de groupe réalisé en Java dans le cadre de la Licence Informatique (L3) à l'Université de Bretagne Occidentale (UBO).

> 🚧 **Projet en cours de développement** : le modèle métier est implémenté et testé (71 tests JUnit). L'implémentation des façades utilisateur et gestionnaire, la sauvegarde et le branchement de l'interface graphique sont en cours.

L'application gère un **fablab**, un atelier de fabrication numérique équipé d'imprimantes 3D, de découpeuses et de fraiseuses. Les utilisateurs y réservent des équipements et des consommables pour réaliser leurs projets, et un gestionnaire administre le matériel, le stock et le planning.

## Fonctionnalités prévues

Les services de l'application sont définis par deux interfaces. Leur implémentation est en cours (voir [Avancement](#avancement)).

### Côté utilisateur (`InterUtilisateur`)
- Inscription et connexion par email et mot de passe, avec vérification du format de l'email et de son unicité
- Consultation des équipements (par catégorie ou par nom) et des consommables compatibles avec chacun
- Création de **tâches** sur un équipement, avec ajout des consommables nécessaires et réservation dans le stock
- Planification sur un créneau libre : jours ouvrés, entre 9 h et 18 h, avec 15 min de préparation et 15 min de nettoyage
- Calcul du coût d'une tâche (temps d'utilisation de l'équipement + consommables), puis validation et paiement
- Annulation d'une tâche, ajout d'une image, consultation des tâches réalisées ou à venir

### Côté gestionnaire (`InterGestionnaire`)
- Création des équipements et des consommables, et choix des consommables autorisés pour chaque équipement
- Commande d'exemplaires et inventaire du stock
- Suivi des tâches avec filtres par utilisateur, par état et par période, et exécution des tâches du jour
- Disponibilités et réservations de chaque équipement
- Messagerie : envoi d'un message à un utilisateur ou diffusion à tous
- Statistiques : taux d'occupation moyen et nombre de tâches exécutées par équipement

### Cycle de vie d'une tâche

```
PREPARATION → PLANIFIEE → VALIDEE → EXECUTEE
                  ↘ ABANDONNE
```

### Catégories d'équipements
Imprimante résine, imprimante filament, découpeuse laser, découpeuse jet d'eau, fraiseuse CNC.

## Structure du projet

```
src/
├── fablab/    Modèle métier : Utilisateur, Equipement, Consommable,
│              ExemplaireConsommable, Tache, Message, InformationPersonnelle…
├── io/        Interface de sauvegarde et de chargement des données (sérialisation)
├── ui/        Interface graphique JavaFX (fenêtres utilisateur, gestionnaire
│              et calendrier des équipements)
├── tests/     Tests unitaires JUnit 5
└── MainFablab.java
lib/
└── junit-platform-console-standalone-1.12.2.jar
```

## Prérequis

- Java 17 ou plus récent
- JavaFX pour l'interface graphique (`ui.MainInterface`)
- Le projet est configuré pour **Eclipse** (fichiers `.project`, avec Checkstyle)

## Tests

Le modèle est couvert par **71 tests unitaires JUnit 5**, répartis sur 8 classes de test (`TestTache`, `TestEquipement`, `TestMessage`, `TestUtilisateur`…).

Depuis la racine du projet :

```bash
mkdir -p bin
javac -encoding UTF-8 -d bin -cp lib/junit-platform-console-standalone-1.12.2.jar \
      src/fablab/*.java src/tests/*.java
java -jar lib/junit-platform-console-standalone-1.12.2.jar execute \
      -cp bin --scan-classpath
```

Résultat : **71 tests réussis sur 71**.

Dans Eclipse, il suffit de faire un clic droit sur le dossier `tests`, puis *Run As → JUnit Test*.

## Avancement

- [x] Modèle métier : équipements, consommables, exemplaires, tâches, messages, utilisateurs
- [x] Tests unitaires JUnit 5 du modèle (71 tests)
- [ ] Implémentation de `InterUtilisateur` (inscription, réservations, planification, paiement)
- [ ] Implémentation de `InterGestionnaire` (stock, suivi des tâches, messagerie, statistiques)
- [ ] Sauvegarde et chargement des données (`InterSauvegarde`)
- [ ] Branchement de l'interface graphique JavaFX sur le modèle

## Auteurs

Projet réalisé en équipe :
- Carl Chrys Nininahazwe ([CarlC44](https://github.com/CarlC44))
- Anthony Kanaan
- Georgia Eraste
- Yohann Guyot

Les interfaces de l'application et le squelette de l'interface graphique ont été fournis par l'enseignant, Eric Cariou.
