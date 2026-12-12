# سۈپەت تەكشۈرۈش ۋە تېست دوكلاتى (Test Report) — UyghurAI دەرىس (v1.1.2)

- **چېسلا:** 2026-12-04
- **تۈر نەشرى:** `v1.1.2` (`applicationId = com.aistudio.uyghuraideris.qzxkmp`)
- **ئىجرا قىلىنغان بۇيرۇقلار:** `compile_applet` ۋە `gradle :app:testDebugUnitTest --rerun-tasks`

---

## 1. ئومۇمىي خۇلاسە
| كۆرسەتكۈچ | قىممەت |
|---|---|
| **ئومۇمىي ئاپتوماتىك تېست سانى** | **17 دانە** (8 يۇنىت/ئۈنۈمدارلىق/ئۇسلۇب/UI + 4 بىخەتەرلىك/ستاتىك سىكانىر + 1 ساندان ئىنتېگراتسىيە + 3 يەرلىكلەشتۈرۈش/بايلىق/SDD + 1 ئاساسىي يۇنىت) |
| **ئۆتكەن (PASS)** | **17 / 17 (%100)** |
| **مەغلۇپ بولغان (FAIL)** | **0** |
| **APK قۇراشتۇرۇش ھالىتى** | **SUCCESS** (`app-debug.apk`, چوڭلۇقى: `21 MB`) |
| **APK SHA-256 تەكشۈرۈش قىممىتى** | `2888d81e46c0c360309cdab22dc6628ac5ad84abe2e9d4368bf370a536db554e` |

---

## 2. تېست تۈرى بويىچە تەپسىلىي نەتىجە جەدۋىلى
| تېست ID | تېست تۈرى | سىناق كلاسى | نەتىجە |
|---|---|---|---|
| `TC-UNIT-01` | Unit (ئۇيغۇرچە خۇلاسىلەش) | `OfflineSummarizerTest` | **PASS** |
| `TC-UNIT-02` | Unit / Reliability (بوش تېكىست) | `OfflineSummarizerTest` | **PASS** |
| `TC-UNIT-03` | Unit (Markdown / Text Export) | `OfflineSummarizerTest` | **PASS** |
| `TC-UNIT-04` | Unit / Data Sovereignty (JSON زاپاس) | `OfflineSummarizerTest` | **PASS** |
| `TC-UNIT-05` | Unit (باش تاختا KPI، گرافىك ۋە ئىزچىللىق) | `DashboardMetricsAndStylesTest` | **PASS** |
| `TC-UNIT-06` | Unit / Theme (6 خىل ئۇسلۇب ۋە كۈندۈز دېفالت) | `DashboardMetricsAndStylesTest` | **PASS** |
| `TC-UI-07` | UI Layout & Brand Guard (ئادەم سۈرىتى يوقىتىلغان + «ئاڭلا» 3D لوگوسى + تەڭشەك گالېرېيەسى) | `DashboardMetricsAndStylesTest` | **PASS** |
| `TC-PERF-01` | Performance (< 250ms) | `OfflineSummarizerTest` | **PASS** |
| `TC-INT-01` | Integration (CRUD + Wipe + Import) | `LectureRepositoryIntegrationTest` | **PASS** |
| `TC-SEC-01` | Security (Zero Chinese APIs/Models) | `SecurityComplianceAuditTest` | **PASS** |
| `TC-SEC-02` | Security (Zero Telemetry / Analytics) | `SecurityComplianceAuditTest` | **PASS** |
| `TC-SEC-03` | Security (Least Privilege Manifest) | `SecurityComplianceAuditTest` | **PASS** |
| `TC-SEC-04` | Security (Allowlist, AES & Log Redaction) | `SecurityComplianceAuditTest` | **PASS** |
| `TC-LOC-01` | Localization (Uyghur Strings & Wisdom) | `ExampleRobolectricTest` | **PASS** |
| `TC-LOC-02` | Localization & Assets (Local TTF & PNG Icons) | `ExampleRobolectricTest` | **PASS** |
| `TC-E2E-01` | E2E / Defaults (Light Default, Offline Default, SDD) | `ExampleRobolectricTest` | **PASS** |
| `TC-SYS-01` | System Build (Full Android APK) | `compile_applet` | **PASS** |

---

## 3. بىخەتەرلىك ۋە SBOM تەكشۈرۈش ئىسپاتى
1. **خىتاي API / SDK / AI مودېللىرى:** `SecurityComplianceAuditTest` (`TC-SEC-01`) بارلىق Kotlin مەنبە ھۆججەتلىرى ۋە `app/build.gradle.kts` نى سىكانىرلاپ، خىتاي شىركەتلىرى ۋە AI مودېللىرىنىڭ **نۆل** ئىكەنلىكىنى ئىسپاتلىدى.
2. **نۆل ئىز قوغلاش (Zero Telemetry):** `TC-SEC-02` بويىچە Analytics / Telemetry / Crashlytics كۇتۇپخانىلىرىنىڭ ھەممىسى نۆل.
3. **ئەڭ ئاز ئىجازەت (Least Privilege):** `TC-SEC-03` بويىچە GPS، كامېرا، ئالاقىداشلار ۋە تاشقى ساقلىغۇچ ئىجازەتلىرى **نۆل**؛ `usesCleartextTraffic="false"` ئاكتىپ.
4. **تور ئاق تىزىملىكى ۋە شىفىرلاش:** پەقەت `https://api.openai.com` ۋە `https://generativelanguage.googleapis.com` غىلا رۇخسەت قىلىنىدۇ؛ يەرلىك خاتىرىدىكى شەخسىي ئاچقۇچلار `[REDACTED]` قىلىنىدۇ.

---

## 4. ئۈنۈمدارلىق كۆرسەتكۈچلىرى
- **چوڭ دەرىس تېكىستىنى تورسىز خۇلاسىلەش (~22,000 ھەرپ):** `< 250ms` ئىچىدە مۇۋەپپەقىيەتلىك تاماملاندى (`TC-PERF-01`).
- **بارلىق تېستلەرنى پاكىز قايتا ئىجرا قىلىش (`--rerun-tasks`):** `18 سېكۇنت` (نۆل تور چاقىرىقى بىلەن).
- **ئاخىرقى APK چوڭلۇقى:** `21 MB`.
