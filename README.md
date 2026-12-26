# bibliotheque-api

Projet fil rouge du plan de formation avant le stage : gestion d'une bibliothèque (livres, membres, emprunts).

**Phase 3 terminée : la logique métier est désormais reliée à une base H2 via Spring Data JPA, avec validation des requêtes REST et tests de persistance.** La suite arrive phase par phase : front, CI/CD, Docker, Kubernetes, Kafka.

## Prérequis

- Java 23

## Lancer

```bash
./mvnw test                   # lance les 63 tests JUnit
./mvnw compile                # compile le projet
./mvnw spring-boot:run        # démarre le contexte Spring Boot
java -cp target/classes Demonstration   # joue le scénario console
```

Pour voir la logique métier en action sans l'API, lancez `Demonstration` après `compile`.

## Lancer l'API

```bash
./mvnw spring-boot:run
```

L'application démarre sur `http://localhost:8080`.

| Route | Méthode | Réponse |
|---|---|---|
| `/livres` | GET | `200` |
| `/livres/{id}` | GET | `200`, `404` |
| `/livres` | POST | `201`, `400`, `409` |
| `/membres` | GET | `200` |
| `/membres/{id}` | GET | `200`, `404` |
| `/membres/{id}/emprunts` | GET | `200`, `404` |
| `/membres` | POST | `201`, `400`, `409` |
| `/emprunts` | GET | `200` |
| `/emprunts` | POST | `201`, `400`, `404`, `409` |
| `/emprunts/{id}/retour` | POST | `200`, `404`, `409` |

## Base de données

L'application utilise H2 avec une base fichier stockée dans `data/bibliotheque.mv.db`. Le dossier `data/` est ignoré par Git pour ne pas versionner les données locales.

La configuration se trouve dans `src/main/resources/application.properties` :

- `spring.datasource.url=jdbc:h2:file:./data/bibliotheque;DB_CLOSE_ON_EXIT=FALSE` ouvre la base fichier ;
- `spring.jpa.hibernate.ddl-auto=update` crée ou met à jour les tables au démarrage ;
- `spring.jpa.show-sql=true` affiche les instructions SQL générées par Hibernate.

Les tests utilisent une base H2 en mémoire, séparée de la base fichier de l'application. Ils sont donc isolés et ne modifient pas `data/`.

## Organisation du code

| Package | Rôle |
|---|---|
| `domaine` | Livre, Membre, Emprunt, et `ReglesBibliotheque` (les constantes métier) |
| `exception` | Les erreurs métier, toutes filles de `BibliothequeException` |
| `depot` | L'interface `Depot<T>` et son implémentation en mémoire |
| `depot.jpa` | Repositories Spring Data JPA et adaptateur `DepotJpa<T>` |
| `service` | `Bibliotheque` : applique les règles métier |
| `configuration` | Déclare les trois dépôts JPA comme beans Spring |
| `web` | Contrôleurs REST, DTO de requête avec validation et gestionnaire d'erreurs |
| Racine `com.monprojet.bibliotheque` | Point d'entrée `BibliothequeApplication` |

## Règles métier et où elles sont garanties

| Règle | Où | Test principal |
|---|---|---|
| R1 Livre indisponible refusé | `Bibliotheque.emprunter`, `Livre.emprunterUnExemplaire` | `BibliothequeTest.emprunterUnLivreIndisponibleEstRefuse` |
| R2 Maximum d'emprunts en cours | `Bibliotheque.emprunter` | `BibliothequeTest.leMembreNePeutPasDepasser...` |
| R3 Retour prévu = emprunt + durée | `Emprunt` (constructeur) | `EmpruntTest.laDateDeRetourPrevue...` |
| R4 Emprunter retire un exemplaire | `Livre.emprunterUnExemplaire` | `LivreTest.emprunterUnExemplaireReduit...` |
| R5 Rendre remet un exemplaire | `Livre.rendreUnExemplaire` | `BibliothequeTest.rendreUnLivreLiberUnExemplaire...` |
| R6 Pas de double retour | `Emprunt.marquerCommeRendu` | `EmpruntTest.rendreDeuxFois...` |
| R7 Définition du retard | `Emprunt.estEnRetard` | `EmpruntTest` (veille, jour même, lendemain) |
| R8 Livre ou membre inexistant | `Bibliotheque.trouver...` | `BibliothequeTest.emprunterAvec...Inconnu...` |
| R9 ISBN et email uniques | `Bibliotheque.ajouterLivre`, `inscrireMembre` | `BibliothequeTest.ajouterUnLivreAvecUnIsbn...` |

## Choix de conception

- **Constantes métier** dans une classe dédiée `ReglesBibliotheque` : changer la durée d'un emprunt = modifier une seule ligne.
- **Pas de statut stocké** dans Emprunt : « en cours » se déduit de `dateRetourEffective`. Une seule source de vérité.
- **Pas de compteur d'emprunts** dans Membre : il se calcule depuis les emprunts, donc il ne peut pas être faux.
- **La date du jour est passée en paramètre** (`estEnRetard`, `emprunter`, `rendre`) : on peut tester un retard sans attendre 15 jours.
- **Vérifier d'abord, modifier ensuite** dans `emprunter` : une erreur ne laisse jamais une opération à moitié faite.
- **Exceptions non vérifiées** avec une classe mère commune : l'API REST pourra les traduire en codes HTTP à un seul endroit.
- **Interface `Depot<T>`** : la logique métier ne dépend pas du stockage ; `DepotJpa<T>` adapte Spring Data JPA à cette interface.
- **Deux modes de stockage** : l'application utilise les repositories JPA, tandis que `DepotEnMemoire` reste disponible pour tester la logique métier sans base.
- **Beans Spring pour les dépôts** : `ConfigurationDepots` fournit les dépôts JPA au service `Bibliotheque`.
- **Validation à la frontière HTTP** : les DTO de requête utilisent Jakarta Validation et les contrôleurs déclenchent la validation avec `@Valid`.
