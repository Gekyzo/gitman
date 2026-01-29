package com.gitman.commands;

import com.gitman.git.GitExecutor;
import com.gitman.git.GitResult;
import com.gitman.utils.Printer;
import picocli.CommandLine.Command;

@Command(
    name = "status",
    description = "Show the working tree status",
    mixinStandardHelpOptions = true
)
public class StatusCommand implements Runnable {

    @Override
    public void run() {
        GitExecutor git = new GitExecutor();
        GitResult result = git.execute("status");

        if (result.isSuccess()) {
            Printer.println(result.stdout());
        } else {
            Printer.error(result.stderr());
        }
    }
}
