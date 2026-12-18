# Security Guardrails

This document defines safeguards required before Nice App Factory can generate, build, export, or install user projects. These are requirements, not a claim that every control is already implemented.

## Required safeguards

1. **Signing-key isolation**
   - Keep release keystores outside source control and generated-project ZIP backups.
   - Require explicit user confirmation before release signing.
   - Never print passwords or private key material in logs.

2. **Secret hygiene**
   - Scan generated and edited source for likely hardcoded API keys, tokens, and private keys.
   - Redact sensitive values from diagnostics.
   - Store provider credentials using platform-appropriate secure storage; never embed them in generated app source by default.

3. **Permission review**
   - Explain sensitive permissions and the feature that requires each one.
   - Ask for user approval before adding sensitive permissions to a generated manifest.
   - Do not request permissions that are unrelated to the selected app features.

4. **Dependency and license review**
   - Record dependency coordinates and versions in the project metadata.
   - Surface license and known compatibility concerns before packaging.
   - Do not silently replace dependency versions during repair.

5. **Generated-code risk review**
   - Flag risky reflection, dynamic code loading, shell execution, and other suspicious patterns for review.
   - Treat AI-generated code and imported project files as untrusted input.
   - A heuristic warning is not proof that code is malicious or safe.

6. **Backup, recovery, and rollback**
   - Snapshot affected project files before automated repairs.
   - Show the proposed patch and affected paths before applying it.
   - Restore the snapshot if a patch or verification step fails.

## Release gate

Before a release APK is exported, the factory should:
- complete secret and permission checks;
- report dependency/license warnings;
- verify the APK package, manifest, and signature;
- keep debug and release signing paths separate; and
- require user confirmation before installation or release signing.

## Implementation status

The controls above are a security specification. Each control must be connected to the actual project-generation, editing, build, and export paths and covered by tests before it is described in the app as implemented.
