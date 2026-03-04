# Contributing to OSGi Validator

This guide covers how to set up your development environment, build the project, and submit contributions to the OSGi Validator project.

## Development Environment

### Prerequisites

- **Java 11 JDK** — source and target compatibility level
- **Maven 3.6+** — or use the included Maven Wrapper (`./mvnw`)
- Refer to the parent project's [CONTRIBUTING guide](https://github.com/BlackBeltTechnology/judo-community/blob/develop/CONTRIBUTING.adoc) for additional JUDO platform requirements

### Project Structure

This is a multi-module Maven reactor project with a single functional module:

```
osgi-validator/
├── pom.xml                         # Parent POM (dependency management, plugin config)
└── hibernate-validator/            # OSGi bundle module
    ├── pom.xml                     # Bundle plugin config, embedded dependencies
    └── src/main/
        ├── java/                   # Production source
        └── test/                   # Test source
```

## Build Commands

```bash
# Run all tests
./mvnw clean test

# Full build (compile, test, package, install to local repo)
./mvnw clean install

# Skip quality checks during development
./mvnw clean install -Dqa.failOnError=false
```

## Submitting an Issue

Before filing a new issue, search the [issue tracker](https://github.com/BlackBeltTechnology/osgi-validator/issues) — your problem may already be reported or resolved.

To help maintainers reproduce and fix bugs quickly, include:

- Output of `java -version` and `mvn -version`
- Relevant `pom.xml` or `.flattened-pom.xml` excerpts
- A **minimal reproduction case** that demonstrates the failure

We require a minimal reproduction to confirm bugs efficiently. File new issues using the [issue form](https://github.com/BlackBeltTechnology/osgi-validator/issues/new/choose).

## Submitting a Pull Request

This project follows [GitHub's standard forking model](https://guides.github.com/activities/forking/). Fork the project, make your changes, and submit a pull request.

> **Important:** Every commit must reference a JIRA ticket number (e.g., `JNG-xxxx`). There is no commit without a ticket number.

### Branch Naming

| Branch pattern | Based on | Purpose |
|----------------|----------|---------|
| `feature/JNG-NUMBER_short_summary` | `develop` | New features |
| `bugfix/JNG-NUMBER_short_summary` | release branch | Bug fixes applied to release and newer versions |
| `support/JNG-NUMBER_short_summary` | release branch | Minor changes for previous releases |
| `hotfix/JNG-NUMBER_short_summary` | `master` | Urgent fixes applied to master and develop |

### Git Workflow

The project uses a GitFlow branching model:

```mermaid
gitGraph
    commit id: "initial"
    branch develop
    commit id: "dev-1"
    branch feature/JNG-1
    commit id: "feat-1"
    commit id: "feat-2"
    checkout develop
    merge feature/JNG-1
    commit id: "dev-2"
    branch release/1.0
    commit id: "rc-1"
    checkout master
    merge release/1.0 tag: "v1.0"
    checkout develop
    merge release/1.0
    commit id: "dev-3"
```

**Key branches:**

- **`develop`** — main development branch with latest sources
- **`master`** — latest released sources
- **`feature/*`** — branched from `develop`, merged back into `develop`
- **`release/*`** — branched from `develop` for release preparation, merged into both `master` and `develop`
- **`bugfix/*`** / **`support/*`** — branched from release branches
- **`hotfix/*`** — branched from `master`, merged into both `master` and `develop`

### Versioning

Version numbers follow semantic versioning:

- Feature branches do **not** change version numbers
- The 2nd number on `develop` is incremented when a release branch starts
- Bugfix branches do **not** change version numbers (applied to release branches before merge to master)
- Support branches increment the 3rd number
- Hotfix branches increment the 4th number
