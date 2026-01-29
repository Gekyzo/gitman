package com.gitman.model;

import java.nio.file.Path;

public record RepoStatus(
    Path path,
    String name,
    String branch,
    int staged,
    int modified,
    int untracked,
    int ahead,
    int behind,
    boolean hasStash,
    String error
) {
    public boolean isClean() {
        return staged == 0 && modified == 0 && untracked == 0;
    }

    public boolean hasError() {
        return error != null;
    }

    public boolean needsPush() {
        return ahead > 0;
    }

    public boolean needsPull() {
        return behind > 0;
    }

    public static RepoStatus error(Path path, String name, String error) {
        return new RepoStatus(path, name, null, 0, 0, 0, 0, 0, false, error);
    }
}
