package com.example.templates.custom;

import java.util.Map;

import org.springframework.ai.template.TemplateRenderer;

/**
 * Example 10: a custom TemplateRenderer that uses %key% placeholders.
 *
 * Illustration only: no validation and no escaping. Use a real template engine in production.
 */
public class PercentTemplateRenderer implements TemplateRenderer {

    @Override
    public String apply(String template, Map<String, ? extends Object> variables) {
        String result = template;
        for (Map.Entry<String, ? extends Object> entry : variables.entrySet()) {
            result = result.replace("%" + entry.getKey() + "%", String.valueOf(entry.getValue()));
        }
        return result;
    }
}
