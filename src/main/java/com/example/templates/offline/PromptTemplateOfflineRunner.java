package com.example.templates.offline;

import java.util.Map;

import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.template.NoOpTemplateRenderer;
import org.springframework.ai.template.ValidationMode;
import org.springframework.ai.template.st.StTemplateRenderer;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.example.templates.custom.PercentTemplateRenderer;

/**
 * Offline examples (profile tpl-offline). No model call is made.
 *
 * Covers examples 4, 5, 8, 9 and 10 from the explanation:
 *   4  PromptTemplate used directly (render / create)
 *   5  StTemplateRenderer used standalone (apply)
 *   8  validation modes for missing variables
 *   9  NoOpTemplateRenderer
 *   10 custom TemplateRenderer
 *
 * Run: mvn spring-boot:run -Dspring-boot.run.profiles=tpl-offline
 */
@Component
@Profile("tpl-offline")
class PromptTemplateOfflineRunner implements CommandLineRunner {

    @Override
    public void run(String... args) {

        // ---- Example 4: PromptTemplate directly ----
        section("4a) PromptTemplate.render(Map) -> String");
        PromptTemplate template = new PromptTemplate(
                "Tell me the names of 5 movies whose soundtrack was composed by {composer}");
        System.out.println(template.render(Map.of("composer", "Hans Zimmer")));

        section("4b) PromptTemplate.create(Map) -> Prompt (can be passed to chatClient.prompt(Prompt))");
        Prompt prompt = template.create(Map.of("composer", "Hans Zimmer"));
        System.out.println(prompt.getContents());

        // ---- Example 5: StTemplateRenderer standalone ----
        section("5) StTemplateRenderer.apply(template, model)");
        StTemplateRenderer renderer = StTemplateRenderer.builder().build();
        System.out.println(renderer.apply(
                "Hello {name}, you have {count} new messages.",
                Map.of("name", "Ada", "count", 3)));

        // ---- Example 8: validation modes for missing variables ----
        section("8a) ValidationMode.THROW (default) - missing variable 'day'");
        StTemplateRenderer throwing = StTemplateRenderer.builder()
                .validationMode(ValidationMode.THROW)
                .build();
        try {
            throwing.apply("Hello {name}, today is {day}", Map.of("name", "Ada"));
        }
        catch (RuntimeException ex) {
            System.out.println("Exception: " + ex.getClass().getSimpleName() + " - " + ex.getMessage());
        }

        section("8b) ValidationMode.WARN - missing variable 'day'");
        StTemplateRenderer warning = StTemplateRenderer.builder()
                .validationMode(ValidationMode.WARN)
                .build();
        System.out.println("Result: " + warning.apply("Hello {name}, today is {day}", Map.of("name", "Ada")));

        section("8c) ValidationMode.NONE - missing variable 'day'");
        StTemplateRenderer none = StTemplateRenderer.builder()
                .validationMode(ValidationMode.NONE)
                .build();
        System.out.println("Result: " + none.apply("Hello {name}, today is {day}", Map.of("name", "Ada")));

        // ---- Example 9: NoOpTemplateRenderer ----
        section("9) NoOpTemplateRenderer - text is returned unchanged");
        System.out.println(new NoOpTemplateRenderer().apply(
                "Keep {this} exactly as written.", Map.of("this", "IGNORED")));

        // ---- Example 10: custom TemplateRenderer ----
        section("10) PercentTemplateRenderer (custom engine with %key% placeholders)");
        System.out.println(new PercentTemplateRenderer().apply(
                "Summarize the topic %topic% for a %audience%.",
                Map.of("topic", "Spring AI", "audience", "Java developer")));
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }
}
