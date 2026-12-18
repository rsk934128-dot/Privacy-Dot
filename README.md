<div align="center">

<img src="docs/images/app_icon.png" alt="Privacy Dot Logo" width="96" />

# Privacy Dot — ক্যামেরা ও মাইক্রোফোন ইন্ডিকেটর লাইট

**Bringing Android 12+ style Camera & Microphone LED privacy indicators to older Android devices (Android 7.0+ / API 24+).**

পুরাতন অ্যান্ড্রয়েড ফোনে কোনো অ্যাপ ক্যামেরা বা মাইক্রোফোন চালু করলেই স্ক্রিনের কোণায় জ্বলজ্বলে LED ইন্ডিকেটর লাইট দেখুন এবং হিস্ট্রি সংরক্ষণ করুন।

![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-00E676?style=for-the-badge&logo=android&logoColor=061018)
![Privacy First](https://img.shields.io/badge/100%25%20Offline-Zero%20Cloud%20Tracking-FF9100?style=for-the-badge)

</div>

---

<p align="center">
  <img src="docs/images/hero_banner.jpg" alt="Privacy Dot Hero Banner" width="100%" />
</p>

## ✨ কেন ব্যবহার করবেন? (Why Privacy Dot?)

নতুন অ্যান্ড্রয়েড ফোনে (Android 12+) ক্যামেরা বা মাইক্রোফোন চালু হলে স্ক্রিনের উপরে সবুজ বা কমলা ডট দেখা যায়—কিন্তু পুরাতন মোবাইলগুলোতে (Android 7–11) এই ফিচারটি নেই। **Privacy Dot** সেই একই রিয়েল-টাইম প্রাইভেসি ইন্ডিকেটর লাইট আপনার পুরাতন ফোনেও যুক্ত করে।

- **🟢 রিয়েল-টাইম ক্যামেরা লাইট (`CameraManager.AvailabilityCallback`):** যেকোনো অ্যাপ ক্যামেরা খুললেই সাথে সাথে সবুজ LED লাইট জ্বলে ওঠে।
- **🟠 রিয়েল-টাইম মাইক্রোফোন লাইট (`AudioManager.AudioRecordingCallback`):** কল, ভয়েস মেসেজ বা ব্যাকগ্রাউন্ড রেকর্ডার মাইক ব্যবহার করলেই কমলা LED লাইট দেখায়।
- **📱 সব অ্যাপের উপরে ডিসপ্লে, Direct Boot ও Always-On সার্ভিস:** `AccessibilityService` ওভারলে + `PrivacyKeepAliveService` ফোরগ্রাউন্ড সার্ভিস (`directBootAware="true"`) + ১৫ মিনিটের `JobScheduler` Watchdog (`PrivacyWatchdogJobService`) + `BootAndRestartReceiver` থাকায় অ্যাপ কেটে দিলেও বা ফোন রিস্টার্ট করলেও লকস্ক্রিন থেকেই কাজ শুরু করে।
- **🔔 ভাইব্রেশন ও ব্যাকগ্রাউন্ড অ্যালার্ট নোটিফিকেশন:** কোন অ্যাপ কখন এবং কতক্ষণ ক্যামেরা বা মাইক্রোফোন ব্যবহার করেছে তা সম্পূর্ণ অফলাইনে **Room Database**-এ সংরক্ষণ করে এবং তাৎক্ষণিক অ্যালার্ট দেয়।
- **⚡ অ্যাডভান্সড কন্ট্রোল হাব ও Shizuku ব্রিজ (GitHub Power-User Edition):** Quick Settings Tile (১ ট্যাপে চালু/বিরতি), Android 12+ অটো-হাইড, JSON লগ এক্সপোর্ট, সিস্টেম `Privacy Controls` শর্টকাট, **OEM Phone Setup Card** (Tecno/Infinix/itel, Xiaomi, Oppo/Realme, Vivo, Samsung, Huawei অটো-ডিটেক্ট ও ১ ট্যাপে Auto-Start/Phone Master লঞ্চার), এবং **Shizuku (`13.1.5`)** ইন্টিগ্রেশন—যার মাধ্যমে PC ছাড়াই সরাসরি ফোনের ভেতর থেকে ১ ট্যাপে ADB ও AppOps keep-alive কমান্ড চালানো এবং Shizuku পুনঃসংযুক্ত হলে স্বয়ংক্রিয়ভাবে সুরক্ষা নিয়ম পুনরায় প্রয়োগ করা যায়।
- **🌐 বাংলা ও English সাপোর্ট:** অ্যাপের ভেতর থেকে ১ ট্যাপেই **বাংলা / EN** ভাষা পরিবর্তন করা যায়।

---

## 📸 অ্যাপ প্রিভিউ (Visual Showcase)

### লাইভ মনিটর ও হার্ডওয়্যার টেস্ট ল্যাব
<p align="center">
  <img src="docs/images/monitor_showcase.jpg" alt="Privacy Dot Monitor Dashboard and Corner Indicator" width="90%" />
</p>

- **সার্ভিস স্ট্যাটাস কার্ড:** ১ ট্যাপে Android Accessibility Settings খুলে সার্ভিস চালু করার গাইড।
- **লাইভ সেন্সর টাইলস:** ক্যামেরা ও মাইক্রোফোনের তাৎক্ষণিক অবস্থা (`ACTIVE` / `SAFE`)।
- **লাইভ লাইট টেস্ট ল্যাব:** কোনো পারমিশন ছাড়াই LED প্রিভিউ টেস্ট অথবা আসল `Camera2` / `AudioRecord` প্রোব চালিয়ে পরীক্ষা করার সুবিধা।

### ৩টি কাস্টম ইন্ডিকেটর স্টাইল ও অবস্থান
<p align="center">
  <img src="docs/images/styles_showcase.jpg" alt="Privacy Dot Indicator Styles - Dot, Pill, and Pulse Ring" width="90%" />
</p>

| স্টাইল (Style) | বিবরণ (Description) |
| :--- | :--- |
| **গোল ডট (Classic Dot)** | হালকা রেডিয়াল গ্লোসহ মিনিমালিস্ট বৃত্তাকার LED ডট |
| **আইকন পিল (Icon Pill)** | ক্যামেরা ও মাইক্রোফোন আইকনসহ ডার্ক ক্যাপসুল পিল |
| **পালস রিং (Pulse Ring)** | অ্যানিমেটেড কনসেন্ট্রিক রাডার রিং ইন্ডিকেটর |

এছাড়া **কাস্টমাইজ** স্ক্রিন থেকে ডটের আকার (`8dp – 28dp`), স্ক্রিনের ৫টি অবস্থান (Top Right, Top Left, Top Center, Bottom Right, Bottom Left), X/Y অফসেট, উজ্জ্বলতা (Opacity), এবং পছন্দমতো রঙ বেছে নেওয়া যায়।

---

## 🛠️ প্রযুক্তিগত কাঠামো (Tech Stack & Architecture)

| লেয়ার (Layer) | প্রযুক্তি (Technology) |
| :--- | :--- |
| **UI & Design** | Jetpack Compose, Material 3, Custom Canvas LED Overlay (`IndicatorOverlayView`) |
| **Typography** | Bundled Google Fonts (`Space Grotesk`, `Plus Jakarta Sans`, `JetBrains Mono`) |
| **Hardware Monitoring** | `CameraManager.AvailabilityCallback` + `AudioManager.AudioRecordingCallback` |
| **System Overlay & Persistence** | `PrivacyKeepAliveService` (`directBootAware`) + `AccessibilityService` (`canRetrieveWindowContent="false"`) + `PrivacyWatchdogJobService` (15m) + `BootAndRestartReceiver` |
| **OEM Survival & Compatibility** | `OemHelper` (Transsion HiOS/XOS/itelOS, MIUI/HyperOS, ColorOS, FuntouchOS, One UI, EMUI auto-detect & Auto-Start intents) + AppOps keep-alive rules |
| **Power-User Controls** | **Shizuku API (`13.1.5`)** Privileged Bridge + Auto-Reapply + Live Console, `PrivacyDotTileService` (Quick Settings), `Privacy Controls` & `Developer Options` shortcuts, JSON Share Export |
| **Local Persistence** | Room Database (`AccessLogDao`, `AppDatabase`) & Jetpack DataStore Preferences |
| **Architecture** | MVVM (`PrivacyDotViewModel` + `StateFlow` + Repository Pattern) |

---

## 🚀 কীভাবে ব্যবহার ও বিল্ড করবেন (Setup & Build)

### ১. প্রোজেক্ট বিল্ড করুন
```bash
./gradlew assembleDebug
```

### ২. GitHub থেকে অটোমেটিক APK রিলিজ করুন (GitHub Actions)
এই রিপোজিটরিতে `.github/workflows/release-apk.yml` যুক্ত করা আছে। আপনি `main` ব্রাঞ্চে কোড পুশ করলেই (অথবা `v*` ট্যাগ পুশ / **Run workflow** চালালেই) স্বয়ংক্রিয়ভাবে APK তৈরি হয়ে রিপোজিটরির ডান পাশের **Releases** সেকশনে এবং **Actions → Artifacts**-এ যুক্ত হয়ে যাবে:

1. **অটোমেটিক রিলিজ:** `main` ব্রাঞ্চে যেকোনো পরিবর্তন পুশ করলে `v1.0.<run_number>` নামে সরাসরি **Releases** পেজে APK প্রকাশিত হবে।
2. **ম্যানুয়াল বা কাস্টম ট্যাগ রিলিজ:** GitHub-এ **Actions → Build & Release Android APK → Run workflow** থেকে নিজের মতো ট্যাগ (যেমন `v1.0.0`) দিয়ে রিলিজ করতে পারবেন, অথবা ট্যাগ পুশ করুন:
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```
3. **অপশনাল Signed Release APK:** আপনি চাইলে GitHub Repository **Settings → Secrets and variables → Actions**-এ `RELEASE_KEYSTORE_BASE64`, `STORE_PASSWORD`, এবং `KEY_PASSWORD` যোগ করলে ওয়ার্কফ্লো স্বয়ংক্রিয়ভাবে Signed Release APK তৈরি করবে; আর সেট না থাকলে সরাসরি ইনস্টলযোগ্য APK তৈরি হবে।

### ৩. ফোনে ব্যবহারের নিয়ম
1. রিলিজ থেকে `.apk` ফাইলটি ডাউনলোড করে ইনস্টল করুন ও অ্যাপটি ওপেন করুন।
2. **"সার্ভিস চালু করুন"** (Enable Service) বাটনে ট্যাপ করে Android **Accessibility Settings** থেকে **Privacy Dot Indicator** অন করুন।
3. **লাইভ লাইট টেস্ট** দিয়ে এখনই স্ক্রিনের কোণায় লাইট পরীক্ষা করুন এবং **কাস্টমাইজ** ট্যাব থেকে আপনার ফোনের নচ বা পাঞ্চ-হোল অনুযায়ী ডটের অবস্থান ঠিক করে নিন।

### ৪. ফোন-ভিত্তিক সেটআপ গাইড (OEM Setup Guide)
অ্যাপের **অ্যাডভান্সড** ট্যাবে আপনার ফোনের ব্র্যান্ড স্বয়ংক্রিয়ভাবে শনাক্ত করে ১ ট্যাপে সংশ্লিষ্ট **Auto-Start / Phone Master** পেজ খোলার বাটন দেওয়া আছে:

| ব্র্যান্ড (OS Skin) | প্রয়োজনীয় সেটিংস (ব্যাকগ্রাউন্ডে সবসময় চালু রাখতে) |
| :--- | :--- |
| **Tecno / Infinix / itel** (`HiOS / XOS / itelOS`) | **Phone Master → Auto-start Management** অন করুন, **Power Marathon / Battery Lab → Unrestricted** দিন এবং Recent Apps থেকে **Lock** করুন। |
| **Xiaomi / Redmi / POCO** (`MIUI / HyperOS`) | App Info → **Autostart** অন, **Battery Saver → No Restrictions**, **Other Permissions → Display pop-up windows in background** Allow এবং Recent Apps-এ **Lock** করুন। |
| **Oppo / Realme / OnePlus** (`ColorOS / RealmeUI`) | Battery Usage → **Allow Background Activity & Auto-launch**, **Phone Manager → Startup Manager** Allow এবং Recent Apps-এ **Lock** করুন। |
| **Vivo / iQOO** (`FuntouchOS / OriginOS`) | **iManager → Autostart Manager** অন, Battery → **Unrestricted** এবং Recent Apps-এ **Lock** করুন। |
| **Samsung** (`One UI`) | **Device Care → Battery → Background usage limits → Never sleeping apps**-এ যুক্ত করুন এবং Battery → **Unrestricted** দিন। |
| **Huawei / Honor** (`EMUI / MagicOS`) | **App launch → Manage manually** চালু করে Auto-launch, Secondary launch এবং Run in background অন করুন। |

**Shizuku / ADB OEM Fix (ঐচ্ছিক):** Tecno, Xiaomi ও Oppo-র মতো ফোনে ব্যাকগ্রাউন্ড কিলিং আরও কমাতে অ্যাপের অ্যাডভান্সড ট্যাব থেকে **Shizuku** অথবা ADB দিয়ে নিচের কমান্ডটি চালাতে পারবেন:
```bash
dumpsys deviceidle whitelist +com.aistudio.privacydot.k7m2xp && am set-standby-bucket com.aistudio.privacydot.k7m2xp active && cmd appops set com.aistudio.privacydot.k7m2xp RUN_ANY_IN_BACKGROUND allow && cmd appops set com.aistudio.privacydot.k7m2xp SYSTEM_ALERT_WINDOW allow
```

> **নোট:** রুট ছাড়া Android ফোনে রিস্টার্ট করলে Shizuku সার্ভিস নিজে বন্ধ হয়ে যায় (Wireless Debugging / ADB দিয়ে চালু করতে হয়), তবে **Privacy Dot** নিজেই Direct Boot ও ১৫ মিনিটের Watchdog দিয়ে স্বয়ংক্রিয়ভাবে চালু থাকে এবং Shizuku পুনঃসংযুক্ত হলেই সুরক্ষা নিয়মগুলো আবার প্রয়োগ করে।

---

## 🔒 প্রাইভেসি প্রতিশ্রুতি (Privacy Guarantee)

- এই অ্যাপটি **কোনো ইন্টারনেট পারমিশন ব্যবহার করে না** — আপনার কোনো তথ্যই ক্লাউডে পাঠানো হয় না।
- `AccessibilityService`-এ `android:canRetrieveWindowContent="false"` সেট করা আছে, তাই এটি কখনোই স্ক্রিনের লেখা বা পাসওয়ার্ড পড়ে না।
- ক্যামেরা বা মাইক্রোফোন ব্যবহারের সব হিস্ট্রি শুধুমাত্র আপনার ফোনের লোকাল স্টোরেজেই সংরক্ষিত থাকে।
