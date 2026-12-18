# Local Build Engine Contract

The Local Build Engine must compile generated Android projects on the user's device. GitHub Actions may validate the Factory app, but it is not a substitute for the on-device builder.

## Preconditions and toolchain

- Validate project metadata, source files, resources, manifest, and dependency declarations.
- Detect device ABI, available RAM, free storage, battery/thermal constraints, and supported Android API levels.
- Provision checksummed JDK, Gradle, Android SDK platforms, build-tools, AAPT2, D8/R8, ZIP alignment, and APK signing tools.
- Keep toolchains and dependency caches versioned. After required files are cached, support offline builds where Gradle dependencies permit it.
- Generate and verify the Gradle wrapper for each exported project.
- Isolate each project's build directory and cache state.

## Build pipeline

1. **Prepare sources:** validate project identity, source tree, resources, and selected build variant.
2. **Generate Gradle project:** create or synchronize settings, root/app build files, wrapper configuration, and required Android project metadata.
3. **Verify dependencies and resources:** resolve dependencies, check repositories and versions, validate XML/resources, and report missing artifacts.
4. **Compile Java/Kotlin:** run the appropriate Gradle compilation tasks and retain actionable compiler diagnostics.
5. **Compile resources and DEX:** invoke Android resource processing and D8/R8 through the Android Gradle Plugin.
6. **Package and sign:** assemble, align, and sign the APK using isolated debug or user-authorized release signing.
7. **Verify APK:** inspect package name, manifest, min SDK, ABI requirements, file integrity, and signature verification result.
8. **Export APK:** copy the verified artifact to a user-selected destination and report its exact path, variant, version, and checksum.

A stage must not be marked complete merely because a command was started or an output file exists. Record and validate the command result and expected artifacts.

## Runtime behavior

- Run builds as cancellable background jobs with bounded memory and streaming logs.
- Persist stage, exit code, timestamps, and log location so interrupted jobs can be diagnosed and safely resumed or restarted.
- Use device-capability profiles to reduce parallelism and memory use on ordinary phones; explain when a build cannot safely proceed.
- Never silently switch to a cloud build when local resources are insufficient.
- Keep per-project build outputs isolated to prevent cross-project contamination.

## Signing and installation

- Keep release keystores outside source control and generated-project ZIP backups.
- Never log signing passwords or private key material.
- Require explicit user confirmation before release signing or installing an APK.
- Verify the final APK signature and package metadata before reporting export success.

## Current implementation status

This is a design contract. The repository's GitHub Actions workflow builds the Factory app for CI; it does not yet provide the on-device JDK/Gradle/SDK provisioning and APK compilation pipeline described here. Each stage must be implemented and device-tested before it is advertised as available.
