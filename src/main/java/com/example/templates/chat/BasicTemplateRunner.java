package com.example.templates.chat;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Basic ChatClient prompt templates (profile tpl-basic). Calls the model.
 *
 * Covers examples 1, 2 and 3 from the explanation:
 *   1  user(...) with text + param (docs example)
 *   2  user(...) with params(Map)
 *   3  system(...) and user(...) templates together
 *
 * Run: mvn spring-boot:run -Dspring-boot.run.profiles=tpl-basic
 */
@Component
@Profile("tpl-basic")
class BasicTemplateRunner implements CommandLineRunner {

    private final ChatClient chatClient;

    BasicTemplateRunner(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public void run(String... args) {

        // ---- Example 1: text + param ----
        String a1 = this.chatClient.prompt()
                .user(u -> u
                        .text("Tell me the names of 5 movies whose soundtrack was composed by {composer}")
                        .param("composer", "John Williams"))
                .call()
                .content();
        System.out.println("=== 1) user + param ===");
        System.out.println(a1);

        // ---- Example 2: params(Map) ----
        String a2 = this.chatClient.prompt()
                .user(u -> u
                        .text("Write a {tone} summary of {topic} in at most {words} words.")
                        .params(Map.of("tone", "formal", "topic", "event sourcing", "words", 100)))
                .call()
                .content();
        System.out.println("=== 2) user + params(Map) ===");
        System.out.println(a2);

        // ---- Example 3: system + user templates ----
        String a3 = this.chatClient.prompt()
                .system(s -> s
                        .text("You are a {role}. Answer only in {language}.")
                        .param("role", "Java expert")
                        .param("language", "English"))
                .user(u -> u
                        .text("Explain {concept} to a {level} developer.")
                        .param("concept", "virtual threads")
                        .param("level", "junior"))
                .call()
                .content();
        System.out.println("=== 3) system + user templates ===");
        System.out.println(a3);
    }
}
