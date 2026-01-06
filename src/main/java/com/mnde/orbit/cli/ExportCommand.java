// src/main/java/com/mnde/orbit/cli/ExportCommand.java
package com.mnde.orbit.cli;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import picocli.CommandLine;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

@CommandLine.Command(
        name = "export",
        description = "Export a validated Orbit intent."
)
public class ExportCommand implements Runnable {

    @CommandLine.Parameters(
            index = "0",
            description = "Path to an Orbit JSON file."
    )
    private File file;

    @CommandLine.Option(
            names = "--qr",
            description = "Export intent as QR code PNG."
    )
    private boolean qr;

    @CommandLine.Option(
            names = "--nfc",
            description = "Export intent as NDEF binary (.ndef)."
    )
    private boolean nfc;

    @CommandLine.Option(
            names = {"-o", "--out"},
            description = "Output file."
    )
    private File out;

    @Override
    public void run() {
        try {
            if (!qr && !nfc) {
                throw new IllegalStateException("You must specify --qr or --nfc");
            }

            if (qr && nfc) {
                throw new IllegalStateException("Choose only one export format");
            }

            if (!file.exists()) {
                throw new IllegalStateException("File not found: " + file.getPath());
            }

            String json = Files.readString(file.toPath());

            // Strict validation first
            ValidateCommand.validateJsonOrExit(json);

            if (nfc) {
                File target = (out != null) ? out : new File("intent.ndef");
                if (target.exists()) {
                    throw new IllegalStateException("Refusing to overwrite: " + target.getPath());
                }

                byte[] ndef = NdefEncoder.encodeOrbitJson(json);
                Files.write(target.toPath(), ndef);

                System.out.println("Wrote " + target.getPath());
                return;
            }

            // QR export (raw JSON payload)
            File target = (out != null) ? out : new File("intent.png");
            if (target.exists()) {
                throw new IllegalStateException("Refusing to overwrite: " + target.getPath());
            }

            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(
                    json,
                    BarcodeFormat.QR_CODE,
                    512,
                    512
            );

            Path outPath = target.toPath();
            MatrixToImageWriter.writeToPath(matrix, "PNG", outPath);

            System.out.println("Wrote " + target.getPath());

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(2);
        }
    }
}
