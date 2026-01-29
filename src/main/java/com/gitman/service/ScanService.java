package com.gitman.service;

import com.gitman.git.GitExecutor;
import com.gitman.git.GitResult;
import com.gitman.model.RepoStatus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class ScanService {

    private static final Pattern AHEAD_BEHIND = Pattern.compile("\\[ahead (\\d+)(?:, behind (\\d+))?]|\\[behind (\\d+)]");

    public List<Path> findRepositories(Path root, int maxDepth) throws IOException {
        List<Path> repos = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(root, maxDepth)) {
            paths.filter(p -> p.getFileName().toString().equals(".git"))
                 .filter(Files::isDirectory)
                 .map(Path::getParent)
                 .sorted(Comparator.comparing(Path::toString))
                 .forEach(repos::add);
        }

        return repos;
    }

    public RepoStatus getStatus(Path repoPath, Path relativeTo) {
        String name = relativeTo.relativize(repoPath).toString();
        if (name.isEmpty()) {
            name = repoPath.getFileName().toString();
        }

        GitExecutor git = new GitExecutor(repoPath.toFile());

        // Get branch and ahead/behind
        GitResult branchResult = git.execute("status", "--branch", "--porcelain=v2");
        if (!branchResult.isSuccess()) {
            return RepoStatus.error(repoPath, name, branchResult.stderr());
        }

        String branch = parseBranch(branchResult.stdout());
        int[] aheadBehind = parseAheadBehind(branchResult.stdout());

        // Count changes
        GitResult statusResult = git.execute("status", "--porcelain");
        if (!statusResult.isSuccess()) {
            return RepoStatus.error(repoPath, name, statusResult.stderr());
        }

        int[] counts = countChanges(statusResult.stdout());

        // Check for stash
        GitResult stashResult = git.execute("stash", "list");
        boolean hasStash = stashResult.isSuccess() && !stashResult.stdout().isEmpty();

        return new RepoStatus(
            repoPath,
            name,
            branch,
            counts[0],  // staged
            counts[1],  // modified
            counts[2],  // untracked
            aheadBehind[0],
            aheadBehind[1],
            hasStash,
            null
        );
    }

    private String parseBranch(String output) {
        for (String line : output.split("\n")) {
            if (line.startsWith("# branch.head ")) {
                return line.substring(14);
            }
        }
        return "unknown";
    }

    private int[] parseAheadBehind(String output) {
        int ahead = 0;
        int behind = 0;

        for (String line : output.split("\n")) {
            if (line.startsWith("# branch.ab ")) {
                String ab = line.substring(12);
                String[] parts = ab.split(" ");
                for (String part : parts) {
                    if (part.startsWith("+")) {
                        ahead = Integer.parseInt(part.substring(1));
                    } else if (part.startsWith("-")) {
                        behind = Integer.parseInt(part.substring(1));
                    }
                }
                break;
            }
        }

        return new int[]{ahead, behind};
    }

    private int[] countChanges(String output) {
        int staged = 0;
        int modified = 0;
        int untracked = 0;

        for (String line : output.split("\n")) {
            if (line.isEmpty()) continue;

            char index = line.charAt(0);
            char worktree = line.charAt(1);

            if (index == '?') {
                untracked++;
            } else {
                if (index != ' ' && index != '?') {
                    staged++;
                }
                if (worktree != ' ' && worktree != '?') {
                    modified++;
                }
            }
        }

        return new int[]{staged, modified, untracked};
    }
}
