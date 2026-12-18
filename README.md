# SK Messages

An Android 15–inspired SMS messaging app with full Messages settings & menus (excluding Help & feedback), centered on a silent **Spam & blocked** quarantine folder and a guided custom rule engine for number patterns, digit series, country codes, keywords, and links.

---

## Direct APK Download

Install **SK Messages** directly on any Android 7.0+ (API 24+) device:

- **Direct APK Download:** **[Download SK-Messages.apk](./releases/SK-Messages.apk?raw=true)**
- **Automated CI Releases:** Check the **Releases** tab of this repository for the latest workflow-built APK (`SK-Messages.apk`).

### How to Install on Android
1. Tap **[Download SK-Messages.apk](./releases/SK-Messages.apk?raw=true)** on your Android phone (or transfer it via USB to your phone's **Downloads** folder).
2. Open your phone's **Files** app and tap `SK-Messages.apk`.
3. If prompted, allow **Install unknown apps** for your browser or file manager, then tap **Install**.
4. Open your **App Drawer** and look under **S** for **SK Messages** (navy icon with the golden Lion & Sun crest).
5. *(Optional)* Open **SK Messages** and tap **Set as default** (or **Settings → Apps → Default apps → SMS app**) to handle real carrier SMS/MMS.

---

## Key Features

### Guided Spam & Blocked Engine
- **Custom Number Pattern Rules**: Author rules using a guided form (no raw regex required) for:
  - **Country Code** (searchable dial-code picker, e.g. `+44`, `+98`, `+91`, matching `+` and `00` international formats)
  - **Prefix (Starts With)** & **Suffix (Ends With)** with guided `*` (any digits) and `?` (single digit) wildcards
  - **Series / Contains** (digit sequences appearing anywhere in a number)
  - **Number Series Range** (contiguous blocks like `+1555 [0100–0199]`)
  - **Exact Number**
- **Keyword & Link Body Filtering**:
  - Block messages containing spam keywords/phrases (whole-word or substring)
  - Block specific suspicious domains/shorteners (`bit.ly`, `tinyurl.com`, `.xyz`) or all web links (`*`)
  - **Allow Exceptions** for trusted number prefixes or phrases that override blocking rules
- **Silent Spam Quarantine**: Matched messages are routed silently into **Spam & blocked** with zero sound, vibration, or alert notifications, tagged with the exact rule reason.
- **Retroactive Scan Prompt**: Saving a new rule scans existing Inbox/Archived threads and prompts you to move matching conversations to Spam or apply to future messages only.

### Proven Statistical Spam Pattern Analyzer
- Tap **Analyze spam** inside **Spam & blocked** to scan quarantined texts using:
  - **Contrastive TF-IDF & Laplace-Smoothed Log-Odds** comparing Spam vs. Inbox messages
  - **URL & Shortener Domain Extraction**
  - **Sender Prefix, Suffix, Country & Numeric Range Clustering**
- Apply suggested new blocking rules in one tap.

### Backup, Retention & Testing
- **JSON Rule Backup & Restore**: Export and import all blocking rules and trusted senders via Android's Storage Access Framework (`SK Messages → Blocking rules` or `Messages settings → Spam protection`).
- **Auto-Purge Spam & Blocked**: Automatically clear quarantined threads after **7, 14, or 30 days** (or keep forever).
- **Built-in Incoming SMS Simulator**: Test number patterns, keywords, and links anytime without waiting for live carrier SMS.

### Android 15 Messages Experience
- Search pill bar, `All` / `Unread` chips, customizable left/right swipe actions, multi-select toolbar, **Archived** folder, **Mark all as read**, **Contact Picker** in New chat, **Date dividers**, **Quick-copy OTP code chips**, pinch-to-zoom conversation text, and Material You Dynamic Color (Light / Dark / System).

---

## Tech Stack
- **Language & UI:** Kotlin, Jetpack Compose, Material Design 3
- **Persistence:** Room Database (KSP) + Preferences DataStore
- **Navigation & Architecture:** MVVM (`ViewModel` + `StateFlow`), Navigation Compose, Adaptive List-Detail layout
- **System Integration:** Android `RoleManager` (`ROLE_SMS`), `Telephony.Sms`, `SmsManager`, `ContactsContract`

---

## Building from Source

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

The compiled APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.
