package com.example.templates.chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.template.NoOpTemplateRenderer;
import org.springframework.ai.template.st.StTemplateRenderer;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.example.templates.custom.PercentTemplateRenderer;

/**
 * Custom delimiters, JSON in the prompt, NoOp and custom renderer on ChatClient (profile tpl-delimiters).
 * Calls the model.
 *
 * Covers examples 6, 7, 9 and 10 from the explanation:
 *   6  StTemplateRenderer with < > delimiters (docs example)
 *   7  JSON in the prompt with < > delimiters
 *   9  NoOpTemplateRenderer on ChatClient
 *   10 custom TemplateRenderer on ChatClient
 *
 * Run: mvn spring-boot:run -Dspring-boot.run.profiles=tpl-delimiters
 */
@Component
@Profile("tpl-delimiters")
class DelimiterTemplateRunner implements CommandLineRunner {

    private final ChatClient chatClient;

    DelimiterTemplateRunner(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public void run(String... args) {

        // ---- Example 6: custom < > delimiters (docs example) ----
        String a6 = this.chatClient.prompt()
                .user(u -> u
                        .text("Tell me the names of 5 movies whose soundtrack was composed by <composer>")
                        .param("composer", "John Williams"))
                .templateRenderer(StTemplateRenderer.builder()
                        .startDelimiterToken('<')
                        .endDelimiterToken('>')
                        .build())
                .call()
                .content();
        System.out.println("=== 6) custom < > delimiters ===");
        System.out.println(a6);

        // ---- Example 7: JSON in the prompt ----
        String a7 = this.chatClient.prompt()
                .user(u -> u
                        .text("""
                                Extract the data from the text below and return JSON in this shape:
                                {"name": "string", "age": number}

                                Text: <input>
                                """)
                        .param("input", "Maria is 34 years old."))
                .templateRenderer(StTemplateRenderer.builder()
                        .startDelimiterToken('<')
                        .endDelimiterToken('>')
                        .build())
                .call()
                .content();
        System.out.println("=== 7) JSON in prompt with < > delimiters ===");
        System.out.println(a7);

        // ---- Example 9: NoOpTemplateRenderer on ChatClient ----
        String a9 = this.chatClient.prompt()
                .user(u -> u.text("Explain what the placeholder {name} means in a template engine."))
                .templateRenderer(new NoOpTemplateRenderer())
                .call()
                .content();
        System.out.println("=== 9) NoOpTemplateRenderer (no substitution) ===");
        System.out.println(a9);

        // ---- Example 10: custom TemplateRenderer on ChatClient ----
        String a10 = this.chatClient.prompt()
                .user(u -> u
                        .text("Summarize the topic %topic% for a %audience%.")
                        .param("topic", "Spring AI")
                        .param("audience", "Java developer"))
                .templateRenderer(new PercentTemplateRenderer())
                .call()
                .content();
        System.out.println("=== 10) custom PercentTemplateRenderer ===");
        System.out.println(a10);
    }
}
