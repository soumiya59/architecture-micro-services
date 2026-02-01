package net.youssfi.chatbotservice.web;

import net.youssfi.chatbotservice.rag.RagService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
public class ChatController {

    private final RagService ragService;

    public ChatController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping
    public ResponseEntity<RagService.RagResponse> chat(@RequestBody ChatRequest request) {
        String message = request != null && request.message() != null ? request.message().trim() : "";
        if (message.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        RagService.RagResponse response = ragService.chatWithSources(message);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Chatbot RAG service is running.");
    }

    public record ChatRequest(String message) {}
}
