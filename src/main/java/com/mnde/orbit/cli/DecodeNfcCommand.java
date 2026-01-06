package com.mnde.orbit.cli;

import picocli.CommandLine;

import java.io.File;
import java.nio.file.Files;

@CommandLine.Command(
        name = "decode-nfc",
        description = "Decode an Orbit NDEF file and validate the payload."
)
public class DecodeNfcCommand implements Runnable {

    @CommandLine.Parameters(
            index = "0",
            description = "Path to .ndef file"
    )
    private File file;

    @Override
    public void run() {
        try {
            byte[] data = Files.readAllBytes(file.toPath());
            String json = NdefDecoder.decodeSingleRecord(data);

            System.out.println(json);

            // Hard validation
            ValidateCommand.validateJsonOrExit(json);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(2);
        }
    }
}
