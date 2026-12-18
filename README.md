# Nice App Factory

An Android-native app development studio targeting on-device APK creation.

## Product decisions

- Build target: broad Android app categories, with capabilities delivered in staged modules.
- AI engine: selectable Local and Online providers.
- Editing modes: AI-assisted generation, visual designer, and professional source editor.
- Device target: ordinary and powerful Android phones, with capability-aware feature gating.
- Build model: local/on-device build pipeline; no mandatory cloud build server.

## Engineering principles

1. Generate real Android project source, resources, manifests, and dependencies—not WebView-only mockups.
2. Preserve working code through scoped patches, project snapshots, and rollback.
3. Verify builds and app behavior before calling an export successful.
4. Keep signing keys private and never hardcode provider API keys.
5. Make network-dependent AI optional; cache toolchains and dependencies for offline builds after setup.
6. Be honest about device limits: local AI models and Android toolchains can require substantial RAM, storage, and CPU.

## Planned modules

- AI Architect: requirements, project plan, navigation, data model, permissions, and task breakdown.
- Visual Designer: drag/drop components, property editing, responsive previews, and source synchronization.
- Code Studio: project/file explorer, syntax-aware editor, diagnostics, search, and custom code.
- Data & Logic Studio: database schema, app state, workflows, and event logic.
- Project Generator: native Android source, resources, Gradle configuration, and dependency management.
- Local Build Engine: JDK, Gradle, Android SDK/build-tools integration, packaging, signing, and build logs.
- Test & Repair Engine: install/build checks, diagnostics, targeted fixes, regression checks, and rollback.
- Project Manager: isolated workspaces, versions, assets, build variants, and export history.

## First milestone

Create a minimal native Android application shell with:
- a branded home screen,
- a create-project entry point,
- a project workspace model,
- a stable Gradle Android project structure.

Then incrementally implement project generation, editor, visual designer, AI providers, and on-device build tooling. This repository's first commit is a foundation, not a claim that the full local build engine is already complete.

## Build environment

The Android app module uses Java 17 and Android Gradle Plugin. A compatible Android SDK and Gradle installation are required to compile. The on-device build engine is a separate milestone and must be validated on real target devices before being advertised as available.


## Implemented foundation (current main branch)

- Project creation now includes an app-category choice.
- Project Manager supports renaming, duplicating, and deleting saved project records.
- Project metadata and the selected category are stored locally on the device.
- The Android CI workflow now provisions the Android SDK platform/build-tools without requesting the removed legacy SDK tools package.

## Next implementation blocks

The next major blocks are persistent project source/resource storage, native screen generation, visual component editing with source synchronization, a syntax-aware code editor, AI provider adapters (local/online), data/workflow generation, and a tested on-device toolchain. The current GitHub Actions debug build is a CI validation route, not the on-device build engine.

## Current native project workflow

The workspace now includes saved app briefs, screen/component plans, editable Java activity source, data schema/workflow notes, structural project checks, and a native Android Gradle project exporter. Exported project files are stored in the app's private `files/generated-projects/` directory. The exporter creates source/configuration files; it does not yet compile or sign an APK on-device. The GitHub Actions workflow separately builds the factory app's debug APK.

## Libraries and project files

- Project File Manager lists generated Gradle, manifest, Java and project-plan files and provides text previews.
- Nice Library includes reusable component entries and a Java code snippet collection.
- Asset Library imports user-selected files through Android's document picker into app-private storage (`files/nice-library/assets`).
- Imported assets are stored locally; automatic asset-to-layout wiring and full project ZIP export are future implementation steps.
