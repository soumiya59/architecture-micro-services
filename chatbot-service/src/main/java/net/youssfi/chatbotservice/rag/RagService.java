package net.youssfi.chatbotservice.rag;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service RAG : récupération de contexte + génération de réponse.
 * Sans LLM externe : la "génération" est une synthèse du contexte récupéré.
 */
@Service
public class RagService {

    private static final int TOP_K = 4;

    private final KnowledgeBase knowledgeBase;

    public RagService(KnowledgeBase knowledgeBase) {
        this.knowledgeBase = knowledgeBase;
    }

    public String chat(String userMessage) {
        List<Document> relevantDocs = knowledgeBase.retrieve(userMessage, TOP_K);
        if (relevantDocs.isEmpty()) {
            return "Je n'ai pas trouvé d'information pertinente dans la base de connaissances pour votre question. " +
                    "Posez une question sur l'application (clients, produits, factures, gateway, Eureka, config).";
        }
        String context = relevantDocs.stream()
                .map(d -> "[" + d.getSource() + "] " + d.getContent())
                .collect(Collectors.joining("\n\n"));
        return "D'après la base de connaissances de l'application :\n\n" + context;
    }

    public RagResponse chatWithSources(String userMessage) {
        List<Document> relevantDocs = knowledgeBase.retrieve(userMessage, TOP_K);
        List<String> sources = relevantDocs.stream().map(Document::getSource).distinct().toList();
        String answer = chat(userMessage);
        return new RagResponse(answer, sources);
    }

    public record RagResponse(String answer, List<String> sources) {}
}
