# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

```bash
# Build the project (creates fat JAR)
./build.sh
# or
mvn clean package

# Run the CLI
./gitman [command] [options]
# or
java -jar target/gitman-0.1.0.jar [command] [options]

# Run tests
mvn test

# Compile only (faster for development)
mvn compile
```

## CLI Commands

- `scan` - Recursively scan directories for git repos and show status summary
- `status` - Show git working tree status
- `fix-author` - Rewrite git history to fix author name/email

## Architecture

**Java 21 Maven project** - An opinionated CLI for git operations using PicoCLI framework.

### Package Structure

```
com.gitman/
├── Application.java      # Entry point, PicoCLI command registration
├── commands/             # CLI subcommands (Runnable implementations)
├── git/                  # Git command execution (GitExecutor, GitResult)
├── model/                # Data models (RepoStatus record)
├── service/              # Business logic (ScanService)
└── utils/                # Output formatting (Printer, Text for ANSI colors)
```

### Key Design Decisions

- **Direct git CLI execution** via ProcessBuilder rather than JGit library
- **PicoCLI** for command-line parsing with annotation-based subcommands
- **Immutable records** for data models (RepoStatus, GitResult)
- **ANSI color output** via Text utility class for terminal UX
- **Fat JAR** built with maven-shade-plugin for single-file distribution

### Adding New Commands

1. Create class in `commands/` implementing `Runnable` with `@Command` annotation
2. Register in `Application.java` subcommands array
3. Use `GitExecutor` for git operations, `Printer`/`Text` for output
