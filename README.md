# Marketplace – Microservice Vente

Projet de Développement Avancé : *conception et développement d'une application marketplace avec architecture microservices*.

Ce dépôt contient notre microservice, **Vente** (offres et ventes du vendeur), et deux voisins simplifiés, **Catalogue** et **Paiement**, qui permettent de démontrer une vente complète.

**Groupe 4** : Sassi Mohamed Amine – Sedki Aymen – Slama Ahmed – Saidi Mohamed

![Architecture](marketplace-vente/docs/architecture.png)

## Lancer l'application

### 1. Prérequis

| Outil | Vérifier avec |
|---|---|
| Java 21 | `java -version` |
| Maven 3.8 ou plus | `mvn -version` |
| Node.js 20.9 ou plus | `node -v` |
| Docker avec Compose, démarré | `docker compose version` |

Les ports 3000, 8761, 8090 à 8093, 5433 et 9092 doivent être libres.

### 2. Démarrer (Linux, macOS)

```bash
git clone https://github.com/Mohamed-Amine-Sassi/DevProject.git
cd DevProject/marketplace-vente
./demarrer.sh
```

Le script lance PostgreSQL et Kafka, compile le projet, puis démarre les 5 applications Spring Boot et le frontend Next.js dans le bon ordre. Le premier lancement est plus long, car Docker, Maven et npm téléchargent leurs dépendances. C'est prêt quand le terminal affiche :

```text
Prêt : http://localhost:3000
```

### 3. Ouvrir

- Interface web : http://localhost:3000
- API (gateway) : http://localhost:8090/api/produits
- Eureka : http://localhost:8761

### 4. Arrêter

```bash
./arreter.sh                                                  # les données sont conservées
docker compose -f infrastructure/docker-compose.yml down -v   # efface aussi les données
```

### Démarrage manuel (Windows, ou sans les scripts)

Depuis `marketplace-vente` :

```bash
docker compose -f infrastructure/docker-compose.yml up -d --wait
mvn package
```

Puis chaque commande dans son propre terminal, dans cet ordre :

```bash
java -jar discovery-server/target/discovery-server.jar
java -jar catalogue-service/target/catalogue-service.jar
java -jar paiement-service/target/paiement-service.jar
java -jar vente-service/target/vente-service.jar
java -jar api-gateway/target/api-gateway.jar
```

Enfin, le frontend, dans un dernier terminal :

```bash
cd frontend
npm ci
npm run build
npm start
```

Attendre que les services apparaissent dans Eureka avant d'ouvrir http://localhost:3000.

### En cas de problème

| Symptôme | Solution |
|---|---|
| `Déjà démarré ?` | Lancer `./arreter.sh`, puis `./demarrer.sh` |
| `ÉCHEC : … ne répond pas` | Lire `logs/<service>.log`, puis lancer `./arreter.sh` avant de réessayer |
| `port is already allocated` | Un autre programme utilise le port : l'arrêter |
| `permission denied` (Docker) | Ajouter l'utilisateur au groupe `docker`, puis rouvrir la session |

## Démonstration

![Interface web](marketplace-vente/docs/interface.png)

| Scénario | Action | Résultat |
|---|---|---|
| Offre | « Mettre en vente » un casque, puis « Changer le prix » | Produit en ligne, remise appliquée |
| Succès | « Vendre », puis « Enregistrer la vente » | `CONCLUE`, le stock baisse, le gain augmente |
| Annulation | « Annuler et rembourser le client » sur cette vente | `ANNULEE`, client remboursé, stock rendu |
| Stock insuffisant | Vendre 3 « Édition limitée » | `ANNULEE`, aucun paiement |
| Paiement refusé | Vendre 5 écrans (5950 DT) | `ANNULEE`, stock rendu |
| Panne de Paiement | Voir ci-dessous | La vente attend, puis aboutit |

```bash
kill $(cat logs/paiement-service.pid)                     # puis vendre : reste en STOCK_RESERVE
java -jar paiement-service/target/paiement-service.jar    # la vente passe à CONCLUE
```

Ce dernier processus s'arrête avec Ctrl+C.

### Avec curl

```bash
G=http://localhost:8090 ; J='Content-Type: application/json'
curl $G/api/produits
curl -X POST $G/api/vendeurs/1/offres -H "$J" -d '{"produitId":1,"prix":299}'      # renvoie l'id de l'offre
O=1   # mettre ici l'id renvoyé
curl -X PUT $G/api/vendeurs/1/offres/$O -H "$J" -d '{"prix":299,"remise":10}'
curl -X POST $G/api/ventes -H "$J" \
  -d '{"vendeurId":1,"clientId":1,"adresse":{"rue":"1 rue de Marseille","ville":"Tunis","codePostal":"1000"},"articles":[{"offreId":'$O',"quantite":2}]}'
curl "$G/api/ventes?vendeurId=1"
curl "$G/api/ventes/bilan?vendeurId=1"
curl -X POST $G/api/ventes/ID/annulation   # remplacer ID
```

## Architecture

| Module | Port | Rôle |
|---|---|---|
| `frontend` | 3000 | Espace vendeur Next.js : offres, ventes, bilan, suivi de la Saga |
| `discovery-server` | 8761 | Annuaire Eureka |
| `api-gateway` | 8090 | Point d'entrée unique de l'API |
| `vente-service` | 8091 | **Offres, ventes, suivi de la Saga** (`vente_db`) |
| `catalogue-service` | 8092 | Produits, prix conseillés et réservation du stock (`catalogue_db`) |
| `paiement-service` | 8093 | Paiement simulé, refusé au-delà de 5000 DT (`paiement_db`) |

PostgreSQL (5433) et Kafka (9092) sont lancés par Docker Compose. Chaque service possède sa propre base.

**Technologies** : Java 21, Spring Boot 3.5, Spring Cloud 2025 (Eureka, Gateway, LoadBalancer), Spring Data JPA, WebClient, PostgreSQL 16, Apache Kafka 4, Docker Compose. Frontend : Next.js 16, React 19, TypeScript.

`vente-service` suit les couches du Domain-Driven Design : `api`, `application`, `domaine` (agrégats Offre et Vente) et `infrastructure`.

Le navigateur ne parle qu'au frontend : Next.js relaie `/api` vers la gateway (variable `GATEWAY_URL`, à définir avant `npm run build` ; par défaut `http://localhost:8090`).

### API de Vente

| Méthode et chemin | Effet |
|---|---|
| `GET /api/vendeurs/{vendeurId}/offres` | Offres en ligne d'un vendeur |
| `POST /api/vendeurs/{vendeurId}/offres` | Mettre un produit en vente (201) |
| `PUT /api/vendeurs/{vendeurId}/offres/{offreId}` | Changer le prix et la remise |
| `DELETE /api/vendeurs/{vendeurId}/offres/{offreId}` | Retirer l'offre |
| `POST /api/ventes` | Enregistrer une vente (202) |
| `GET /api/ventes/{id}` | Suivre une vente |
| `GET /api/ventes?vendeurId=1` | Ventes d'un vendeur |
| `GET /api/ventes/bilan?vendeurId=1` | Chiffre d'affaires, commission et gain |
| `POST /api/ventes/{id}/annulation` | Annuler et rembourser |

Règles : remise de 0 à 50 %, quantité de 1 à 100, commission de 10 % (`vente.commission`). Le prix est toujours lu dans l'offre, puis figé dans la vente.

### La Saga (chorégraphie Kafka)

| Topic | Émetteur | Récepteur |
|---|---|---|
| `vente-creee` | Vente | Catalogue |
| `stock-reserve` | Catalogue | Paiement, Vente |
| `stock-insuffisant` | Catalogue | Vente |
| `paiement-effectue` | Paiement | Vente |
| `paiement-refuse` | Paiement | Vente |
| `vente-annulee` | Vente | Catalogue (libère le stock), Paiement (rembourse) |
| `vente-conclue` | Vente | Services futurs : Livraison, Marketing, Notification |

- **Transactional Outbox** : la vente et son événement sont enregistrés dans le même commit SQL.
- **Idempotence** : chaque consommateur accepte de recevoir deux fois le même message, et renvoyer une vente avec le même `id` ne la crée pas deux fois.
- **DLT** : un message en erreur définitive part dans `<topic>-dlt`.

## Limites connues

Pas de tests automatisés, pas d'authentification (JWT à ajouter à la gateway), paiement simulé (aucun virement au vendeur), stock commun à tous les vendeurs, pas de délai maximal sur une Saga, mots de passe de développement.
