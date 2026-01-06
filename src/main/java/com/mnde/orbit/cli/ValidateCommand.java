package com.mnde.orbit.cli;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import picocli.CommandLine;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@CommandLine.Command(
        name = "validate",
        description = "Validate an Orbit intent (strict, fail-closed)."
)
public class ValidateCommand implements Runnable {

    @CommandLine.Parameters(
            index = "0",
            description = "Path to an Orbit JSON file."
    )
    File file;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final Set<String> TOP_LEVEL_FIELDS =
            Set.of("orbit", "id", "action", "payload");

    @Override
    public void run() {
        try {
            String json = Files.readString(file.toPath());
            validateJson(json);
            System.out.println("OK");
        } catch (ValidationException ve) {
            System.err.println("INVALID");
            for (String err : ve.errors) {
                System.err.println("- " + err);
            }
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(2);
        }
    }

    /* ============================================================
       Reusable validator (used by `open`, later by export, etc.)
       ============================================================ */

    public static void validateJsonOrExit(String json) {
        try {
            validateJson(json);
        } catch (ValidationException ve) {
            System.err.println("INVALID");
            for (String err : ve.errors) {
                System.err.println("- " + err);
            }
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(2);
        }
    }

    private static void validateJson(String json) throws Exception {
        List<String> errors = new ArrayList<>();

        JsonNode root;
        try {
            root = MAPPER.readTree(json);
        } catch (Exception e) {
            throw new ValidationException(List.of("Invalid JSON: " + e.getMessage()));
        }

        if (!root.isObject()) {
            throw new ValidationException(List.of("Root must be a JSON object."));
        }

        // Unknown top-level fields
        root.fieldNames().forEachRemaining(f -> {
            if (!TOP_LEVEL_FIELDS.contains(f)) {
                errors.add("Unknown top-level field: \"" + f + "\"");
            }
        });

        requireText(root, "orbit", errors);
        requireText(root, "id", errors);
        requireText(root, "action", errors);
        requireObject(root, "payload", errors);

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        // Version enforcement
        if (!"1.0".equals(root.get("orbit").asText())) {
            throw new ValidationException(
                    List.of("Unsupported Orbit version: " + root.get("orbit").asText())
            );
        }

        // Action enforcement (v1.0)
        if (!"open".equals(root.get("action").asText())) {
            throw new ValidationException(
                    List.of("Unsupported action: " + root.get("action").asText())
            );
        }

        // Payload rules for "open"
        JsonNode payload = root.get("payload");
        JsonNode url = payload.get("url");

        if (url == null || !url.isTextual() || url.asText().isBlank()) {
            errors.add("payload.url is required and must be a non-empty string.");
        } else if (!(url.asText().startsWith("http://")
                || url.asText().startsWith("https://"))) {
            errors.add("payload.url must start with http:// or https://");
        }

        payload.fieldNames().forEachRemaining(f -> {
            if (!"url".equals(f)) {
                errors.add("Unknown payload field for action \"open\": \"" + f + "\"");
            }
        });

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    private static void requireText(JsonNode root, String field, List<String> errors) {
        JsonNode n = root.get(field);
        if (n == null) {
            errors.add("Missing required field: \"" + field + "\"");
        } else if (!n.isTextual()) {
            errors.add("\"" + field + "\" must be a string.");
        }
    }

    private static void requireObject(JsonNode root, String field, List<String> errors) {
        JsonNode n = root.get(field);
        if (n == null) {
            errors.add("Missing required field: \"" + field + "\"");
        } else if (!n.isObject()) {
            errors.add("\"" + field + "\" must be an object.");
        }
    }

    /* ============================================================
       Internal exception (keeps control flow explicit)
       ============================================================ */

    private static final class ValidationException extends Exception {
        final List<String> errors;

        ValidationException(List<String> errors) {
            this.errors = errors;
        }
    }
}

