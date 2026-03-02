# CI/CD Flow — Development Version and Branch Handling

This document describes the CI/CD pipeline, branching model, and version numbering used by the OSGi Validator project. All CI workflows run as GitHub Actions.

## Branch Model

The project follows a GitFlow-based branching strategy. Each branch type serves a specific purpose in the release lifecycle:

| Branch | Purpose | Version behavior |
|--------|---------|-----------------|
| `develop` | Active development — latest unreleased code | SNAPSHOT; 2nd number incremented when release branch starts |
| `feature/JNG-*` | New feature work, branched from `develop` | No version change |
| `release/*` (e.g., `1.0-beta1`) | Release preparation and stabilization | Version from POM without `-SNAPSHOT` |
| `bugfix/JNG-*` | Fixes on release branches before final release | No version change |
| `support/JNG-*` | Minor updates to previous releases | 3rd number incremented |
| `hotfix/JNG-*` | Urgent fixes on `master` | 4th number incremented |
| `master` | Latest released sources | Clean release version |

### Branch Flow Diagram

```mermaid
gitGraph
    commit id: "init"
    branch develop
    commit id: "dev work"
    branch feature/JNG-1
    commit id: "feature work"
    checkout develop
    merge feature/JNG-1 id: "merge feat"
    branch feature/JNG-2
    commit id: "feature 2"
    checkout develop
    merge feature/JNG-2 id: "merge feat 2"
    branch release/1.0-beta1
    commit id: "stabilize"
    checkout master
    merge release/1.0-beta1 tag: "v1.0"
    checkout develop
    merge release/1.0-beta1 id: "merge back"
    commit id: "continue dev"
```

## GitHub Actions Workflows

The CI/CD system consists of four interconnected workflows. Each workflow triggers automatically based on branch or tag events.

### build.yml — Main Build Pipeline

Triggers on pushes to `develop` or pull requests targeting `develop`, `master`, `increment/*`, or `release/*`.

```mermaid
flowchart TD
    A[Push / PR event] --> B{Target branch?}
    B -->|master, release/*| C[Set version from POM<br/><i>without -SNAPSHOT</i>]
    B -->|develop, increment/*| D[Set version<br/><i>major.minor.qualifier.date_commitId_branch</i>]
    C --> E[Build and deploy to Nexus]
    D --> E
    E --> F[Create git tag<br/>v&lt;version&gt;]
    F --> G{Branch type?}
    G -->|increment/*, release/*| H[Create merge-pr/&lt;version&gt; tag]
    H --> I[Trigger merge-pr-tagged.yml]
    G -->|develop| J[Build changelog]
    J --> K[Create GitHub prerelease]
    G -->|other| L[Done]
```

### merge-pr-tagged.yml — PR Merge Handler

Triggers when a `merge-pr/*` tag is pushed. Routes the merge based on the version format:

```mermaid
flowchart TD
    A[merge-pr/* tag pushed] --> B[Extract version from tag]
    B --> C{Version format?}
    C -->|major.minor.qualifier<br/><i>release version</i>| D[Merge PR to master]
    D --> E[Trigger create-release-on-master.yml]
    C -->|other<br/><i>development version</i>| F[Squash PR to develop]
    F --> G[Trigger build.yml]
    D --> H[Delete merge-pr tag]
    F --> H
```

### create-release-on-master.yml — Release Publisher

Triggers on pushes to `master`. Creates the official GitHub release:

```mermaid
flowchart LR
    A[Push to master] --> B[Get version from tag]
    B --> C[Build changelog]
    C --> D[Create GitHub release<br/><i>latest</i>]
```

### release.yml — Release Initiator

Manually triggered with a version parameter. Automates the release branch creation:

```mermaid
flowchart TD
    A[Manual trigger<br/>version parameter] --> B{Version = 'auto'?}
    B -->|yes| C[Read version from POM<br/><i>without -SNAPSHOT</i>]
    B -->|no| D[Use given version]
    C --> E[Calculate next version<br/><i>qualifier + 1</i>]
    D --> E
    E --> F[Create PR to master<br/>with release version]
    E --> G[Create PR to develop<br/>with next version]
    F --> H[Triggers build.yml]
    G --> I[Triggers build.yml]
```

## Version Numbers

Versions follow semantic versioning with these rules:

| Event | Version change |
|-------|---------------|
| Start feature branch | No change |
| Start release branch | 2nd number on `develop` incremented |
| Bugfix on release branch | No change (applied before merge to master) |
| Start support branch | 3rd number incremented |
| Start hotfix branch | 4th number incremented |

> **Important:** There is no commit without a JIRA ticket number. Every PR and commit must include `JNG-xxx` in the message.

For development builds (non-release branches), versions use the extended format: `major.minor.qualifier.date_commitId_branchName`.
