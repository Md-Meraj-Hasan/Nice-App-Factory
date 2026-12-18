# Project File Manager

The workspace file manager operates only inside the active generated-project directory. It supports recursive file listing, path/name search, file creation with nested parent directories, folder creation, text editing and saving, rename, duplicate, delete with confirmation, refresh, and file metadata.

Text editing is limited to recognized source/config/document extensions and files up to 2 MiB. Binary/unknown files are not opened in the editor. File paths are checked against the generated project root to prevent path traversal. Saves write a temporary sibling file, sync it, then replace the original.

The file manager is a lightweight editor, not yet a full IDE: syntax highlighting, multi-tab editing, undo/redo, and language-aware diagnostics remain future work.
