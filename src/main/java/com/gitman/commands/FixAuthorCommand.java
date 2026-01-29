package com.gitman.commands;

import com.gitman.git.GitExecutor;
import com.gitman.git.GitResult;
import com.gitman.utils.Printer;
import com.gitman.utils.Text;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.Console;

@Command(
    name = "fix-author",
    description = "Update git author name and email for commits in the repository",
    mixinStandardHelpOptions = true
)
public class FixAuthorCommand implements Runnable {

    @Option(names = "--name", required = true, description = "New author/committer name")
    private String name;

    @Option(names = "--email", required = true, description = "New author/committer email")
    private String email;

    @Option(names = "--lines", description = "Number of last commits to update (default: all commits)")
    private Integer numCommits;

    @Override
    public void run() {
        GitExecutor git = new GitExecutor();

        // Check if we're in a git repository
        GitResult checkRepo = git.execute("rev-parse", "--git-dir");
        if (!checkRepo.isSuccess()) {
            Printer.error("Error: Not a git repository");
            return;
        }

        // Get commits that will be affected
        GitResult logResult;
        if (numCommits != null) {
            logResult = git.execute("log", "-n", String.valueOf(numCommits), "--format=%h|%an|%ae|%ar|%s");
        } else {
            logResult = git.execute("log", "--format=%h|%an|%ae|%ar|%s");
        }

        if (!logResult.isSuccess()) {
            Printer.error("Error: Failed to retrieve commit history");
            return;
        }

        String[] commits = logResult.stdout().split("\n");
        if (commits.length == 0 || (commits.length == 1 && commits[0].isEmpty())) {
            Printer.warn("No commits found to update.");
            return;
        }

        // Display preview
        Printer.println("New author information:");
        Printer.info("  Name:  " + name);
        Printer.info("  Email: " + email);
        Printer.println("");
        Printer.println("Commits to be updated (" + commits.length + "):");
        Printer.println("");

        for (String commit : commits) {
            String[] parts = commit.split("\\|", 5);
            if (parts.length >= 5) {
                String hash = parts[0];
                String authorName = parts[1];
                String authorEmail = parts[2];
                String date = parts[3];
                String message = parts[4];

                Printer.println("  " + Text.yellow(hash) + " " + message);
                Printer.println("         " + Text.dim(authorName + " <" + authorEmail + "> " + date));
            }
        }
        Printer.println("");

        // Ask for confirmation
        if (!confirm("This will rewrite git history. Continue? (y/N) ")) {
            Printer.println("Aborted.");
            return;
        }

        // Determine revision range and execute filter-branch
        String envFilter = String.format(
            "GIT_AUTHOR_NAME='%s'; GIT_AUTHOR_EMAIL='%s'; GIT_COMMITTER_NAME='%s'; GIT_COMMITTER_EMAIL='%s';",
            name, email, name, email
        );

        GitResult result;
        if (numCommits != null) {
            // Get the base commit hash
            GitResult baseResult = git.execute("rev-parse", "HEAD~" + numCommits);
            if (!baseResult.isSuccess()) {
                Printer.error("Error: Not enough commits in history. Repository has fewer than " + numCommits + " commits.");
                return;
            }
            String baseCommit = baseResult.stdout().trim();
            String revRange = baseCommit + "..HEAD";

            result = git.execute("filter-branch", "-f", "--env-filter", envFilter, "--tag-name-filter", "cat", "--", revRange);
        } else {
            result = git.execute("filter-branch", "-f", "--env-filter", envFilter, "--tag-name-filter", "cat", "--", "--branches", "--tags");
        }

        if (result.isSuccess()) {
            Printer.println("");
            Printer.success("Done! Author information updated.");
            Printer.println("Use 'git push --force' to update the remote (if applicable).");
        } else {
            Printer.error("Failed to update author information:");
            Printer.error(result.stderr());
        }
    }

    private boolean confirm(String prompt) {
        Console console = System.console();
        if (console != null) {
            String response = console.readLine(prompt);
            return response != null && response.toLowerCase().startsWith("y");
        } else {
            // Fallback for non-interactive environments
            Printer.print(prompt);
            try {
                int ch = System.in.read();
                Printer.println("");
                return ch == 'y' || ch == 'Y';
            } catch (Exception e) {
                return false;
            }
        }
    }
}
