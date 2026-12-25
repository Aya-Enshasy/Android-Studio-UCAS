# Android Studio UCAS • acceptance checklist

- [x] Private rollback archive and hash recorded before editing
- [x] Inventory of large files, duplicate groups, Maven metadata and template manifests
- [x] Compare CGP and source tarball hashes with existing receipts
- [x] Run archive round-trip, Unicode, common secrets exclusion and path traversal harness
- [ ] Check English shell, Arabic text input, dark/light contrast, adaptive masks, About attribution
- [ ] Test setup with all permissions, low storage, retry, rotation and two cold launches
- [ ] Check recent-project pinning, forget, rename and reopen without deleting source
- [ ] Verify ZIP provider export, clean desktop import, Gradle sync, edit, re-export and phone import
- [ ] Generate all packaged templates and run on ARM64
- [ ] Verify Java/Kotlin/XML diagnostics, navigation, formatting, keyboard and tab recovery
- [ ] Check XML Split with the Calculator layout. Edit text, rotate split, insert a Button inside the root, apply, undo and reopen. Check invalid XML and unsupported custom views.
- [ ] Verify Layout Editor palette, constraints, drag/drop, component tree and XML round-trip
- [ ] Verify Compose Preview separately from Run with navigation and state
- [ ] Run labs in airplane mode and on desktop. See TEST_RESULTS.md for host results.
- [ ] Test Firebase only on authorized local emulators
- [ ] Check Logcat, signed artifacts, JDWP, profilers and real-device deployment
- [ ] Validate at least one low-memory phone, one tablet and Samsung, Xiaomi, Redmi, Oppo and Realme devices
- [ ] Review source ZIP and APK, signing identity, license terms and notices before public distribution

Detailed scope and gaps are tracked in ANDROID_STUDIO_PARITY.md. Unsupported or untested features are not release gates marked as passed.
