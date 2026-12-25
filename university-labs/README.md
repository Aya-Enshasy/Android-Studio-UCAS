# University Android labs

Open any one folder as a standalone project. Each has its own Gradle 8.14.4 wrapper, AGP 8.8.2, min SDK 26 and compile/target SDK 36. Use JDK 21 and an SDK with platform 36. Run ./gradlew :app:assembleDebug from the selected folder. Add --offline to check local availability. Host caches differ from the on-phone Maven repository. A build alone does not test the following flows.

| Folder | Exercise | Manual acceptance |
|---|---|---|
| Calculator | Java and XML | Enter -3 and 2. Verify -1, -5, -6, -1.5 and a zero-divisor warning. |
| Intents | Kotlin, two activities, XML | Send Arabic text, check exact display and go Back. |
| Students | SQLite | Add a name, select it to update, restart and delete. |
| RoomRoster | Room, DAO, LiveData, ViewModel | Test the same CRUD flow and rotate. |
| Catalog | Retrofit, Gson, RecyclerView | Load JSONPlaceholder posts over HTTPS. Retry by reopening offline. |
| ComposeNav | Compose, Material 3, Navigation | Run Home to Details to Back. Check Home preview independently. |
| Cloud | Firebase Authentication and Firestore | Debug-only exercise. Set local demo project, app ID and emulator key values in res/values/test.xml. Use a demo- project and local Emulator Suite on the host (Auth 9099, Firestore 8080). Do not supply production credentials. |
| Store | ViewModel, SQLite, Retrofit, Glide | Register or sign in to a local test account, search DummyJSON products, open a product, toggle cart and favorites and check persistence. Local passwords use separate random salts and PBKDF2. This is not a production account system. Requires network to reload products. |

The labs are teaching examples. Do not enter personal data. Cloud and remote APIs have not been authorized for live writes. No deployed backend or signing identity is included.
