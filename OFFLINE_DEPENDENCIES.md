# Android Studio UCAS • offline dependencies

The APK build for V8 debug includes local tools via prepareUcasTools. The installer works from packaged entries. Progress represents the compressed or declared sizes of completed entries, not network traffic or an estimate of elapsed time. No network pause or resume is presented for extracting local assets. The update repository and a first host build may require connectivity.

* audit/maven.txt lists 547 POM paths inside assets/localMvnRepository.zip. Presence does not establish transitive resolution or mobile compatibility.
* audit/verified-addons.txt records SHA-256 comparisons against the existing receipt for CGP packages and source archives. This checks local consistency, not publisher identity.
* Local candidates include Java, Kotlin, XML, templates, terminal, SQLite and cached project dependencies. Validate after provisioning with airplane mode, a fresh project and a second build. A successful Windows offline build does not verify a phone build.
* Git remote operations, uncached artifacts, external APIs and hosted Firebase normally require network access. The Cloud lab targets local emulators only. No real keys are provided.
* Proposed essential set includes the architecture-specific bootstrap, SDK, Gradle, compiler, template and dependency closure. Full set adds documentation and all current add-ons. Extra plugins may be optional only after license and API checks. The current build retains all bundled tools.

For offline updates keep matching Maven, SDK, Gradle, bootstrap and plugin inputs together. Check the catalog, corresponding sources and hashes. Test switches of Gradle, Kotlin, AGP, KSP, D8/R8 and AAPT2 in a disposable project before rolling them out.

## Reference input verification

Run ./Verify-UcasToolchain.ps1 from PowerShell before assembling this edition. It checks SHA-256 values for the 15 files listed in audit/toolchain.sha256 and reports missing or changed inputs. This records a working-tree baseline. It cannot prove a new combination compatible or authenticate a publisher. For deliberate updates, verify upstream provenance, regenerate the pinned input list only after review and compare a clean build and device tests with the current version.

The old generated tools payload contained a 272,642,416-byte local Maven archive. The newer source archive is 477,987,863 bytes. The prior prepareUcasTools selected an existing ZIP even after the source changed. The revised V8 path uses the source files directly. There were 169 older regular files absent from the newer archive and no CRC disagreements on common entries. The compatibility overlay in ucas-third-party/legacy-maven.zip contains just those files. Their paths are in audit/legacy-maven.txt. The snapshot SHA-256 is e145ad1286a4beb500ae141a53db16b20070d610bf767b03769ce38b67542197. Every file was compared with the previous ZIP by content. App upgrades with existing provisioned tools are not automatically migrated.
