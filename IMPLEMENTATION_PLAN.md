# Android Studio UCAS • implementation stages

1. Preserve educational snapshot, inventory generated output and compare source with the reference.
2. Apply identity and theme resources. Compile the V8 Kotlin target and inspect resource linking.
3. Bind setup to actual installer progress, add recent-project controls and project ZIP transfer. Run archive safety checks and assemble V8 debug.
4. Exercise the eight independent projects in university-labs. For each project record dependency resolution, compilation, installation and observed behavior separately.
5. Gate further changes to XML, Compose, Gradle and debuggers on an ARM64 smoke test. Compare opening, editing, rotating, saving and reopening a layout. Verify Arabic strings and RTL projects independently from English IDE chrome.
6. Before distribution, validate the APK against the manifest, signing certificate, asset receipts and source archive. Retest after a clean installation and an upgrade using matching signing keys. Review licensing and naming permissions before public distribution.

## Building on Windows

Install Android SDK 36 and JDK 21. In PowerShell from the source root run the following with Android Studio installed in its default location. Use a short extraction path on Windows. First build requires network access for missing host dependencies. The offline switch strictly checks the local cache for Gradle dependencies.

~~~powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat :app:compileV8DebugKotlin --offline --max-workers=3
.\gradlew.bat :app:assembleV8Debug --offline --max-workers=3
.\gradlew.bat -p university-labs/Calculator :app:assembleDebug --offline
~~~

Look in app/build/outputs/apk/v8/debug. Install on a compatible ARM64 test device through Android Package Installer or adb install -r with the APK path. Back up projects first. If Android rejects a signature mismatch, use the original signer and do not uninstall to force an update. For new versions increment the build version, retain the signer and ID, check tool archives and re-run the test matrix. A debug build is for testing only.

## Verification and transfer

Run ./Verify-UcasToolchain.ps1 before building from the supplied source. Resolve differences against the archived baseline before choosing to update any input. Do not regenerate checksums as a way to ignore unexpected differences.

For desktop transfer, save files, choose Open / Recent Projects, open the project menu, then Export Project ZIP. Extract to a new folder on desktop, inspect Gradle scripts, and open the directory containing settings.gradle or settings.gradle.kts. Configure the desktop SDK and local credentials outside version control. In the opposite direction zip a single Gradle root, choose Open ZIP Project and select the trusted archive. Check tool versions before sync. These steps require device validation.
