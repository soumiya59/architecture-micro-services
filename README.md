# Application microservices - Gestion des factures

Application basée sur une architecture microservices pour gérer les factures contenant des produits et appartenant à un client.

## Architecture

- **customer-service** (port 8081) : Gestion des clients
- **inventory-service** (port 8082) : Gestion des produits
- **billing-service** (port 8083) : Facturation (Open Feign vers customer et inventory)
- **gateway-service** (port 8080) : Spring Cloud Gateway (routage statique + dynamique Eureka)
- **discovery-service** (port 8761) : Eureka Discovery Service
- **config-service** (port 8888) : Service de configuration centralisée (config-repo)
- **chatbot-service** (port 8084) : Chatbot basé sur RAG (Retrieval Augmented Generation)
- **angular-client** : Client Angular pour l’interface utilisateur

## Prérequis

- Java 21
- Maven 3.9+
- Node.js 18+ et npm (pour le client Angular)

## Démarrage

### 1. Ordre de lancement des services backend

1. **Eureka Discovery** (annuaire) :

   ```bash
   cd discovery-service && mvn spring-boot:run
   ```

2. **Config Service** (optionnel ; sinon les services utilisent leur `application.yml` local) :

   ```bash
   cd config-service && mvn spring-boot:run
   ```

3. **Microservices métier** (dans des terminaux séparés) :

   ```bash
   cd customer-service && mvn spring-boot:run
   cd inventory-service && mvn spring-boot:run
   cd billing-service && mvn spring-boot:run
   ```

4. **Gateway** :

   ```bash
   cd gateway-service && mvn spring-boot:run
   ```

5. **Chatbot RAG** :
   ```bash
   cd chatbot-service && mvn spring-boot:run
   ```

### 2. Client Angular

```bash
cd angular-client
npm install
npm start
```

Ouvrir http://localhost:4200. L’API est appelée via la gateway (http://localhost:8080) ; configurer le proxy ou `environment.apiUrl` si besoin.

### 3. Sans Config Service

Si vous ne lancez pas le config-service, les services utilisent leur `application.yml` et le `bootstrap.yml` (avec `fail-fast: false`) pour éviter un blocage au démarrage.

## API via la Gateway (port 8080)

- **Clients** : `GET/POST http://localhost:8080/customers`
- **Produits** : `GET/POST http://localhost:8080/products`
- **Factures** : `GET/POST http://localhost:8080/bills`
- **Chatbot RAG** : `POST http://localhost:8080/chat` avec body `{ "message": "Comment créer une facture ?" }`

## Routage

- **Statique** : routes définies dans `gateway-service/src/main/resources/application.yml` (paths `/customers`, `/products`, `/bills`, `/chat`).
- **Dynamique** : `spring.cloud.gateway.discovery.locator.enabled: true` ; accès par service-id Eureka, ex. `http://localhost:8080/CUSTOMER-SERVICE/customers`.

## Chatbot RAG

Le **chatbot-service** implémente un RAG simplifié :

1. **Base de connaissances** : documents en mémoire sur l’application (clients, produits, factures, gateway, Eureka, config).
2. **Retrieval** : recherche par similarité de mots-clés (sans modèle d’embeddings).
3. **Génération** : synthèse du contexte récupéré (sans LLM externe). Vous pouvez brancher plus tard un modèle (Ollama, OpenAI, etc.) pour une vraie génération.

Exemple :

```bash
curl -X POST http://localhost:8080/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Comment fonctionne le billing-service ?"}'
```