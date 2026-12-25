# Android Studio UCAS • desktop comparison

Reference on 24 December 2026: the [official stable channel](https://developer.android.com/studio/releases) identified Android Studio Rabbit 3. See the [window and toolbar guide](https://developer.android.com/studio/intro/user-interface) and [Layout Editor workflow](https://developer.android.com/studio/write/layout-editor.html). Desktop has persistent project navigation, tool windows, a central editor and a device target. On phones UCAS uses a drawer, tabs, expandable bottom tools and on-device package installation.

Implemented and Tested applies only to the specified test boundary. Partially Supported includes source paths pending runtime checks. Missing means no verified workflow was identified in this edition. Technical limits and external services are called out separately. No complete desktop parity claim is made.

| Workflow | Status | Evidence and remaining work |
|---|---|---|
| New Project, Open, Recent Projects, Settings, Get from Version Control | Partially Supported | MainScreenActions, MainActivity and Room. Validate permissions and layout on small displays. |
| Open ZIP Project, source export | Partially Supported | Android document picker integration needs device validation. |
| Portable archive filters and round trip | Implemented and Tested | Standalone JVM harness with Arabic text and unsafe entries. |
| Pin, unpin and forget | Partially Supported | Separate from destructive delete. Test persistence, rename and aliases. |
| Setup, progress, offline install, retry | Partially Supported | Parallel local archive extraction. Progress is coarse. |
| Download manager, transfer ETA, pause, resume, repair | Missing | No new resumable remote installer. |
| Plugins, plugin library, integrated extensions | Partially Supported | Four receipts verified. Load and ABI checks pending. |
| SDK Manager, Manage Environment, dependency GUI | Missing | Bundled SDK is not a general version manager. |
| Empty Views, Basic Views, Bottom Navigation, Navigation Drawer, No Activity, Compose | Partially Supported | Packaged recipes exist in core.cgt. Check both generation and execution. |
| Java and Kotlin, package, name, location, min SDK, Material, AndroidX | Partially Supported | Template parameters vary. |
| Login, standalone JVM projects, multi-module wizard, global Groovy / Kotlin DSL choice | Missing | No verified equivalent wizard for all options. |
| Java, Kotlin, XML, Gradle highlighting, tabs, line numbers, selection, undo, redo | Partially Supported | Sora, tree-sitter and IDEEditor. Validate each language and keyboard. |
| Suggestions, completion, auto-import, quick fixes, errors, warnings, signature help, documentation | Partially Supported | Language services vary. No desktop-equivalence test. |
| Auto-indent, brackets, folding, formatting, comment, duplicate line, snippets, autosave | Partially Supported | Editor features and actions. Crash recovery and snippet coverage need device checks. |
| Search, replace, project search, find usages, declaration, rename | Partially Supported | Check indexing, multi-file edits and undo. |
| Extract Method, Optimize Imports, full Live Templates | Missing | No verified cross-language implementation. |
| Project tree, resource directories, file CRUD, open with | Partially Supported | File tree actions. Verify move, duplicate and package-aware refactors. |
| Android and Packages grouping, full New menus, Asset Studio | Missing | No complete desktop project model. |
| Code, Split, Design, refresh, insert palette | Partially Supported | Framework-only editable split draft and separate existing Layout Editor. |
| Component tree, drag and drop, attributes, device size, orientation, zoom | Partially Supported | Bundled Layout Editor requires runtime validation. Split mode has limited literal attributes. |
| Full constraints, Blueprint, night-qualified resources, exact layoutlib fidelity | Technically Limited | Framework views cannot reproduce full project themes or custom views. |
| Compose, Material 3, state, Lazy lists, animation, ViewModel, Navigation | Partially Supported | Template, lab and plugin. Requires compatible project dependencies. |
| Compose Preview, @Preview | Partially Supported | Existing extension, separate from APK installation. |
| Interactive Compose Preview | Missing | No verified interactive workflow. |
| Gradle sync, tasks, clean, rebuild, APK, AAB, test tasks, variants | Partially Supported | Tooling API and project-defined tasks. Device builds pending. |
| Signed APK and bundle wizard, managed flavors and version catalog UI | Missing | Gradle scripts may configure them. No verified wizard. |
| Google Maven, Maven Central, GitHub clone, push, pull | Requires External Service | Remote endpoints, credentials or matching cache required. |
| Local Maven and offline builds | Partially Supported | POM inventory and host builds only. |
| Run, rerun, cancel build, terminal, Logcat, build output, problems, stack traces | Partially Supported | Editor actions, Termux and log sender. Android installation needs consent. |
| Debug, breakpoints, stepping, variables, expression evaluation | Partially Supported | Debug actions and JDWP paths. Check each step on target. |
| APK analyzer, SQLite inspector, CPU and memory profiling | Partially Supported | Add-on, sqlite-debugger and profiler modules. Needs runtime verification. |
| Desktop network inspector, bundled emulator, external device deployment | Technically Limited | No verified managed device bridge or virtualized phone workflow. |
| Git commit, branches, merge, history, diff | Partially Supported | git-core and terminal. Verify credentials separately. |
| Tablet docking, resizable panels, mouse, Bluetooth keyboard, gestures, multi-window | Partially Supported | Existing alternate layouts and shortcuts. No complete desktop docking system. |
| Firebase, Maps, remote REST, push notifications | Requires External Service | Separate test credentials, emulator services or network required. |
