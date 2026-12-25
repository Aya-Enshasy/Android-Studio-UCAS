# Android Studio UCAS • 26.49 source audit

The working tree is educational/CodeOnTheGo-26.49. Its sibling CodeOnTheGo-26.49 is a reference snapshot, not an authenticated upstream Git revision. No Git repository was available. The pre-edit recovery archive outside this workspace is ucas-restore-1224.tar (97,417 entries, SHA-256 00E8F98E47AB2D7FFD21CD528221246A68934761FCD160BFFB549AAF2B435111). Restore with tar -xf into an empty directory. Keep private since the snapshot includes local configuration.

## Scope and prior work

A recursive inventory including dot directories found 171,818 files across the lab. See audit/changes.json for candidate educational additions or differences against the reference. The scan excludes most output trees and is not a bidirectional Git diff. The previous report predates a working APK. The educational snapshot already had a 1,313,069,873-byte V8 debug APK, integrated assets, changes in analytics, plugin management, split installation and first-run provisioning. Existing CGP packages and corresponding source archives are retained. See audit/verified-addons.txt. The separate addons-main checkout contains many additional plugins, not all installed.

## Architecture

* app coordinates onboarding, recent projects (Room), editor actions, Android package installation and add-ons. Application ID com.itsaky.androidide is coupled to the shell, document provider, private paths and tools. Kept unchanged.
* editor, editor-api, editor-treesitter and lsp implement the Sora editor, parsing, diagnostics and language services. Capability varies by language. XML inflater and uidesigner coexist with the bundled Layout Editor plugin. The plugin checks layout file context and sync failures before opening. Compose Preview has a separate plugin and is not the Run action.
* templates-impl reads CGT recipes. See audit/templates.txt for packaged descriptors. Git support uses git-core. Termux, quickbuild, tooling API, gradle-plugin, logsender and profiler are separate build and runtime boundaries.
* Host build uses wrapper 8.14.4, AGP 8.8.2, Kotlin 2.3.0, KSP 2.3.6, compile SDK 36 and JBR 21.0.9. AGP warns about SDK 36. Device Gradle distribution in assets is 9.6.1. Do not substitute host versions for bundled versions.
* SplitAssetsInstaller opens assets/ucas-tools inside the installed APK or uses the existing external archive fallback. The local Maven archive, bootstrap, Gradle API, documentation database, SDK, plugin artifacts and templates are separate inputs. A cached assets ZIP can predate its source inputs. Regenerate deliberately after tool changes.

Inspection is structural and targeted. Individual files, libraries and every upstream behavior have not all been manually reviewed. No original tools, caches or license files were removed.

## Recent changes to build inputs

The V8 integrated payload now reads the nine current source inputs and a disjoint legacy Maven supplement. See OFFLINE_DEPENDENCIES.md for details. The offline debug build checks for local assets before remote checksum requests. Run ./Verify-UcasToolchain.ps1 before building. Debug installs keep their current data and are not forced through reprovisioning. The previous generated ZIP remains in the private backup.
