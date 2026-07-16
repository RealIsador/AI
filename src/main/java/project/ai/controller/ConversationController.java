package project.ai.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import project.ai.dto.ConversationRequest;
import project.ai.dto.ConversationResetResponse;
import project.ai.dto.ConversationResponse;
import project.ai.service.ConversationService;

@RestController
@RequestMapping("/api/conversation")
@Validated
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(
            ConversationService conversationService
    ) {
        this.conversationService = conversationService;
    }

    @PostMapping
    public ResponseEntity<ConversationResponse> converse(
            @Valid @RequestBody ConversationRequest request
    ) {
        return ResponseEntity.ok(
                conversationService.converse(request)
        );
    }

    @DeleteMapping("/{sessionId}")
    public ResponseEntity<ConversationResetResponse> resetConversation(
            @PathVariable
            @NotBlank
            @Size(max = 100)
            String sessionId
    ) {
        return ResponseEntity.ok(
                conversationService.resetConversation(sessionId)
        );
    }
}