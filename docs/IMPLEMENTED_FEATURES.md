# Nice App Factory — Implemented Feature Inventory

This file distinguishes working project-workspace features from capabilities that are still planned.

## Project workspace

- Create projects with an app category.
- Store app brief, screen plan, feature plan, UI component plan, Java activity source, data schema and workflow rules locally.
- Rename, duplicate and delete projects while carrying or removing their saved data and generated files.
- Generate a native Android Gradle project into app-private storage.
- Browse and preview generated project files.
- Export and import project ZIP archives with a project-data snapshot.
- Preserve up to ten manually created restore points per project.

## Design and source tools

- Add native layout component placeholders from Visual Designer.
- Generate Android layout XML from the saved component plan.
- Edit and save MainActivity Java source.
- Find and replace text, apply basic indentation, and run a delimiter-balance check.
- Run a structural project check and inspect generated project files.

## Libraries and reusable content

- Store reusable component descriptions and Java snippets.
- Import assets using Android's document picker into the shared Nice Library.
- Copy shared assets into a generated project's app/src/main/assets folder.
- Add common AndroidX/Maven dependencies or custom Maven coordinates.

## Project configuration

- Apply starter blueprints for Business, Education, Media, E-commerce, Social, Utility and Game apps.
- Manage screen names.
- Configure application ID, version name, version code, min SDK and target SDK.
- Select common Android permissions and add custom android.permission entries.
- Persist project configuration in project-data snapshots and ZIP backups.

## Verification boundaries

A successful GitHub Actions run compiles the Nice App Factory Android application. It does not prove that every generated third-party project compiles, that its dependencies resolve, or that an APK can already be built locally on the phone.

The following major engines remain future work and must not be represented as complete:
- On-device JDK/Gradle/Android SDK provisioning and APK build/sign pipeline.
- Real AI provider integration (local model and online API selection).
- Full drag-and-drop visual designer with live preview and source synchronization.
- Multi-file professional code editor with syntax highlighting, diagnostics and debugging.
- Generated app runtime testing, emulator/device installation and automated repair.
