package com.notesapp.template;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Template engine for processing note templates.
 * Evaluates placeholders like {{date}}, {{username}}, {{time}}.
 * 
 * This is a Little Language (embedded DSL) implementation for note generation.
 */
public class TemplateEngine {
    
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{\\{([^}]+)\\}\\}");
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("HH:mm");
    private static final SimpleDateFormat DATETIME_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    
    /**
     * Process a template string by replacing placeholders with actual values
     * 
     * @param template the template string containing placeholders
     * @param context map of custom placeholder values
     * @return processed string with placeholders replaced
     */
    public static String process(String template, Map<String, String> context) {
        if (template == null) {
            return "";
        }
        
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);
        StringBuffer result = new StringBuffer();
        
        while (matcher.find()) {
            String placeholder = matcher.group(1).trim();
            String replacement = resolvePlaceholder(placeholder, context);
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        
        matcher.appendTail(result);
        return result.toString();
    }
    
    /**
     * Process a template string with default context (no custom values)
     */
    public static String process(String template) {
        return process(template, new HashMap<>());
    }
    
    /**
     * Resolve a placeholder to its actual value
     */
    private static String resolvePlaceholder(String placeholder, Map<String, String> context) {
        // Built-in placeholders
        return switch (placeholder.toLowerCase()) {
            case "date" -> DATE_FORMAT.format(new Date());
            case "time" -> TIME_FORMAT.format(new Date());
            case "datetime" -> DATETIME_FORMAT.format(new Date());
            case "year" -> String.valueOf(new Date().getYear() + 1900);
            case "month" -> new SimpleDateFormat("MMMM").format(new Date());
            case "day" -> new SimpleDateFormat("EEEE").format(new Date());
            default -> resolveCustomPlaceholder(placeholder, context);
        };
    }
    
    /**
     * Resolve custom placeholders from context map
     */
    private static String resolveCustomPlaceholder(String placeholder, Map<String, String> context) {
        // Check if it's a custom placeholder with format "custom:name"
        if (placeholder.startsWith("custom:")) {
            String key = placeholder.substring(7);
            return context.getOrDefault(key, "{{" + placeholder + "}}");
        }
        
        // Direct lookup in context
        return context.getOrDefault(placeholder, "{{" + placeholder + "}}");
    }
}
