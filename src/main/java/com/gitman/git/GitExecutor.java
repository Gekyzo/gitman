package com.gitman.git;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GitExecutor {

    private final File workingDirectory;

    public GitExecutor() {
        this(new File(System.getProperty("user.dir")));
    }

    public GitExecutor(File workingDirectory) {
        this.workingDirectory = workingDirectory;
    }

    public GitResult execute(String... args) {
        List<String> command = new ArrayList<>();
        command.add("git");
        command.addAll(List.of(args));

        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(workingDirectory);

            Process process = pb.start();

            String stdout = readStream(process.getInputStream());
            String stderr = readStream(process.getErrorStream());

            int exitCode = process.waitFor();

            return new GitResult(exitCode, stdout, stderr);
        } catch (IOException | InterruptedException e) {
            return new GitResult(-1, "", e.getMessage());
        }
    }

    private String readStream(java.io.InputStream stream) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
            return reader.lines().collect(Collectors.joining("\n"));
        }
    }
}
