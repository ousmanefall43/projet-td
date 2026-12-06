# TD — Gestion des commandes : modélisation et API REST (Java / Spring Boot)

## 1. Modélisation corrigée

![Diagramme de classes](docs/diagramme.png)

### Corrections apportées au schéma du TD

| Problème dans le schéma | Correction | Pourquoi |
| --- | --- | --- |
| `quantity` dans **Order** | Déplacé dans **OrderDetail** (`quantite`) | Une commande contient plusieurs produits, chacun avec sa propre quantité. La quantité totale se **calcule** (somme des lignes). |
| `totalPrice` dans **Order** | Supprimé de la table, **calculé** (`getTotalPrice()`) | Stocker une valeur dérivée crée un risque d'incohérence si une ligne change. |
| `prix` dans **OrderDetail** | Conservé | C'est le prix **au moment de la commande**. Si le prix du produit change, les anciennes commandes restent justes. |
| Clés étrangères absentes | Ajout de `client_id` dans Order, `order_id` et `product_id` dans OrderDetail | Ce sont elles qui matérialisent les associations. |
| Table `order` | Renommée `orders` | `ORDER` est un mot réservé en SQL. |

### Cardinalités

- **Client 1 — 0..\* Order** : un client passe zéro ou plusieurs commandes ; une commande appartient à un seul client.
- **Order 1 — 1..\* OrderDetail** : une commande contient au moins une ligne ; une ligne appartient à une seule commande (composition : supprimer la commande supprime ses lignes).
- **Product 1 — 0..\* OrderDetail** : un produit peut figurer dans plusieurs lignes ; une ligne concerne un seul produit.

**OrderDetail** est la classe d'association qui résout la relation plusieurs-à-plusieurs entre **Order** et **Product** (une commande a plusieurs produits, un produit est dans plusieurs commandes).

### Modèle logique (MLD)

- **clients** (<u>id</u>, firstname, lastname, email)
- **products** (<u>id</u>, name, price)
- **orders** (<u>id</u>, date, #client_id)
- **order_details** (<u>id</u>, prix, quantite, #order_id, #product_id)

Script SQL complet : [`docs/schema.sql`](docs/schema.sql).

## 2. Lancer le projet

Prérequis : Java 17 ou plus, Maven.

```bash
mvn spring-boot:run
```

- API : http://localhost:8080/api
- Swagger (tester les endpoints dans le navigateur) : http://localhost:8080/swagger-ui.html
- Console H2 : http://localhost:8080/h2-console (URL JDBC `jdbc:h2:mem:tdcommande`, utilisateur `sa`)

La base H2 est en mémoire et contient des données de démonstration (2 clients, 3 produits, 1 commande).
Pour MySQL : décommenter la dépendance dans `pom.xml` et le bloc MySQL dans `application.properties`.

## 3. Endpoints

### Clients — `/api/clients`

| Méthode | URL | Action | Réponse |
| --- | --- | --- | --- |
| GET | `/api/clients` | Lister | 200 |
| GET | `/api/clients/{id}` | Détail | 200 / 404 |
| POST | `/api/clients` | Ajouter | 201 / 400 / 409 (e-mail déjà utilisé) |
| PUT | `/api/clients/{id}` | Modifier | 200 / 400 / 404 / 409 |
| DELETE | `/api/clients/{id}` | Supprimer | 204 / 404 / 409 (client avec commandes) |
| GET | `/api/clients/{id}/orders` | Commandes du client | 200 / 404 |

### Produits — `/api/products`

| Méthode | URL | Action | Réponse |
| --- | --- | --- | --- |
| GET | `/api/products` | Lister | 200 |
| GET | `/api/products/{id}` | Détail | 200 / 404 |
| POST | `/api/products` | Ajouter | 201 / 400 |
| PUT | `/api/products/{id}` | Modifier | 200 / 400 / 404 |
| DELETE | `/api/products/{id}` | Supprimer | 204 / 404 / 409 (produit déjà commandé) |

### Commandes — `/api/orders`

| Méthode | URL | Action | Réponse |
| --- | --- | --- | --- |
| GET | `/api/orders` | Lister | 200 |
| GET | `/api/orders/{id}` | Détail (avec lignes, quantité et total) | 200 / 404 |
| POST | `/api/orders` | Créer avec ses lignes | 201 / 400 / 404 |
| PUT | `/api/orders/{id}` | Modifier (client, date, lignes) | 200 / 400 / 404 |
| DELETE | `/api/orders/{id}` | Supprimer (et ses lignes) | 204 / 404 |

### Lignes d'une commande — `/api/orders/{orderId}/details`

| Méthode | URL | Action | Réponse |
| --- | --- | --- | --- |
| GET | `/api/orders/{orderId}/details` | Lister les lignes | 200 / 404 |
| GET | `/api/orders/{orderId}/details/{id}` | Détail d'une ligne | 200 / 404 |
| POST | `/api/orders/{orderId}/details` | Ajouter un produit | 201 / 400 / 404 |
| PUT | `/api/orders/{orderId}/details/{id}` | Modifier produit ou quantité | 200 / 400 / 404 / 409 |
| DELETE | `/api/orders/{orderId}/details/{id}` | Retirer une ligne | 204 / 404 / 409 (dernière ligne) |

Exemples prêts à l'emploi dans [`requests.http`](requests.http).

### Exemple : créer une commande

```http
POST /api/orders
{ "clientId": 1, "details": [ { "productId": 1, "quantite": 2 }, { "productId": 2, "quantite": 1 } ] }
```

Réponse `201` :

```json
{
  "id": 2, "date": "2026-12-06T23:10:00", "clientId": 1, "clientName": "Awa Diop",
  "details": [
    { "id": 3, "productId": 1, "productName": "Chemise en lin", "prix": 15000.00, "quantite": 2, "sousTotal": 30000.00 },
    { "id": 4, "productId": 2, "productName": "Sac en cuir", "prix": 35000.00, "quantite": 1, "sousTotal": 35000.00 }
  ],
  "quantity": 3,
  "totalPrice": 65000.00
}
```

## 4. Règles métier

- Le prix d'une ligne est copié depuis le produit à la création : modifier un produit ne change pas les commandes passées.
- Deux lignes pour le même produit sont fusionnées (2 + 1 chemises = une ligne de 3).
- Une commande garde toujours au moins une ligne.
- On ne supprime pas un client qui a des commandes, ni un produit déjà commandé (réponse 409).
- Les erreurs renvoient un JSON clair : `{ "status": 400, "message": "Données invalides", "fields": { "email": "E-mail invalide" } }`.

## 5. Architecture

```
src/main/java/sn/td/commande/
├── entity/       Client, Product, Order, OrderDetail (JPA)
├── repository/   Interfaces Spring Data JPA
├── dto/          Objets d'entrée (Request, validés) et de sortie (Response)
├── service/      Logique métier et transactions
├── controller/   Endpoints REST
└── exception/    Erreurs 404 / 409 / 400 et gestionnaire global
```

Les contrôleurs renvoient des **DTO** et non les entités : on évite les boucles infinies en JSON (Client → Order → Client…) et on choisit exactement ce que l'API expose.
