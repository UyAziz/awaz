# تېخنىكىلىق ئۆلچەم ھۆججىتى (Technical Specification) — UyghurAI دەرىس (v1.0.0)

## 1. سىستېما قۇرۇلمىسى (Clean MVVM Architecture)
ئەپ **Kotlin + Jetpack Compose + Material 3** ئاساسىدا قۇرۇلغان بولۇپ، تۆۋەندىكى قاتلاملارغا بۆلۈنگەن:

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Edge-to-edge، RTL، تېما ۋە باش يولباشچى
├── audio/
│   ├── AudioRecordingService.kt     # Android Foreground Service (foregroundServiceType="microphone")
│   ├── AudioRecorderEngine.kt       # MediaRecorder + جانلىق ئاۋاز دولقۇنى (Amplitude Flow) + SpeechRecognizer
│   └── AudioPlayerController.kt     # يەرلىك MediaPlayer ئاۋاز قويغۇچ
├── data/
│   ├── local/
│   │   ├── LectureEntity.kt         # Room ساندان جەدۋىلى
│   │   ├── LectureDao.kt            # Flow ئاساسىدىكى CRUD + تولۇق تېكىست ئىزدەش
│   │   ├── LectureDatabase.kt       # يەرلىك SQLite RoomDatabase
│   │   └── PreferencesStore.kt      # Jetpack DataStore (تېما، ھالەت، شىفىرلانغان ئاچقۇچ)
│   └── repository/
│       └── LectureRepository.kt     # ساندان ۋە ھۆججەت مەشغۇلاتلىرىنىڭ بىر تۇتاش ئېغىزى
├── domain/
│   ├── OfflineSummarizer.kt         # %100 تورسىز ئۇيغۇرچە/كۆپ تىللىق خۇلاسىلەش، مۇھىم نۇقتا ۋە ئاتالغۇ ماتورى
│   ├── MarkdownExporter.kt          # Markdown (.md)، Text (.txt) ۋە JSON زاپاس چىقىرىش/كىرگۈزۈش
│   └── Models.kt                    # UI ۋە كەسىپ مودېللىرى (AppThemeMode, AiEngineMode, RecordingState)
├── network/
│   └── UserApiService.kt            # ئىختىيارىي ئىشلەتكۈچى API (پەقەت api.openai.com ۋە generativelanguage.googleapis.com رۇخسەت قىلىنىدۇ)
├── security/
│   └── LocalCryptoManager.kt        # Android Keystore AES-256-GCM يەرلىك شىفىرلاش ۋە تور ئادرېس ئاق تىزىملىكى
├── logging/
│   └── LocalSecureLogger.kt         # يەرلىك filesDir/logs/app.log قۇرۇلمىلىق خاتىرىلەش (شەخسىي سۆز سۈزگۈچلۈك)
└── ui/
    ├── theme/                       # كۈندۈز (دېفالت) ۋە كېچە تېمىسى، يەرلىك Noto Arabic فونتى
    ├── components/                  # GlassmorphicCard، AudioWaveformCanvas، UyghurOrnamentHeader، JustifiedUyghurText
    ├── screens/
    │   ├── RecordScreen.kt          # نەخ مەيدان ئۈنگە ئېلىش، دولقۇن، ۋاقىت ۋە جانلىق خاتىرە
    │   ├── ArchiveScreen.kt         # دەرىس ئارخىپى، ئىزدەش، تېما سۈزگۈچ، زاپاسلاش
    │   ├── LectureDetailScreen.kt   # خۇلاسە، مۇھىم نۇقتىلار، ئاتالغۇلار، ئاۋاز قويغۇچ ۋە Export
    │   └── SettingsScreen.kt        # تېما، تورسىز/شەخسىي API، زاپاسلاش/پاكىز ئۆچۈرۈش، «ھەققىدە» ۋە قۇتادغۇبىلىك
    └── viewmodel/
        └── MainViewModel.kt         # بارلىق StateFlow باشقۇرۇش
```

## 2. سانلىق مەلۇمات ئېقىمى (Data Flow)
1. ئىشلەتكۈچى «ئۈنگە ئېلىش» كۇنۇپكىسىنى باسىدۇ ← `RECORD_AUDIO` ئىجازىتى تەكشۈرۈلىدۇ.
2. `AudioRecordingService` قوزغىلىدۇ، `MediaRecorder` ئاۋازنى يەرلىك `filesDir/recordings/lecture_<ts>.m4a` غا يازىدۇ؛ ھەر 80ms دا `maxAmplitude` ئېلىنىپ `WaveformCanvas` غا `StateFlow` ئارقىلىق يەتكۈزۈلىدۇ.
3. دەرىس ئاخىرلاشقاندا:
   - **تورسىز ھالەتتە (سۈكۈتتىكى):** `OfflineSummarizer` تېكىستنى ئانالىز قىلىپ، خۇلاسە، مۇھىم نۇقتىلار ۋە ئاچقۇچلۇق ئاتالغۇلارنى چىقىرىدۇ؛ ھېچقانداق تور چاقىرىقى بولمايدۇ.
   - **ئىختىيارىي API ھالىتىدە:** ئىشلەتكۈچى ئۆزى كىرگۈزگەن ۋە `LocalCryptoManager` بىلەن شىفىرلانغان ئاچقۇچ ئېچىلىپ، پەقەت `api.openai.com` ياكى `generativelanguage.googleapis.com` غا HTTPS ئارقىلىق ئۇلىنىدۇ.
4. نەتىجە `LectureDatabase` (Room SQLite) غا ساقلىنىدۇ ۋە ئارخىپتا دەرھال كۆرۈنىدۇ.

## 3. تەھدىت مودېلى ۋە بىخەتەرلىك قاتلىمى (Threat Model)
| تەھدىت | قوغداش تەدبىرى |
|---|---|
| شەخسىي دەرىسنىڭ سىرتقا ئېقىپ كېتىشى | %100 تورسىز سۈكۈتتىكى ھالەت؛ نۆل Analytics/Telemetry؛ بارلىق ھۆججەتلەر يەرلىك `filesDir` دا. |
| خىتاي مۇلازىمەتلىرىگە ئۇلىنىش خەۋپى | `LocalCryptoManager.isAllowedHost()` قاتتىق ئاق تىزىملىك (Allowlist)؛ ستاتىك تېستتا بارلىق چەكلەنگەن شىركەتلەر تەكشۈرۈلىدۇ. |
| API ئاچقۇچىنىڭ ئاشكارىلىنىشى | Android Keystore AES-256-GCM شىفىرلاش؛ خاتىرە (`LocalSecureLogger`) دىكى ئاچقۇچلار ئاپتوماتىك `[REDACTED]` قىلىنىدۇ؛ كودتا قاتتىق ئاچقۇچ يوق. |
| SQL Injection / Path Traversal | Room پارامېتىرلاشتۇرۇلغان سوئاللار؛ ھۆججەت ئىسمى پەقەت `UUID` ۋە ۋاقىت تامغىسى بىلەن چەكلىنىدۇ. |
| خاتالىق سەۋەبىدىن ئۆچۈپ قېلىش | بارلىق IO، ئاۋاز ۋە تور مەشغۇلاتلىرى `runCatching` بىلەن ئورالغان، ئۇيغۇرچە چۈشىنىشلىك ئۇچۇر كۆرسىتىلىدۇ. |
