# Project Wizard for Maven

`prjwiz` is an interactive Maven project generator that remembers your answers between runs.

Run it from any directory: it asks a few questions, shows a summary, and on confirmation generates a ready-to-build Maven project there.

## Features

- Generates the standard Maven directory structure and a main class entry point.
- Produces a configured `pom.xml`, with optional Jar, Fat Jar (shade) and Javadoc plugins.
- Optional Git setup: a `.gitignore` plus GitHub `<url>` and `<developers>` entries in the pom.
- Remembers your last answers and offers them as defaults on the next run.

## Requirements

- **Java 21** or later to run the wizard. Generated projects can target Java 8 or later.

## Installation

Get the latest Windows installer from the [Releases page](https://github.com/lacavel/project-wizard/releases/latest) and run it:

```bash
project-wizard-1.0.0-windows-setup.exe
```

Alternatively, download the raw release folder and add it to your `PATH`.

## Usage

```bash
prjwiz [new|clean]

    new           Generate a Maven project in the current directory (default)
    clean         Forget the saved answers
    -h, --help    Show this help
```

The project is created in `./<artifactId>/` in the current directory.

## Prompts

Defaults come from your last answers.

| Prompt          | Default                                    | Notes                                                                                        |
| --------------- | ------------------------------------------ | -------------------------------------------------------------------------------------------- |
| Artifact ID     | none                                       | e.g. `my-app`                                                                                |
| Group ID        | last value used                            | e.g. `com.example`. At least two lowercase segments.                                         |
| Developer ID    | last segment of the Group ID               | Your GitHub username; only used when Git integration is on                                   |
| Main class      | last value used, else from the Artifact ID | `my-app` gives `App`                                                                         |
| Java version    | last value used, else the running JDK      | 8 up to 25, or up to your JDK's version if it is newer                                       |
| Git integration | last value used                            | Adds a `.gitignore`, plus `<url>` and `<developers>` pointing at `github.com/<Developer ID>` |
| Jar plugin      | last value used                            | `maven-jar-plugin`, with the main class in the manifest                                      |
| Fat Jar plugin  | last value used                            | `maven-shade-plugin`, builds `<artifactId>-<version>-fat.jar`                                |
| Javadoc plugin  | last value used                            | `maven-javadoc-plugin`                                                                       |

After reviewing the summary, confirm to generate the project.

## Output

For Artifact ID `my-app` and Group ID `com.example`:

```text
my-app/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/app/
│   │   │       └── App.java
│   │   └── resources/
│   └── test/
│       └── java/
├── pom.xml
└── .gitignore      (if Git integration is enabled)
```

The main class lives in the package `<Group ID>.<last word of the Artifact ID>`. The pom always includes `exec-maven-plugin`, so `mvn compile exec:java` runs it.

## Saved answers

Your last answers are saved after each successful generation and offered as defaults on the next run:

- **Linux / macOS**: `~/.config/prjwiz/descriptor.json`
- **Windows**: `%APPDATA%\prjwiz\descriptor.json`

`prjwiz clean` deletes them.

## Licensing

This project is licensed under the MIT License - see [`LICENSE`](LICENSE) for details.

This tool bundles [JLine](https://github.com/jline/jline3), distributed under the BSD 3-Clause License, and [Gson](https://github.com/google/gson), distributed under the Apache License 2.0. See [`THIRD-PARTY-LICENSES.txt`](THIRD-PARTY-LICENSES.txt) for the full notice.

## Author

- **lacavel**
