# TP 15 : Service GraphQL avec Spring Boot — banque-service

**Auteur :** Hibatalah Hamrani — EMSI Marrakech, 5ème année DDSI
**Cours :** Architecture Microservices : Conception, Déploiement et Orchestration (MLIAEdu)

Microservice bancaire qui expose une **API GraphQL** (au lieu de REST) pour gérer des comptes
(`COURANT` / `EPARGNE`) et leurs transactions (`DEPOT` / `RETRAIT`), avec une base H2 en mémoire.

## Technologies

| Outil | Version |
|---|---|
| Java | 17+ |
| Spring Boot | 4.1.3 |
| Spring for GraphQL | 2.0.x |
| Spring Data JPA / Hibernate | 7.4 |
| H2 Database | 2.4 |
| Lombok | 1.18.x |

## Structure du projet

```
banque-service
├── pom.xml
└── src
    ├── main
    │   ├── java/com/example/banqueservice
    │   │   ├── BanqueServiceApplication.java
    │   │   ├── DataInitializer.java            ← 2 comptes insérés au démarrage
    │   │   ├── entities/   Compte, Transaction
    │   │   ├── enums/      TypeCompte, TypeTransaction
    │   │   ├── repositories/ CompteRepository, TransactionRepository
    │   │   ├── dto/        CompteRequest, TransactionRequest
    │   │   ├── service/    BanqueService        ← logique métier + @Transactional
    │   │   ├── web/        CompteControllerGraphQL
    │   │   └── exceptions/ CompteNotFoundException, GraphQLExceptionHandler
    │   └── resources
    │       ├── application.properties
    │       └── graphql/schema.graphqls
    └── test/java/com/example/banqueservice/CompteGraphQLTests.java
```

## Lancer le projet

1. Ouvrir le dossier dans IntelliJ IDEA (fichier `pom.xml` → *Open as Project*).
2. Lancer `BanqueServiceApplication`.
3. Interfaces disponibles :
   - GraphiQL : http://localhost:8082/graphiql
   - Console H2 : http://localhost:8082/h2-console (JDBC URL `jdbc:h2:mem:banque`, user `sa`, sans mot de passe)

Au démarrage, deux comptes existent déjà : **id 1** (1500, COURANT) et **id 2** (3000, EPARGNE).

## Schéma GraphQL

| Opération | Type | Rôle |
|---|---|---|
| `allComptes` | Query | liste de tous les comptes |
| `compteById(id)` | Query | un compte par son id (erreur si introuvable) |
| `totalSolde` | Query | `count`, `sum`, `average` des soldes |
| `saveCompte(compte)` | Mutation | crée un compte |
| `addTransaction(transaction)` | Mutation | dépôt / retrait, met à jour le solde |
| `compteTransactions(id)` | Query | transactions d'un compte |
| `allTransactions` | Query | toutes les transactions |
| `transactionStats` | Query | `count`, `sumDepots`, `sumRetraits` |

## Requêtes de test (GraphiQL)

```graphql
query { allComptes { id solde dateCreation type } }
```

```graphql
query($id: ID) { compteById(id: $id) { id type } }
# Variables : { "id": 1 }
```

```graphql
query { compteById(id: 42) { id } }   # → erreur "Compte 42 not found"
```

```graphql
mutation {
  saveCompte(compte: {solde: 2000.0, dateCreation: "2024/11/18", type: EPARGNE}) { id solde dateCreation type }
}
```

```graphql
query { totalSolde { count sum average } }
```

```graphql
mutation {
  addTransaction(transaction: {compteId: 1, montant: 500.0, date: "2024/11/18", type: DEPOT}) {
    id montant type compte { id solde }
  }
}
```

```graphql
query { compteTransactions(id: 1) { id montant date type } }
```

```graphql
query { transactionStats { count sumDepots sumRetraits } }
```

## Corrections apportées à l'énoncé

| # | Problème dans l'énoncé | Correction |
|---|---|---|
| 1 | `addTransaction(@Argument TransactionRequest transactionRequest)` alors que l'argument du schéma s'appelle `transaction` → Spring ne trouve pas l'argument (objet `null`, puis `NullPointerException`). | `@Argument("transaction") TransactionRequest transactionRequest` |
| 2 | `saveCompte(@Argument Compte compte)` reçoit directement l'entité ; la date `"2024/11/18"` ne peut pas être convertie en `java.util.Date`, et le client pourrait imposer l'`id`. | Réception du DTO `CompteRequest` (comme dans le schéma) et conversion de la date dans le service (formats `2024-11-18` et `2024/11/18`). |
| 3 | `java.util.Date` + `@Temporal` (déprécié dans Hibernate 7). | `java.time.LocalDate`, sérialisé en `"2024-11-18"`. |
| 4 | `sumSoldes()` et `sumByType()` utilisés mais jamais définis ; `SUM` renvoie `NULL` sur une table vide → `NullPointerException` en `double`. | Requêtes `@Query` avec `coalesce(sum(...), 0.0)`. |
| 5 | Entité `Transaction` avec un champ `date` : `TRANSACTION` et `DATE` sont des mots réservés SQL. | `@Table(name = "transactions")` et `@Column(name = "date_transaction")`. |
| 6 | Types `Transaction`, `TransactionRequest`, `TransactionStats`, `TypeTransaction` et la query `allTransactions` absents du schéma / du contrôleur. | Ajoutés dans `schema.graphqls` et dans le contrôleur. |
| 7 | Le solde n'est jamais modifié par une transaction (objectif « calculer dynamiquement le solde ») ; un retrait peut rendre le solde négatif. | `BanqueService.addTransaction` (`@Transactional`) ajoute/retire le montant et refuse un retrait supérieur au solde ou un montant ≤ 0. |
| 8 | `GraphQLExceptionHandler` renvoie `locations = null` et `errorType = null`. | `GraphqlErrorBuilder.newError(env)` : `path` et `locations` remplis, type `NOT_FOUND` / `BAD_REQUEST` / `INTERNAL_ERROR`. |
| 9 | `spring.jpa.database-platform=H2Dialect` | Retiré : Hibernate 7 détecte le dialecte seul (sinon simple avertissement). |
| 10 | Spring Boot 3.5.0 demandé (« la plus récente compatible ») alors que la version actuelle est la 4.x. | Spring Boot 4.1.3 ; ajout du module `spring-boot-h2console`, séparé depuis Spring Boot 4 (sans lui `/h2-console` renvoie 404). |

## Tests automatiques

`CompteGraphQLTests` (8 tests, `GraphQlTester`) vérifie : liste des comptes, recherche avec variable,
erreur « Compte 42 not found », création avec date `2024/11/18`, statistiques des soldes,
dépôt qui met à jour le solde, retrait refusé si solde insuffisant, statistiques des transactions.

```
mvn test
```

## Captures d'écran

### 0. Application démarrée (`spring-boot:run`) et GraphiQL ouvert
Les deux comptes de départ sont insérés au démarrage (`insert into compte` ×2).
![Application démarrée](screenshots/00-application-demarree.png)

### 1. `allComptes` — liste des comptes
![allComptes](screenshots/01-allComptes.png)

### 2. `compteById` avec variable `$id` (`{ "id": 1 }`)
![compteById avec variable](screenshots/02-compteById-variable.png)

### 3. Compte inexistant — erreur `Compte 42 not found` (`NOT_FOUND`, avec `path` et `locations`)
![Erreur compte introuvable](screenshots/03-compteById-erreur.png)

### 4. Mutation `saveCompte` — la date `"2024/11/18"` est acceptée et renvoyée en `"2024-11-18"`
![saveCompte](screenshots/04-saveCompte.png)

### 5. `totalSolde` — 3 comptes, somme 6500, moyenne ≈ 2166.67
![totalSolde](screenshots/05-totalSolde.png)

### 6. Mutation `addTransaction` — dépôt de 500 : le solde du compte 1 passe de 1500 à 2000
![addTransaction](screenshots/06-addTransaction.png)

### 7. `compteTransactions(id: 1)`
![compteTransactions](screenshots/07-compteTransactions.png)

### 8. `transactionStats` — `sumRetraits` vaut 0 (et non une erreur) grâce à `coalesce`
![transactionStats](screenshots/08-transactionStats.png)

### 9. Console H2 — tables `COMPTE` et `TRANSACTIONS`, colonne `DATE_TRANSACTION`
![Console H2](screenshots/09-h2-console.png)

## Remarque

Au démarrage, Spring GraphQL affiche `Unmapped fields: {SoldeStats=[count, sum, average], TransactionStats=[...]}`.
Ce n'est pas une erreur : `totalSolde` et `transactionStats` renvoient une `Map`, que l'inspection du schéma
ne peut pas vérifier à l'avance. Les champs sont bien résolus à l'exécution (captures 5 et 8, tests).