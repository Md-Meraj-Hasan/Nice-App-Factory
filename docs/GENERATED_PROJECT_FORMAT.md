# Generated Android Project Format

A project is generated in the app's private storage under:

`files/generated-projects/<project-key>/`

## Current generated structure

```
<project>/
  settings.gradle
  build.gradle
  gradle.properties
  app/
    build.gradle
    src/main/
      AndroidManifest.xml
      java/<application-id-path>/MainActivity.java
      res/
        layout/activity_main.xml
        values/strings.xml
        values/styles.xml
      assets/                 # copied from Nice Library
  factory/
    project-plan.json
    project-data.json
    dependencies.json
```

## Project data snapshot

`factory/project-data.json` is a versioned JSON snapshot. It contains project metadata and the saved app brief, screen plan, feature plan, source, design plan, schema, workflow rules, dependency coordinates, build settings and permission list.

ZIP export archives the generated project folder. ZIP import rejects paths that escape the destination folder, then restores the Factory snapshot when present. ZIPs without a Factory snapshot are treated as source-file imports only.

## Build prerequisites and limitations

The generated folder contains Android Gradle source/configuration files, not a bundled Gradle wrapper. Building it requires a compatible Gradle installation, JDK, Android SDK platform/build-tools, network access for uncached dependencies, and compatible dependency versions.

The factory app's GitHub Actions workflow builds the factory app itself. It is not the local on-device builder for projects created inside the app.
