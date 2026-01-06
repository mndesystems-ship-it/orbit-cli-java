package com.mnde.orbit.cli;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import picocli.CommandLine;

import java.io.File;
import java.nio.file.Files;
import java.util.UUID;

@CommandLine.Command(
        name = "open",
        description = "Create a valid Orbit v1.0 open intent."
)
public class OpenCommand implements Runnable {

    @CommandLine.Parameters(
            index = "0",
            description = "URL to open (must start with http:// or https://)"
    )
    private String url;

    @CommandLine.Option(
            names = {"-o", "--out"},
            description = "Output file (default: stdout)"
    )
    private File out;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    public void run() {
        try {
            ObjectNode root = MAPPER.createObjectNode();
            root.put("orbit", "1.0");
            root.put("id", UUID.randomUUID().toString());
            root.put("action", "open");

            ObjectNode payload = MAPPER.createObjectNode();
            payload.put("url", url);
            root.set("payload", payload);

            String json = MAPPER
                    .writerWithDefaultPrettyPrinter()
                    .writeValueAsString(root) + "\n";

            // Hard validation — must pass or exit
            ValidateCommand.validateJsonOrExit(json);

            if (out == null) {
                System.out.print(json);
            } else {
                if (out.exists()) {
                    throw new IllegalStateException("Refusing to overwrite: " + out.getPath());
                }
                Files.writeString(out.toPath(), json);
                System.out.println("Wrote " + out.getPath());
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(2);
        }
    }
}

