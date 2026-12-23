package com.example.templates.web;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Example 11: a REST endpoint that uses a prompt template (profile tpl-web).
 *
 * Run: mvn spring-boot:run -Dspring-boot.run.profiles=tpl-web
 * Call: curl "http://localhost:8080/movies?composer=John%20Williams"
 */
@RestController
@Profile("tpl-web")
class MovieController {

    private final ChatClient chatClient;

    MovieController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/movies")
    String movies(@RequestParam String composer) {
        return this.chatClient.prompt()
                .user(u -> u
                        .text("Tell me the names of 5 movies whose soundtrack was composed by {composer}")
                        .param("composer", composer))
                .call()
                .content();
    }
}
