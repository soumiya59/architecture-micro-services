package net.youssfi.chatbotservice.rag;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Base de connaissances en mémoire pour le RAG.
 * Simule un vector store par recherche par similarité de mots-clés.
 */
@Component
public class KnowledgeBase {

    private final List<Document> documents = new ArrayList<>();

    @PostConstruct
    public void init() {
        documents.add(Document.builder()
                .id("doc-1")
                .source("Guide application")
                .content("L'application de gestion des factures est une architecture microservices. " +
                        "Elle comprend : customer-service pour les clients, inventory-service pour les produits, " +
                        "billing-service pour les factures, une gateway Spring Cloud et Eureka pour la découverte.")
                .build());
        documents.add(Document.builder()
                .id("doc-2")
                .source("Customer service")
                .content("Le microservice customer-service gère les clients. Il expose une API REST sur /customers. " +
                        "Chaque client a un id, nom, email, adresse et téléphone. Le service utilise H2 et JPA.")
                .build());
        documents.add(Document.builder()
                .id("doc-3")
                .source("Inventory service")
                .content("Le microservice inventory-service gère les produits. API REST sur /products. " +
                        "Un produit a id, nom, description, prix et quantité. Données en base H2.")
                .build());
        documents.add(Document.builder()
                .id("doc-4")
                .source("Billing service")
                .content("Le billing-service crée et liste les factures. Une facture appartient à un client et contient " +
                        "des lignes (produit, quantité, prix). Le service utilise Open Feign pour appeler customer-service " +
                        "et inventory-service et enrichir les factures avec les données client et produit.")
                .build());
        documents.add(Document.builder()
                .id("doc-5")
                .source("Gateway et Eureka")
                .content("Spring Cloud Gateway route les requêtes vers les microservices. Le routage peut être statique " +
                        "(URLs fixes) ou dynamique via Eureka Discovery. Eureka est l'annuaire où tous les services s'enregistrent.")
                .build());
        documents.add(Document.builder()
                .id("doc-6")
                .source("Config service")
                .content("Le config-service centralise la configuration des microservices via un dépôt (config-repo). " +
                        "Chaque service peut avoir un fichier dédié (ex: customer-service.yml).")
                .build());
    }

    /**
     * Recherche les documents les plus pertinents par rapport à la requête (similarité par mots-clés).
     */
    public List<Document> retrieve(String query, int topK) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String[] terms = query.toLowerCase().split("\\s+");
        Set<String> termSet = Arrays.stream(terms).filter(s -> s.length() > 1).collect(Collectors.toSet());
        if (termSet.isEmpty()) {
            return documents.stream().limit(topK).toList();
        }
        return documents.stream()
                .map(doc -> {
                    String content = doc.getContent().toLowerCase();
                    long score = termSet.stream().filter(content::contains).count();
                    return new AbstractMap.SimpleEntry<>(doc, score);
                })
                .filter(e -> e.getValue() > 0)
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(topK)
                .map(Map.Entry::getKey)
                .toList();
    }
}
