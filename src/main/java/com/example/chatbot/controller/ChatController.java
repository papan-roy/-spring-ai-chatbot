package com.example.chatbot.controller;

import com.example.chatbot.service.ChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    // JSON in:  { "sessionId": "abc", "message": "Hello" }
    // JSON out: { "reply": "Hello! How can I help you?" }
    @PostMapping
    public ResponseEntity<ChatReply> chat(@RequestBody ChatRequest request) {
        if (request.message() == null || request.message().isBlank()
                || request.sessionId() == null || request.sessionId().isBlank()) {
            return ResponseEntity.badRequest().body(new ChatReply("Please send a sessionId and a message."));
        }
        String reply = chatService.chat(request.sessionId(), request.message());
        return ResponseEntity.ok(new ChatReply(reply));
    }

    // e.g. wrong API key or no internet: show a friendly message instead of a stack trace
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ChatReply> onError(Exception e) {
        log.error("Chat failed", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ChatReply("Something went wrong: " + e.getMessage()));
    }

    public record ChatRequest(String sessionId, String message) {
    }

    public record ChatReply(String reply) {
    }
}
