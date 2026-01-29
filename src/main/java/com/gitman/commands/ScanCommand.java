package com.gitman.commands;

import com.gitman.model.RepoStatus;
import com.gitman.service.ScanService;
import com.gitman.utils.Printer;
import com.gitman.utils.Text;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Command(
    name = "scan",
    description = "Summarize git status of repositories in a directory",
    mixinStandardHelpOptions = true
)
public class ScanCommand implements Runnable {

    @Parameters(
        index = "0",
        description = "Directory to scan",
        defaultValue = "."
    )
    private Path directory;

    @Option(
        names = {"-d", "--depth"},
        description = "Maximum depth to search (default: 3)",
        defaultValue = "3"
    )
    private int maxDepth;

    @Option(
        names = {"-a", "--all"},
        description = "Show all repositories (default: only dirty)"
    )
    private boolean showAll;

    @Option(
        names = {"--fetch"},
        description = "Fetch from remotes before checking status"
    )
    private boolean fetch;

    private final ScanService scanService = new ScanService();

    @Override
    public void run() {
        Path root = directory.toAbsolutePath().normalize();

        if (!Files.isDirectory(root)) {
            Printer.error("Not a directory: " + root);
            return;
        }

        try {
            List<Path> repos = scanService.findRepositories(root, maxDepth);

            if (repos.isEmpty()) {
                Printer.warn("No git repositories found in " + root);
                return;
            }

            Printer.println(Text.dim("Scanning " + repos.size() + " repositories...\n"));

            List<RepoStatus> statuses = new ArrayList<>();
            for (Path repo : repos) {
                if (fetch) {
                    fetchRepo(repo);
                }
                statuses.add(scanService.getStatus(repo, root));
            }

            printSummary(statuses);

        } catch (IOException e) {
            Printer.error("Failed to scan: " + e.getMessage());
        }
    }

    private void fetchRepo(Path repo) {
        var git = new com.gitman.git.GitExecutor(repo.toFile());
        git.execute("fetch", "--quiet");
    }

    private void printSummary(List<RepoStatus> statuses) {
        int maxNameLen = statuses.stream()
            .mapToInt(s -> s.name().length())
            .max()
            .orElse(20);
        maxNameLen = Math.max(maxNameLen, 10);

        int clean = 0;
        int dirty = 0;
        int errors = 0;

        for (RepoStatus status : statuses) {
            if (status.hasError()) {
                errors++;
                printRepoLine(status, maxNameLen);
            } else if (status.isClean() && !status.needsPush() && !status.needsPull() && !status.hasStash()) {
                clean++;
                if (showAll) {
                    printRepoLine(status, maxNameLen);
                }
            } else {
                dirty++;
                printRepoLine(status, maxNameLen);
            }
        }

        Printer.println("");
        printTotals(statuses.size(), clean, dirty, errors);
    }

    private void printRepoLine(RepoStatus status, int maxNameLen) {
        StringBuilder sb = new StringBuilder();

        // Status indicator
        if (status.hasError()) {
            sb.append(Text.red("✗ "));
        } else if (status.isClean() && !status.needsPush() && !status.needsPull()) {
            sb.append(Text.green("✓ "));
        } else {
            sb.append(Text.yellow("● "));
        }

        // Repository name
        String name = padRight(status.name(), maxNameLen);
        sb.append(Text.bold(name));
        sb.append("  ");

        if (status.hasError()) {
            sb.append(Text.red(status.error()));
        } else {
            // Branch
            sb.append(Text.cyan(padRight(status.branch(), 15)));
            sb.append("  ");

            // Changes
            List<String> changes = new ArrayList<>();

            if (status.staged() > 0) {
                changes.add(Text.green("+" + status.staged() + " staged"));
            }
            if (status.modified() > 0) {
                changes.add(Text.yellow("~" + status.modified() + " modified"));
            }
            if (status.untracked() > 0) {
                changes.add(Text.dim("?" + status.untracked() + " untracked"));
            }
            if (status.ahead() > 0) {
                changes.add(Text.magenta("↑" + status.ahead()));
            }
            if (status.behind() > 0) {
                changes.add(Text.magenta("↓" + status.behind()));
            }
            if (status.hasStash()) {
                changes.add(Text.blue("stash"));
            }

            if (changes.isEmpty()) {
                sb.append(Text.dim("clean"));
            } else {
                sb.append(String.join("  ", changes));
            }
        }

        Printer.println(sb.toString());
    }

    private void printTotals(int total, int clean, int dirty, int errors) {
        StringBuilder sb = new StringBuilder();
        sb.append(Text.dim("Total: ")).append(total).append(" repos");

        if (clean > 0) {
            sb.append("  ").append(Text.green(clean + " clean"));
        }
        if (dirty > 0) {
            sb.append("  ").append(Text.yellow(dirty + " dirty"));
        }
        if (errors > 0) {
            sb.append("  ").append(Text.red(errors + " errors"));
        }

        Printer.println(sb.toString());
    }

    private String padRight(String s, int width) {
        if (s.length() >= width) return s;
        return s + " ".repeat(width - s.length());
    }
}
