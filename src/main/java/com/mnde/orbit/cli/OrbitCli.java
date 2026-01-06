package com.mnde.orbit.cli;

import picocli.CommandLine;

@CommandLine.Command(
        name = "orbit",
        mixinStandardHelpOptions = true,
        version = "orbit-cli v0.1.0",
        description = "Orbit Protocol CLI (strict, fail-closed).",
        subcommands = {
                InitCommand.class,
                ValidateCommand.class,
                OpenCommand.class,
                ExportCommand.class,
                DecodeNfcCommand.class
        }
)
public class OrbitCli implements Runnable {

    @Override
    public void run() {
        CommandLine.usage(this, System.out);
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new OrbitCli()).execute(args);
        System.exit(exitCode);
    }
}
