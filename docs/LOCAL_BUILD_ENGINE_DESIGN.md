# Local Build Engine Contract

Validate project metadata and source; detect ABI/RAM/storage; provision checksummed JDK, Gradle, Android platforms and build-tools; keep versioned caches; generate and verify Gradle wrapper; isolate per-project builds; run cancellable Gradle with bounded memory and full logs; inspect APK manifest/package/min SDK/signature; install only after confirmation; encrypt signing keys and exclude them from ZIP backups.

Design contract only. On-device APK building is not yet implemented.
