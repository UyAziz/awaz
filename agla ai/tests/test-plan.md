# تېست ئىستراتېگىيەسى ئانالىزى (Test Strategy Plan) — UyghurAI دەرىس (v1.0.0)

تۆۋەندە UyghurAI سۈپەت ئۆلچىمىدىكى 11 خىل تېست تۈرىنىڭ «UyghurAI دەرىس» Android ئەپىگە نىسبەتەن زۆرۈرلۈك ئانالىزى بېرىلدى:

| # | تېست تۈرى | قارار | سەۋەبى ۋە ئىجرا ئۇسۇلى |
|---|---|---|---|
| 1 | **يۇنىت تېست (Unit Testing)** | **زۆرۈر (Required)** | `OfflineSummarizer`، `MarkdownExporter`، `LocalCryptoManager` ۋە `LocalSecureLogger` نىڭ مۇستەقىل لوگىكىسىنى دەلىللەش (`OfflineSummarizerTest.kt`). |
| 2 | **ئىنتېگراتسىيە تېستى (Integration Testing)** | **زۆرۈر (Required)** | Room SQLite ساندىنى، `LectureDao`، `LectureRepository` ۋە JSON زاپاسلاش/ئەسلىگە كەلتۈرۈش بىرىكمىسىنى تەكشۈرۈش (`LectureRepositoryIntegrationTest.kt`). |
| 3 | **ئىشلىتىشچانلىق تېستى (Usability Testing)** | **زۆرۈر (Required)** | Compose UI دىكى 48dp+ بېسىش رايونى، `contentDescription`، كۇنۇپكا/بەت ئالماشتۇرۇش ۋە قايتىش (BackHandler) راۋانلىقىنى Robolectric UI تېستىدا تەكشۈرۈش. |
| 4 | **بىخەتەرلىك تېستى (Security Testing & SBOM)** | **زۆرۈر (Required)** | قىزىل سىزىق: پۈتۈن كود ۋە `build.gradle.kts` / `AndroidManifest.xml` نى ستاتىك سىكانىرلاپ، خىتاي API/مودېل، Analytics/Telemetry، قاتتىق ئاچقۇچ ۋە ئارتۇقچە ئىجازەت (GPS/Camera/Contacts) نىڭ نۆل ئىكەنلىكىنى ئىسپاتلاش (`SecurityComplianceAuditTest.kt`). |
| 5 | **ئۈنۈمدارلىق تېستى (Performance Testing)** | **زۆرۈر (Required)** | چوڭ دەرىس تېكىستىنى (10,000+ ھەرپ) تورسىز خۇلاسىلەش ۋاقتى (< 250ms) ۋە ئىچكى ساقلىغۇچ ئىشلىتىشىنى يۇنىت تېستتا ئۆلچەش. |
| 6 | **قوبۇل قىلىش تېستى (UAT)** | **زۆرۈر (Required)** | ئىشلەتكۈچىنىڭ يادرولۇق سېنارىيەلىرى (دەرىس خاتىرىلەش → خۇلاسە كۆرۈش → ئارخىپتا ئىزدەش → Markdown چىقىرىش → كۈندۈز/كېچە تېما ئالماشتۇرۇش) تەكشۈرۈش تىزىملىكى ۋە Robolectric CUJ تېستى. |
| 7 | **سىستېما تېستى (System Testing)** | **زۆرۈر (Required)** | پۈتۈن APK قۇراشتۇرۇش (`compile_applet` / `assembleDebug`)، Manifest مۇلازىمەت ئېلانى ۋە بايلىق توغرىلىقىنى دەلىللەش. |
| 8 | **چېكىنىش تېستى (Regression Testing)** | **زۆرۈر (Required)** | بارلىق ئاپتوماتىك JVM/Robolectric تېستلىرى (`gradle :app:testDebugUnitTest`) ھەر قېتىملىق ئۆزگىرىشتىن كېيىن قايتا ئىجرا قىلىنىدۇ. |
| 9 | **باشتىن-ئاخىر تېست (E2E Testing)** | **زۆرۈر (Required)** | Compose + Robolectric ئارقىلىق ئەپ قوزغىلىشتىن باشلاپ تېكىست كىرگۈزۈپ خۇلاسىلەش، تەپسىلات كۆرۈش، تەڭشەك ئالماشتۇرۇشقىچە بولغان تولۇق ئېقىمنى ئىجرا قىلىش (`UyghurDerisE2ERobolectricTest.kt`). |
| 10 | **ئىشەنچلىكلىك تېستى (Reliability Testing)** | **زۆرۈر (Required)** | بوش ئاۋاز/تېكىست، بۇزۇلغان JSON زاپاس، تورسىز ھالەت ۋە پاكىز ئۆچۈرۈش ئەھۋاللىرىدا ئەپنىڭ ئۆچۈپ قالماسلىقىنى (Zero-Crash) تەكشۈرۈش. |
| 11 | **يەرلىكلەشتۈرۈش تېستى (Localization Testing)** | **زۆرۈر (Required)** | `strings.xml` دىكى ئۇيغۇرچە تېكىستلەر، `supportsRtl="true"`، يەرلىك قاچىلانغان ئۇيغۇرچە فونت بايلىقلىرى ۋە «قۇتادغۇبىلىك» ھېكمىتىنى دەلىللەش (`ExampleRobolectricTest.kt`). |
