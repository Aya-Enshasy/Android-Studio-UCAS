# Storage analysis • Android Studio UCAS

Initial lab inventory counted 171,818 files. Sizes are logical bytes, including generated content. MiB = 2^20 bytes, GiB = 2^30 bytes. The separate private restoration TAR and global SDK/cache are outside this total.

| Area | Bytes | MiB | GiB |
|---|---:|---:|---:|
| Workspace, initial scan | 16,776,699,334 | 15,999.51 | 15.625 |
| Educational tree, initial scan | 12,090,293,778 | 11,530.20 | 11.260 |
| root | 51,521,656 | 49.13 | 0.048 |
| addons-main | 94,662,834 | 90.28 | 0.088 |
| CodeOnTheGo-26.49 source | 133,239,248 | 127.07 | 0.124 |
| CodeOnTheGo-26.49 .gradle | 61,644,144 | 58.79 | 0.057 |
| CodeOnTheGo-26.49 build | 1,897,810,531 | 1,809.89 | 1.767 |
| CodeOnTheGo-26.49 apk | 234,936,046 | 224.05 | 0.219 |
| CodeOnTheGo-26.49 assets | 1,556,475,669 | 1,484.37 | 1.450 |
| CodeOnTheGo-26.49 .kotlin | 4,226 | 0.00 | 0.000 |
| CodeOnTheGo-26.49 .cxx | 3,656,672 | 3.49 | 0.003 |
| educational source | 158,022,070 | 150.70 | 0.147 |
| educational .gradle | 63,429,779 | 60.49 | 0.059 |
| educational build | 8,709,477,039 | 8,306.00 | 8.111 |
| educational apk | 1,348,663,657 | 1,286.19 | 1.256 |
| educational assets | 1,806,869,131 | 1,723.16 | 1.683 |
| educational .cxx | 3,832,102 | 3.65 | 0.004 |
| gradle-8.14.4 | 460,921,895 | 439.57 | 0.429 |
| gradle-cache | 191,100,166 | 182.25 | 0.178 |
| validation | 175,564 | 0.17 | 0.000 |
| validation-addon-fetch | 256,905 | 0.25 | 0.000 |

The source bucket includes documentation, IDE configuration, prebuilt libraries and corresponding add-on sources. The assets bucket includes generated assets. All APK outputs include test APKs. See audit/large.json and audit/duplicates.json for detailed paths.

## Largest inputs and generated files

| Path | Bytes | MiB | GiB |
|---|---:|---:|---:|
| /educational/CodeOnTheGo-26.49/app/build/outputs/apk/v8/debug/CodeOnTheGo-v8-debug-1220-2234.apk | 1,313,069,873 | 1,252.24 | 1.223 |
| /educational/CodeOnTheGo-26.49/app/build/intermediates/apk_for_local_test/v8DebugUnitTest/packageV8DebugUnitTestForUnitTest/apk-for-local-test.ap_ | 1,136,673,347 | 1,084.02 | 1.059 |
| /educational/CodeOnTheGo-26.49/app/build/outputs/assets/assets-arm64-v8a.zip | 1,070,617,627 | 1,021.02 | 0.997 |
| /educational/CodeOnTheGo-26.49/assets/localMvnRepository.zip | 477,987,863 | 455.84 | 0.445 |
| /educational/CodeOnTheGo-26.49/assets/bootstrap-arm64-v8a.zip | 369,925,154 | 352.79 | 0.345 |
| /educational/CodeOnTheGo-26.49/app/build/intermediates/assets/v8Debug/mergeV8DebugAssets/ucas-tools/bootstrap.zip | 369,902,413 | 352.77 | 0.344 |
| /educational/CodeOnTheGo-26.49/app/build/intermediates/assets/v8Debug/injectSentryDebugMetaPropertiesIntoAssetsV8Debug/ucas-tools/bootstrap.zip | 369,902,413 | 352.77 | 0.344 |
| /educational/CodeOnTheGo-26.49/app/build/generated/ucas-integrated-assets/ucas-tools/bootstrap.zip | 369,902,413 | 352.77 | 0.344 |
| /CodeOnTheGo-26.49/assets/bootstrap-arm64-v8a.zip | 369,902,413 | 352.77 | 0.344 |
| /educational/CodeOnTheGo-26.49/app/build/intermediates/compressed_assets/v8Debug/compressV8DebugAssets/out/assets/ucas-tools/bootstrap.zip.jar | 364,222,700 | 347.35 | 0.339 |
| /educational/CodeOnTheGo-26.49/assets/bootstrap-armeabi-v7a.zip | 340,902,148 | 325.11 | 0.317 |
| /CodeOnTheGo-26.49/assets/bootstrap-armeabi-v7a.zip | 340,888,988 | 325.10 | 0.317 |
| /educational/CodeOnTheGo-26.49/app/build/intermediates/assets/v8Debug/mergeV8DebugAssets/ucas-tools/localMvnRepository.zip | 272,642,416 | 260.01 | 0.254 |
| /educational/CodeOnTheGo-26.49/app/build/intermediates/assets/v8Debug/injectSentryDebugMetaPropertiesIntoAssetsV8Debug/ucas-tools/localMvnRepository.zip | 272,642,416 | 260.01 | 0.254 |
| /educational/CodeOnTheGo-26.49/app/build/generated/ucas-integrated-assets/ucas-tools/localMvnRepository.zip | 272,642,416 | 260.01 | 0.254 |
| /CodeOnTheGo-26.49/assets/localMvnRepository.zip | 272,642,416 | 260.01 | 0.254 |

## Installed build tools outside the lab

| Area | Bytes | MiB | GiB |
|---|---:|---:|---:|
| Android SDK | 9,978,601,637 | 9,516.34 | 9.293 |
| JBR | 96,372,709 | 91.91 | 0.090 |
| Global Gradle | 19,418,792,865 | 18,519.20 | 18.085 |
| Maven | 0 | 0.00 | 0.000 |

## Bundled installation inputs

| Input | Bytes | MiB | GiB |
|---|---:|---:|---:|
| android-sdk-arm64-v8a.zip | 80,587,460 | 76.85 | 0.075 |
| android-sdk-armeabi-v7a.zip | 80,006,745 | 76.30 | 0.075 |
| bootstrap-arm64-v8a.zip | 369,925,154 | 352.79 | 0.345 |
| bootstrap-armeabi-v7a.zip | 340,902,148 | 325.11 | 0.317 |
| core.cgt | 4,548,987 | 4.34 | 0.004 |
| documentation.db | 224,296,960 | 213.91 | 0.209 |
| gradle-9.6.1-bin.zip | 134,545,281 | 128.31 | 0.125 |
| gradle-api-9.6.1.jar.zip | 46,900,175 | 44.73 | 0.044 |
| localMvnRepository.zip | 477,987,863 | 455.84 | 0.445 |
| plugin-api.jar | 446,837 | 0.43 | 0.000 |
| plugin-artifacts.zip | 439,844 | 0.42 | 0.000 |
| plugin-maven-repo.zip | 1,010,185 | 0.96 | 0.001 |
| apk-analyzer.cgp | 4,544,827 | 4.33 | 0.004 |
| jetpack-compose-preview.cgp | 30,201,839 | 28.80 | 0.028 |
| jvm-tools.cgp | 1,090,157 | 1.04 | 0.001 |
| layout-editor.cgp | 9,141,762 | 8.72 | 0.009 |

## Scope of reduction

SHA-256 matched 25 duplicate groups among files at least 10 MiB. Counting one per group would avoid 4,978.94 MiB of logical copies across the workspace. These are mainly generated outputs or separate reference inputs. This is not achieved disk savings. No source, SDK, Maven or Gradle caches were purged.

The clean source distribution excludes generated build trees and private configuration, including hidden caches, while retaining both ABI inputs, Gradle wrapper and packaged add-ons. It is not an installed-size comparison. The original reference tree and historical APK remain distinct from the new deliverable.

| Deliverable | Bytes | MiB | GiB |
|---|---:|---:|---:|
| Previous V8 APK | 1,313,069,873 | 1,252.24 | 1.223 |

No measured Android installed footprint, post-provisioning size or NDK installation size is inferred from ZIP metadata. Measure app data and shared project storage before and after setup on a fresh ARM64 device.
