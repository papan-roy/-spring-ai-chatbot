package com.example.chatbot.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ChatClient chatClient;

    public ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String chat(String sessionId, String message) {
        String answer = chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(sessionId))   // which conversation is this?
                .call()
                .content();
        return answer != null ? answer : "Sorry, I have no answer for that.";
    }
}
