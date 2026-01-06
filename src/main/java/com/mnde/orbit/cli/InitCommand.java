package com.mnde.orbit.cli;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import picocli.CommandLine;

import java.io.File;
import java.nio.file.Files;
import java.util.UUID;

@CommandLine.Command(
        name = "init",
        description = "Create a starter Orbit v1.0 intent."
)
public class InitCommand implements Runnable {

    @CommandLine.Option(
            names = {"-o", "--out"},
            description = "Output file (default: orbit.json)"
    )
    private File out = new File("orbit.json");

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    public void run() {
        try {
            if (out.exists()) {
                throw new IllegalStateException("Refusing to overwrite existing file: " + out.getName());
            }

            ObjectNode root = MAPPER.createObjectNode();
            root.put("orbit", "1.0");
            root.put("id", UUID.randomUUID().toString());
            root.put("action", "open");

            ObjectNode payload = MAPPER.createObjectNode();
            payload.put("url", "https://example.com");
            root.set("payload", payload);

            String json = MAPPER
                    .writerWithDefaultPrettyPrinter()
                    .writeValueAsString(root) + "\n";

            Files.writeString(out.toPath(), json);

            System.out.println("Wrote " + out.getName());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(2);
        }
    }
}
