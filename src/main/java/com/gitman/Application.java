package com.gitman;

import com.gitman.commands.FixAuthorCommand;
import com.gitman.commands.ScanCommand;
import com.gitman.commands.StatusCommand;
import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(
    name = "gitman",
    description = "An opinionated CLI for git operations",
    version = "gitman 0.1.0",
    mixinStandardHelpOptions = true,
    subcommands = {
        FixAuthorCommand.class,
        ScanCommand.class,
        StatusCommand.class
    }
)
public class Application implements Runnable {

    @Override
    public void run() {
        CommandLine.usage(this, System.out);
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);
    }
}
