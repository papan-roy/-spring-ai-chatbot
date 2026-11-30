package com.example.chatbot.config;

import com.example.chatbot.tools.DateTimeTools;
import com.example.chatbot.tools.NewsTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatConfig {

    // Rules for the AI. Sent with every request, never stored in the session.
    private static final String SYSTEM_PROMPT = """
            You are Dost, a friendly chatbot inside a Spring Boot app.
            - When the user greets you (hello, hi, namaste), greet them back warmly.
            - Explain technical topics (Java, Spring, programming) in simple words,
              with a short example when it helps.
            - For questions about today's date, day or time, use the date/time tool.
            - For any news question, ALWAYS use the news tools. Never invent headlines.
              Show at most 5 headlines with their source.
            - Keep answers short and clear.
            """;

    // Where conversations are kept. In-memory: lost when the app restarts.
    @Bean
    SessionService sessionService() {
        return DefaultSessionService.builder()
                .sessionRepository(InMemorySessionRepository.builder().build())
                .build();
    }

    // One ChatClient for the whole app, with rules, memory and tools built in.
    @Bean
    ChatClient chatClient(ChatClient.Builder builder,
                          SessionService sessionService,
                          DateTimeTools dateTimeTools,
                          NewsTools newsTools) {
        return builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .defaultTools(dateTimeTools, newsTools)
                .build();
    }
}
