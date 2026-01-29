# gitman

An opinionated Java CLI for git operations.

## Requirements

- Java 21+
- Maven 3.6+

## Build

```bash
./build.sh
```

Or manually:

```bash
mvn clean package
```

## Usage

```bash
./gitman [command] [options]
```

Or run directly with Java:

```bash
java -jar target/gitman-0.1.0.jar [command] [options]
```

## Commands

| Command | Description |
|---------|-------------|
| `scan` | Recursively scan directories for git repositories and show status summary |
| `status` | Show git working tree status |
| `fix-author` | Rewrite git history to fix author name/email |

## Examples

Scan current directory for git repos:

```bash
./gitman scan
```

Scan a specific directory:

```bash
./gitman scan /path/to/projects
```

## License

MIT
