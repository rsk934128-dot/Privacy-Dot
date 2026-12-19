package com.example.ui.strings

import androidx.compose.runtime.Immutable
import com.example.data.AppLanguage
import com.example.data.IndicatorPosition
import com.example.data.IndicatorStyle

@Immutable
interface AppStrings {
  val appName: String
  val tagline: String
  val navMonitor: String
  val navCustomize: String
  val navHistory: String
  val navAdvanced: String
  val serviceActiveTitle: String
  val serviceInactiveTitle: String
  val serviceActiveDesc: String
  val serviceInactiveDesc: String
  val alwaysOnBadge: String
  val overlayPermTitle: String
  val overlayPermDesc: String
  val accessibilityPermTitle: String
  val accessibilityPermDesc: String
  val batteryOptTitle: String
  val batteryOptDesc: String
  val grantedLabel: String
  val grantActionLabel: String
  val enableServiceBtn: String
  val setupGuideBtn: String
  val setupGuideTitle: String
  val setupStep1: String
  val setupStep2: String
  val setupStep3: String
  val openAccessibilitySettings: String
  val closeLabel: String
  val cameraLabel: String
  val micLabel: String
  val activeNow: String
  val idleNow: String
  val pausedLabel: String
  val masterSwitchTitle: String
  val masterSwitchDesc: String
  val cameraLightTitle: String
  val cameraLightDesc: String
  val micLightTitle: String
  val micLightDesc: String
  val vibrateTitle: String
  val vibrateDesc: String
  val saveLogTitle: String
  val saveLogDesc: String
  val testLabTitle: String
  val testLabSubtitle: String
  val previewCamLed: String
  val previewMicLed: String
  val previewBothLed: String
  val realCameraTest: String
  val realMicTest: String
  val testingHardware: String
  val hardwareUnavailableMsg: String
  val permissionDeniedMsg: String
  val customizeTitle: String
  val livePreviewLabel: String
  val styleSectionTitle: String
  val positionSectionTitle: String
  val sizeLabel: String
  val horizontalOffsetLabel: String
  val verticalOffsetLabel: String
  val opacityLabel: String
  val pulseAnimTitle: String
  val pulseAnimDesc: String
  val cameraColorTitle: String
  val micColorTitle: String
  val resetDefaultsBtn: String
  val historyTitle: String
  val todayCameraCount: String
  val todayMicCount: String
  val totalEventsCount: String
  val filterAll: String
  val filterCamera: String
  val filterMic: String
  val clearAllBtn: String
  val clearConfirmTitle: String
  val clearConfirmBody: String
  val confirmYes: String
  val cancelLabel: String
  val emptyHistoryTitle: String
  val emptyHistoryDesc: String
  val selfTestBadge: String
  // Advanced Control & Power User Hub strings
  val advancedHeaderTitle: String
  val advancedHeaderSubtitle: String
  val diagnosticsTitle: String
  val androidVersionLabel: String
  val deviceModelLabel: String
  val systemDotLabel: String
  val systemDotPresent: String
  val systemDotMissing: String
  val keepAliveLabel: String
  val runningLabel: String
  val stoppedLabel: String
  val smartControlsTitle: String
  val autoHideTitle: String
  val autoHideDesc: String
  val backgroundAlertTitle: String
  val backgroundAlertDesc: String
  val systemShortcutsTitle: String
  val privacyControlsBtn: String
  val privacyControlsDesc: String
  val developerOptionsBtn: String
  val developerOptionsDesc: String
  val quickTileTipTitle: String
  val quickTileTipDesc: String
  val exportLogsBtn: String
  val exportEmptyMsg: String
  val adbLabTitle: String
  val adbLabSubtitle: String
  val adbModernWarning: String
  val copyBtn: String
  val copiedMsg: String
  val adbInspectTitle: String
  val adbInspectDesc: String
  val adbHideDotTitle: String
  val adbHideDotDesc: String
  val adbRestoreDotTitle: String
  val adbRestoreDotDesc: String
  val adbWhitelistTitle: String
  val adbWhitelistDesc: String
  val adbStandbyTitle: String
  val adbStandbyDesc: String
  val adbAccessibilityTitle: String
  val adbAccessibilityDesc: String
  val githubBuildTitle: String
  val githubBuildDesc: String
  val versionLabel: String
  val packageLabel: String
  // Shizuku integration strings
  val shizukuTitle: String
  val shizukuSubtitle: String
  val shizukuNotInstalled: String
  val shizukuStopped: String
  val shizukuNeedPermission: String
  val shizukuConnected: String
  val shizukuInstallBtn: String
  val shizukuOpenBtn: String
  val shizukuGrantBtn: String
  val shizukuRefreshBtn: String
  val shizukuRunBtn: String
  val shizukuRunningCmd: String
  val shizukuCmdSuccess: String
  val shizukuCmdFailed: String
  val shizukuConsoleTitle: String
  val shizukuClearConsole: String
  val directBootLabel: String
  val watchdogLabel: String
  val activeReadyLabel: String
  val autoApplyShizukuTitle: String
  val autoApplyShizukuDesc: String
  val rebootShizukuNote: String
  // OEM Survival Guide strings
  val oemCardTitle: String
  val oemDetectedPrefix: String
  val oemOpenManagerBtn: String
  val adbAppOpsTitle: String
  val adbAppOpsDesc: String
  // Android 13–16 Restricted Settings & Shizuku v13.6+ strings
  val restrictedSettingsTitle: String
  val restrictedSettingsDesc: String
  val openAppInfoBtn: String
  val android16ShizukuNote: String
  // Per-App Indicator Rules strings
  val appFilterCardTitle: String
  val appFilterCardSubtitle: String
  val appFilterOpenBtn: String
  val appFilterTitle: String
  val appFilterSubtitle: String
  val appFilterModeExclude: String
  val appFilterModeOnly: String
  val appFilterModeExcludeDesc: String
  val appFilterModeOnlyDesc: String
  val appFilterSearchHint: String
  val appFilterClearBtn: String
  val appFilterSelectedFormat: (Int) -> String
  val appFilterOsNote: String
  val appFilterNeedAccessibility: String
  val appFilterEmptySearch: String
  val appFilterLoading: String
  val appFilterBackDesc: String
  // Detection Engine & Android 16 Fallback strings
  val detectionEngineTitle: String
  val detectionEngineSubtitle: String
  val cameraSourceLabel: String
  val micSourceLabel: String
  val fallbackPollToggleTitle: String
  val fallbackPollToggleDesc: String
  val shizukuSyncToggleTitle: String
  val shizukuSyncToggleDesc: String
  val audioReflectionLabel: String
  val cameraPriorityHookLabel: String
  val callModeFallbackLabel: String
  val reRegisterBtn: String
  val reRegisteredMsg: String
  val shizukuProbeBtn: String
  val supportedLabel: String
  val restrictedLabel: String
  // History analytics strings
  val analyticsChartTitle: String
  val analyticsChartSubtitle: String
  val topAppsTitle: String
  val topAppsEmpty: String
  val totalDurationLabel: String
  val granularityDaily: String
  val granularityWeekly: String
  val chartModeArea: String
  val chartModeBar: String
  val periodTotalLabel: String
  val peakPeriodLabel: String
  val avgPerPeriodLabel: String
  val tapChartHint: String
  val emptyChartHint: String
  val eventsUnit: String
  // Shizuku & ADB Lab sub-screen strings
  val shizukuHubSubtitle: String
  val adbLabHubSubtitle: String
  val openToolLabel: String
  // Tap overlay shortcut strings
  val tapOverlayTitle: String
  val tapOverlayDesc: String
  // Theme, fullscreen auto-dim, pause timer, history filters & setup wizard strings
  val themeModeTitle: String
  val themeDarkLabel: String
  val themeLightLabel: String
  val themeSystemLabel: String
  val autoDimFullscreenTitle: String
  val autoDimFullscreenDesc: String
  val pauseTimerTitle: String
  val pause15mLabel: String
  val pause1hLabel: String
  val pauseTomorrowLabel: String
  val pausedBannerTitle: String
  val resumeNowBtn: String
  val hideSelfTestsLabel: String
  val filteredAppPrefix: String
  val tapTopAppHint: String
  val setupWizardOpenBtn: String
  val setupWizardOpenDesc: String
  val wizardSkipBtn: String
  val wizardBackBtn: String
  val wizardNextBtn: String
  val wizardFinishBtn: String
  val wizardWelcomeTitle: String
  val wizardWelcomeDesc: String
  val wizardFeature1: String
  val wizardFeature2: String
  val wizardFeature3: String
  val wizardPermsTitle: String
  val wizardPermsDesc: String
  val wizardOemTitle: String
  val wizardOemDesc: String
  val wizardReadyTitle: String
  val wizardReadyDesc: String
  val wizardTestLedBtn: String
  // Suspicious alerts, watchlist & log retention strings
  val screenOffAlertTitle: String
  val screenOffAlertDesc: String
  val watchlistCardTitle: String
  val watchlistCardSubtitle: String
  val watchlistScreenTitle: String
  val watchlistScreenSubtitle: String
  val watchlistOpenBtn: String
  val watchlistSelectedFormat: (Int) -> String
  val retentionLabel: String
  val retentionKeepAll: String
  val retention7d: String
  val retention30d: String
  val retention90d: String
  val prunedLogsMsgFormat: (Int) -> String
  val durationSecondsFormat: (Long) -> String
  val styleName: (IndicatorStyle) -> String
  val positionName: (IndicatorPosition) -> String
}

private object BengaliStrings : AppStrings {
  override val appName = "প্রাইভেসি ডট"
  override val tagline = "পুরাতন ফোনে ক্যামেরা ও মাইক ইন্ডিকেটর লাইট"
  override val navMonitor = "মনিটর"
  override val navCustomize = "কাস্টমাইজ"
  override val navHistory = "হিস্ট্রি"
  override val navAdvanced = "অ্যাডভান্সড"
  override val serviceActiveTitle = "অ্যাপ কেটে দিলেও সুরক্ষা চালু আছে"
  override val serviceInactiveTitle = "ব্যাকগ্রাউন্ড লাইট চালু করুন"
  override val serviceActiveDesc =
    "ব্যাকগ্রাউন্ড সার্ভিস চালু আছে। অ্যাপ রিসেন্ট থেকে কেটে দিলেও ক্যামেরা/মাইক খুললে লাইট জ্বলবে।"
  override val serviceInactiveDesc =
    "অ্যাপ কেটে দেওয়ার পরও সবসময় কাজ করতে নিচের 'Display Over Apps' বা Accessibility অন করুন।"
  override val alwaysOnBadge = "ALWAYS-ON"
  override val overlayPermTitle = "অন্যান্য অ্যাপের উপরে দেখান"
  override val overlayPermDesc = "অ্যাপ কেটে দিলেও স্ক্রিনের কোণায় লাইট দেখাতে এটি সবচেয়ে জরুরি"
  override val accessibilityPermTitle = "অ্যাক্সেসিবিলিটি (অ্যাপের নাম শনাক্ত)"
  override val accessibilityPermDesc = "কোন অ্যাপ ক্যামেরা/মাইক খুলল তা হিস্ট্রিতে দেখাতে সাহায্য করে"
  override val batteryOptTitle = "ব্যাটারি সেভার বন্ধ রাখুন"
  override val batteryOptDesc =
    "পুরাতন ফোনে সিস্টেম যেন ব্যাকগ্রাউন্ড সার্ভিস বন্ধ না করে তার জন্য 'Unrestricted' দিন"
  override val grantedLabel = "চালু আছে"
  override val grantActionLabel = "অন করুন"
  override val enableServiceBtn = "সার্ভিস চালু করুন"
  override val setupGuideBtn = "নিয়ম দেখুন"
  override val setupGuideTitle = "অ্যাপ কেটে দিলেও চালু রাখার নিয়ম"
  override val setupStep1 =
    "১. প্রথমে 'অন্যান্য অ্যাপের উপরে দেখান' অন করুন যাতে ব্যাকগ্রাউন্ড সার্ভিস লাইট দেখাতে পারে।"
  override val setupStep2 =
    "২. কোন অ্যাপ ক্যামেরা খুলল তা জানতে Accessibility থেকে 'Privacy Dot Indicator' অন করুন।"
  override val setupStep3 =
    "৩. ব্যাটারি সেটিংসে 'Unrestricted / Don't Optimize' দিলে ফোন রিস্টার্ট বা অ্যাপ ক্লোজ করলেও চলবে।"
  override val openAccessibilitySettings = "Accessibility সেটিংস খুলুন"
  override val closeLabel = "বন্ধ করুন"
  override val cameraLabel = "ক্যামেরা"
  override val micLabel = "মাইক্রোফোন"
  override val activeNow = "চালু আছে"
  override val idleNow = "নিরাপদ"
  override val pausedLabel = "বিরতি"
  override val masterSwitchTitle = "ইন্ডিকেটর লাইট চালু রাখুন"
  override val masterSwitchDesc = "সার্ভিস ও ব্যাকগ্রাউন্ড প্রোটেকশন চালু বা বিরতি দিন"
  override val cameraLightTitle = "ক্যামেরা লাইট (সবুজ LED)"
  override val cameraLightDesc = "কোনো অ্যাপ ক্যামেরা ব্যবহার করলে লাইট জ্বলবে"
  override val micLightTitle = "মাইক্রোফোন লাইট (কমলা LED)"
  override val micLightDesc = "কোনো অ্যাপ মাইক/রেকর্ডার ব্যবহার করলে লাইট জ্বলবে"
  override val vibrateTitle = "ভাইব্রেশন অ্যালার্ট"
  override val vibrateDesc = "ক্যামেরা বা মাইক চালু হলে হালকা ভাইব্রেশন দেবে"
  override val saveLogTitle = "অ্যাক্সেস হিস্ট্রি সংরক্ষণ"
  override val saveLogDesc = "কোন অ্যাপ কখন ক্যামেরা/মাইক খুলল তা ফোনে সেভ রাখবে"
  override val testLabTitle = "লাইভ লাইট টেস্ট"
  override val testLabSubtitle = "এখনই স্ক্রিনের কোণায় লাইট জ্বালিয়ে পরীক্ষা করুন"
  override val previewCamLed = "ক্যামেরা লাইট"
  override val previewMicLed = "মাইক লাইট"
  override val previewBothLed = "দুটো একসাথে"
  override val realCameraTest = "রিয়েল ক্যামেরা টেস্ট"
  override val realMicTest = "রিয়েল মাইক টেস্ট"
  override val testingHardware = "হার্ডওয়্যার পরীক্ষা চলছে..."
  override val hardwareUnavailableMsg = "এই ডিভাইসে রিয়েল হার্ডওয়্যার পাওয়া যায়নি, প্রিভিউ লাইট চালানো হয়েছে।"
  override val permissionDeniedMsg = "রিয়েল টেস্টের জন্য পারমিশন প্রয়োজন, তবে প্রিভিউ লাইট চালু করা হয়েছে।"
  override val customizeTitle = "লাইট ডিজাইন ও অবস্থান"
  override val livePreviewLabel = "লাইভ ফোন প্রিভিউ"
  override val styleSectionTitle = "লাইটের ধরন"
  override val positionSectionTitle = "স্ক্রিনের অবস্থান"
  override val sizeLabel = "ডটের আকার"
  override val horizontalOffsetLabel = "ডান-বাম দূরত্ব"
  override val verticalOffsetLabel = "উপর-নিচ দূরত্ব"
  override val opacityLabel = "উজ্জ্বলতা (Opacity)"
  override val pulseAnimTitle = "পালসিং গ্লো অ্যানিমেশন"
  override val pulseAnimDesc = "লাইট জ্বলার সময় ধীরে ধীরে জ্বলবে-নিভবে"
  override val cameraColorTitle = "ক্যামেরা লাইটের রঙ"
  override val micColorTitle = "মাইক্রোফোন লাইটের রঙ"
  override val resetDefaultsBtn = "ডিফল্ট সেটিংস ফিরিয়ে আনুন"
  override val historyTitle = "ক্যামেরা ও মাইক হিস্ট্রি"
  override val todayCameraCount = "আজকের ক্যামেরা"
  override val todayMicCount = "আজকের মাইক"
  override val totalEventsCount = "মোট রেকর্ড"
  override val filterAll = "সবগুলো"
  override val filterCamera = "ক্যামেরা"
  override val filterMic = "মাইক্রোফোন"
  override val clearAllBtn = "সব মুছুন"
  override val clearConfirmTitle = "সব হিস্ট্রি মুছে ফেলবেন?"
  override val clearConfirmBody = "সংরক্ষিত সব ক্যামেরা ও মাইক্রোফোন ব্যবহারের রেকর্ড স্থায়ীভাবে মুছে যাবে।"
  override val confirmYes = "হ্যাঁ, মুছুন"
  override val cancelLabel = "বাতিল"
  override val emptyHistoryTitle = "এখনো কোনো রেকর্ড নেই"
  override val emptyHistoryDesc =
    "যেকোনো অ্যাপ ক্যামেরা বা মাইক্রোফোন চালু করলে অথবা টেস্ট বাটনে চাপ দিলে এখানে তালিকা দেখা যাবে।"
  override val selfTestBadge = "টেস্ট"
  override val advancedHeaderTitle = "অ্যাডভান্সড কন্ট্রোল হাব"
  override val advancedHeaderSubtitle = "GitHub পাওয়ার-ইউজার টুলস, সিস্টেম শর্টকাট ও ADB ল্যাব"
  override val diagnosticsTitle = "ডিভাইস ডায়াগনস্টিকস"
  override val androidVersionLabel = "Android ভার্সন"
  override val deviceModelLabel = "মডেল"
  override val systemDotLabel = "বিল্ট-ইন সিস্টেম ডট"
  override val systemDotPresent = "আছে (API 31+)"
  override val systemDotMissing = "নেই (পুরাতন OS)"
  override val keepAliveLabel = "ব্যাকগ্রাউন্ড সার্ভিস"
  override val runningLabel = "চলমান"
  override val stoppedLabel = "বন্ধ"
  override val smartControlsTitle = "স্মার্ট আচরণ"
  override val autoHideTitle = "Android 12+ এ ডাবল ডট লুকান"
  override val autoHideDesc =
    "নতুন ফোনে নিজস্ব সবুজ ডট থাকায় আমাদের ওভারলে লুকিয়ে রেখে হিস্ট্রি ও অ্যালার্ট চালু রাখবে"
  override val backgroundAlertTitle = "ব্যাকগ্রাউন্ড অ্যাক্সেস অ্যালার্ট"
  override val backgroundAlertDesc = "কোনো অ্যাপ ক্যামেরা বা মাইক খুললেই অ্যাপের নামসহ নোটিফিকেশন দেখাবে"
  override val systemShortcutsTitle = "সিস্টেম শর্টকাট ও এক্সপোর্ট"
  override val privacyControlsBtn = "Privacy Controls খুলুন"
  override val privacyControlsDesc = "Android ১২–১৫ এ পুরো ফোনের ক্যামেরা ও মাইক অ্যাক্সেস অফ/অন করুন"
  override val developerOptionsBtn = "Developer Options"
  override val developerOptionsDesc = "USB Debugging / Wireless Debugging (Shizuku বা ADB) চালু করতে"
  override val quickTileTipTitle = "Quick Settings টাইল যুক্ত করুন"
  override val quickTileTipDesc =
    "নোটিফিকেশন প্যানেল টেনে Edit আইকনে গিয়ে 'Privacy Dot' টাইল যোগ করুন—১ ট্যাপে চালু/বিরতি।"
  override val exportLogsBtn = "অ্যাক্সেস হিস্ট্রি শেয়ার / এক্সপোর্ট (JSON)"
  override val exportEmptyMsg = "এক্সপোর্ট করার মতো কোনো রেকর্ড নেই।"
  override val adbLabTitle = "ADB পাওয়ার-ইউজার কমান্ড ল্যাব"
  override val adbLabSubtitle = "১ ট্যাপে কপি করে PC ADB বা Shizuku টার্মিনালে ব্যবহার করুন"
  override val adbModernWarning =
    "সতর্কতা: Android 16-এ Google সিস্টেম সবুজ ডট লুকানোর device_config কমান্ডটি পুরোপুরি ব্লক করে দিয়েছে (14/15-এও অনেক ফোনে রিসেট হয়)। নিচের Doze Whitelist, AppOps ও Active Bucket কমান্ড সব ভার্সনেই কার্যকর।"
  override val copyBtn = "কপি"
  override val copiedMsg = "কমান্ড ক্লিপবোর্ডে কপি হয়েছে!"
  override val adbInspectTitle = "সিস্টেম ডট স্ট্যাটাস দেখুন"
  override val adbInspectDesc = "বর্তমানে সিস্টেম ক্যামেরা/মাইক আইকন ফ্ল্যাগ কী অবস্থায় আছে তা চেক করুন"
  override val adbHideDotTitle = "সিস্টেম ডট বন্ধ (Android 12–13)"
  override val adbHideDotDesc = "সিস্টেম প্রাইভেসি আইকন বন্ধের চেষ্টা করুন (Android 16-এ Google ব্লক করেছে)"
  override val adbRestoreDotTitle = "সিস্টেম ডট পুনরায় চালু করুন"
  override val adbRestoreDotDesc = "নিরাপত্তার জন্য Android-এর নিজস্ব প্রাইভেসি আইকন ডিফল্টে ফিরিয়ে আনুন"
  override val adbWhitelistTitle = "Doze / ব্যাটারি কিল থেকে রক্ষা"
  override val adbWhitelistDesc = "অ্যাপ কেটে দিলেও ব্যাকগ্রাউন্ড সার্ভিস কখনো বন্ধ হবে না (সব Android ভার্সনে)"
  override val adbStandbyTitle = "সর্বোচ্চ ব্যাকগ্রাউন্ড অগ্রাধিকার"
  override val adbStandbyDesc = "অ্যাপটিকে Active Standby Bucket-এ স্থায়ী করুন"
  override val adbAccessibilityTitle = "ADB দিয়ে Accessibility চালু"
  override val adbAccessibilityDesc = "পুরাতন OEM ফোনের সেটিংসে খুঁজে না পেলে সরাসরি সার্ভিস অন করুন"
  override val githubBuildTitle = "GitHub বিল্ড ও রিলিজ তথ্য"
  override val githubBuildDesc = "GitHub Actions স্বয়ংক্রিয়ভাবে Releases-এ নতুন APK তৈরি করে।"
  override val versionLabel = "ভার্সন"
  override val packageLabel = "প্যাকেজ আইডি"
  override val shizukuTitle = "Shizuku প্রিভিলেজড ব্রিজ"
  override val shizukuSubtitle = "PC ছাড়াই ফোনের ভেতর থেকে ১ ট্যাপে ADB কমান্ড চালান"
  override val shizukuNotInstalled = "ইনস্টল নেই"
  override val shizukuStopped = "সার্ভিস বন্ধ"
  override val shizukuNeedPermission = "পারমিশন প্রয়োজন"
  override val shizukuConnected = "যুক্ত আছে"
  override val shizukuInstallBtn = "Shizuku ডাউনলোড"
  override val shizukuOpenBtn = "Shizuku খুলুন"
  override val shizukuGrantBtn = "অনুমতি দিন"
  override val shizukuRefreshBtn = "রিফ্রেশ"
  override val shizukuRunBtn = "রান"
  override val shizukuRunningCmd = "Shizuku দিয়ে কমান্ড চলছে..."
  override val shizukuCmdSuccess = "Shizuku কমান্ড সফলভাবে সম্পন্ন হয়েছে!"
  override val shizukuCmdFailed = "কমান্ড ব্যর্থ হয়েছে — নিচের আউটপুট দেখুন।"
  override val shizukuConsoleTitle = "টার্মিনাল আউটপুট"
  override val shizukuClearConsole = "মুছুন"
  override val directBootLabel = "ডাইরেক্ট বুট প্রোটেকশন"
  override val watchdogLabel = "অটো-হিল ওয়াচডগ (১৫ মি.)"
  override val activeReadyLabel = "সক্রিয়"
  override val autoApplyShizukuTitle = "রিবুটের পর Shizuku অটো-অ্যাপ্লাই"
  override val autoApplyShizukuDesc =
    "Shizuku যুক্ত হলেই স্বয়ংক্রিয়ভাবে Doze হোয়াইটলিস্ট ও Active প্রায়োরিটি চালু করবে"
  override val rebootShizukuNote =
    "ফোন রিস্টার্ট করলে Privacy Dot সরাসরি চালু হয়ে যাবে (Direct Boot + Watchdog)। তবে নন-রুট ফোনে Android নিরাপত্তার কারণে Shizuku সার্ভিসটি Wireless Debugging দিয়ে একবার চালু করতে হয়—চালু হওয়ার সাথে সাথেই আমাদের অ্যাপ সব নিয়ম অটোমেটিক পুনরায় কার্যকর করবে।"
  override val oemCardTitle = "ফোন-ভিত্তিক অটো-স্টার্ট ও ব্যাকগ্রাউন্ড সেটিংস"
  override val oemDetectedPrefix = "আপনার ফোন:"
  override val oemOpenManagerBtn = "Auto-Start / Phone Master খুলুন"
  override val adbAppOpsTitle = "OEM AppOps আনলক (Tecno/Xiaomi/Oppo)"
  override val adbAppOpsDesc = "HiOS, XOS, MIUI ও ColorOS-এ ব্যাকগ্রাউন্ড ও ওভারলে বাধা সম্পূর্ণ বন্ধ করুন"
  override val restrictedSettingsTitle = "Android 13–16: Restricted Setting ব্লক?"
  override val restrictedSettingsDesc =
    "GitHub থেকে APK ইনস্টল করলে Accessibility বন্ধ থাকে। App Info খুলে উপরে ৩ ডট (⋮) → 'Allow restricted settings' অন করে আবার Accessibility চালু করুন।"
  override val openAppInfoBtn = "App Info খুলুন"
  override val android16ShizukuNote =
    "Android 16-এ অবশ্যই GitHub থেকে Shizuku v13.6.0 বা নতুন ভার্সন ব্যবহার করুন (Play Store-এর পুরাতন ভার্সন ক্র্যাশ করে)।"
  override val appFilterCardTitle = "অ্যাপ-ভিত্তিক আইকন নিয়ন্ত্রণ"
  override val appFilterCardSubtitle = "নির্দিষ্ট অ্যাপে আমাদের LED আইকন বন্ধ রাখুন অথবা শুধু বাছাই করা অ্যাপে দেখান"
  override val appFilterOpenBtn = "অ্যাপ বাছাই করুন"
  override val appFilterTitle = "অ্যাপ-ভিত্তিক আইকন নিয়ম"
  override val appFilterSubtitle = "কোন অ্যাপে Privacy Dot আইকন দেখাবে বা বন্ধ থাকবে তা বেছে নিন"
  override val appFilterModeExclude = "বাছাই করা অ্যাপে বন্ধ"
  override val appFilterModeOnly = "শুধু বাছাই করা অ্যাপে"
  override val appFilterModeExcludeDesc = "সব অ্যাপে আইকন দেখাবে, শুধু টিক দেওয়া অ্যাপগুলোতে দেখাবে না।"
  override val appFilterModeOnlyDesc = "শুধু টিক দেওয়া অ্যাপগুলোতে আইকন দেখাবে, বাকিগুলোতে বন্ধ থাকবে।"
  override val appFilterSearchHint = "অ্যাপের নাম খুঁজুন..."
  override val appFilterClearBtn = "সব বাদ দিন"
  override val appFilterSelectedFormat: (Int) -> String = { count -> "$count টি অ্যাপ বাছাই করা হয়েছে" }
  override val appFilterOsNote =
    "নোট: এই নিয়মটি আমাদের Privacy Dot-এর নিজস্ব LED আইকন ও ভাইব্রেশন/অ্যালার্ট নিয়ন্ত্রণ করে (Android 12–16-এর বিল্ট-ইন সবুজ ডট আলাদা)।"
  override val appFilterNeedAccessibility =
    "কোন অ্যাপ খোলা আছে তা শনাক্ত করতে Accessibility সার্ভিস চালু থাকা প্রয়োজন।"
  override val appFilterEmptySearch = "এই নামে কোনো অ্যাপ পাওয়া যায়নি।"
  override val appFilterLoading = "ইনস্টল করা অ্যাপের তালিকা লোড হচ্ছে..."
  override val appFilterBackDesc = "ফিরে যান"
  override val detectionEngineTitle = "সেন্সর ডিটেকশন ইঞ্জিন ও ফলব্যাক (API 36)"
  override val detectionEngineSubtitle = "Android 16 ও নতুন ভার্সনে নির্ভরযোগ্য ক্যামেরা/মাইক শনাক্তকরণ স্তর"
  override val cameraSourceLabel = "ক্যামেরা সোর্স"
  override val micSourceLabel = "মাইক সোর্স"
  override val fallbackPollToggleTitle = "স্মার্ট ফলব্যাক পোলিং"
  override val fallbackPollToggleDesc =
    "স্ক্রিন চালু থাকলে কলব্যাক মিস না করতে ২.৫ সেকেন্ড পরপর অডিও ও কল মোড যাচাই করবে"
  override val shizukuSyncToggleTitle = "Shizuku প্রিভিলেজড সেন্সর সিঙ্ক"
  override val shizukuSyncToggleDesc =
    "Shizuku চালু থাকলে প্রতি ১০ সেকেন্ডে dumpsys দিয়ে সঠিক অ্যাপ ও সেন্সর মিলিয়ে নেবে"
  override val audioReflectionLabel = "অডিও প্যাকেজ রিফ্লেকশন"
  override val cameraPriorityHookLabel = "ক্যামেরা প্রায়োরিটি হুক"
  override val callModeFallbackLabel = "VoIP / কল মোড ফলব্যাক"
  override val reRegisterBtn = "কলব্যাক রিফ্রেশ"
  override val reRegisteredMsg = "ক্যামেরা ও মাইক কলব্যাক পুনরায় যুক্ত করা হয়েছে!"
  override val shizukuProbeBtn = "Shizuku সেন্সর চেক"
  override val supportedLabel = "সমর্থিত"
  override val restrictedLabel = "OS সীমাবদ্ধ"
  override val analyticsChartTitle = "অ্যাক্সেস ট্রেন্ড অ্যানালিটিক্স"
  override val analyticsChartSubtitle = "দৈনিক ও সাপ্তাহিক ক্যামেরা ও মাইক্রোফোন ব্যবহারের তুলনা"
  override val topAppsTitle = "শীর্ষ অ্যাপসমূহ"
  override val topAppsEmpty = "পর্যাপ্ত রেকর্ড জমা হলে এখানে শীর্ষ অ্যাপ দেখা যাবে।"
  override val totalDurationLabel = "মোট সময়"
  override val granularityDaily = "দৈনিক (৭ দিন)"
  override val granularityWeekly = "সাপ্তাহিক (৬ সপ্তাহ)"
  override val chartModeArea = "ট্রেন্ড লাইন"
  override val chartModeBar = "বার চার্ট"
  override val periodTotalLabel = "সময়কালের মোট"
  override val peakPeriodLabel = "সর্বোচ্চ"
  override val avgPerPeriodLabel = "গড় / ধাপ"
  override val tapChartHint = "বিস্তারিত দেখতে চার্টের যেকোনো বারে ট্যাপ বা ড্র্যাগ করুন"
  override val emptyChartHint =
    "ক্যামেরা বা মাইক্রোফোন ব্যবহারের রেকর্ড জমা হলে এখানে দৈনিক ও সাপ্তাহিক ট্রেন্ড চার্ট দেখাবে।"
  override val eventsUnit = "বার"
  override val shizukuHubSubtitle = "ব্যাটারি সুরক্ষা, dumpsys সেন্সর সিঙ্ক ও রিবুট সেটআপ"
  override val adbLabHubSubtitle = "১ ট্যাপে কপি ও Shizuku রান করার সব ADB কমান্ড"
  override val openToolLabel = "খুলুন"
  override val tapOverlayTitle = "ডটে ট্যাপ করলে Privacy Controls"
  override val tapOverlayDesc = "চালু থাকলে স্ক্রিনের কোণার লাইটে ট্যাপ করলেই Android Privacy Controls খুলবে"
  override val themeModeTitle = "অ্যাপ থিম"
  override val themeDarkLabel = "ডার্ক LED"
  override val themeLightLabel = "লাইট"
  override val themeSystemLabel = "সিস্টেম"
  override val autoDimFullscreenTitle = "ফুলস্ক্রিন অ্যাপে অটো-ডিম ও ছোট ডট"
  override val autoDimFullscreenDesc = "ভিডিও বা গেমে ল্যান্ডস্কেপ মোডে ডটটি ছোট ও হালকা করে দেখাবে"
  override val pauseTimerTitle = "সাময়িক বিরতি (Pause Timer)"
  override val pause15mLabel = "১৫ মি."
  override val pause1hLabel = "১ ঘণ্টা"
  override val pauseTomorrowLabel = "কাল পর্যন্ত"
  override val pausedBannerTitle = "সুরক্ষা সাময়িক বিরতিতে আছে"
  override val resumeNowBtn = "এখনই চালু করুন"
  override val hideSelfTestsLabel = "টেস্ট লুকান"
  override val filteredAppPrefix = "অ্যাপ ফিল্টার"
  override val tapTopAppHint = "যেকোনো অ্যাপে ট্যাপ করে তার রেকর্ড ফিল্টার করুন"
  override val setupWizardOpenBtn = "সেটআপ উইজার্ড আবার চালান"
  override val setupWizardOpenDesc = "ধাপে ধাপে পারমিশন ও ফোন ব্র্যান্ডের অটো-স্টার্ট সেট করুন"
  override val wizardSkipBtn = "বাদ দিন"
  override val wizardBackBtn = "পিছনে"
  override val wizardNextBtn = "পরবর্তী"
  override val wizardFinishBtn = "শুরু করুন"
  override val wizardWelcomeTitle = "প্রাইভেসি ডট-এ স্বাগতম"
  override val wizardWelcomeDesc =
    "ক্যামেরা বা মাইক্রোফোন চালু হলেই স্ক্রিনের কোণায় সবুজ/কমলা LED লাইট দেখিয়ে আপনাকে সতর্ক রাখবে।"
  override val wizardFeature1 = "অ্যাপ কেটে দিলেও ব্যাকগ্রাউন্ড ও রিবুটের পর চালু থাকে"
  override val wizardFeature2 = "কোন অ্যাপ কখন ক্যামেরা/মাইক খুলল তার প্রাইভেট লোকাল হিস্ট্রি"
  override val wizardFeature3 = "সম্পূর্ণ অফলাইন — কোনো ডেটা ফোনের বাইরে যায় না"
  override val wizardPermsTitle = "প্রয়োজনীয় পারমিশন"
  override val wizardPermsDesc =
    "সব অ্যাপের উপরে লাইট দেখাতে ও অ্যাপের নাম শনাক্ত করতে নিচের পারমিশনগুলো অন করুন।"
  override val wizardOemTitle = "ফোন ব্র্যান্ড অটো-স্টার্ট গাইড"
  override val wizardOemDesc =
    "আপনার ফোনের ব্যাটারি সেভার যেন সার্ভিস বন্ধ না করে সেজন্য নিচের ধাপগুলো অনুসরণ করুন।"
  override val wizardReadyTitle = "আপনি পুরোপুরি প্রস্তুত!"
  override val wizardReadyDesc =
    "নিচের বাটনে ট্যাপ করে এখনই একটি লাইভ LED টেস্ট চালান, অথবা সরাসরি ড্যাশবোর্ডে যান।"
  override val wizardTestLedBtn = "এখনই LED টেস্ট করুন"
  override val screenOffAlertTitle = "স্ক্রিন-অফ ও সন্দেহজনক অ্যালার্ট"
  override val screenOffAlertDesc =
    "স্ক্রিন বন্ধ থাকা অবস্থায় বা Watchlist অ্যাপ ক্যামেরা/মাইক খুললে জরুরি অ্যালার্ট ও ভাইব্রেশন দেবে"
  override val watchlistCardTitle = "Watchlist (নজরদারি অ্যাপ)"
  override val watchlistCardSubtitle = "নির্দিষ্ট অ্যাপ ক্যামেরা বা মাইক খুললেই উচ্চ-প্রায়োরিটি সতর্কতা পান"
  override val watchlistScreenTitle = "নজরদারি অ্যাপ (Watchlist)"
  override val watchlistScreenSubtitle =
    "টিক দেওয়া অ্যাপ ক্যামেরা/মাইক ব্যবহার করলেই জরুরি সতর্কতা ও ট্রিপল ভাইব্রেশন দেবে"
  override val watchlistOpenBtn = "বাছাই করুন"
  override val watchlistSelectedFormat: (Int) -> String = { count -> "$count টি অ্যাপ নজরদারিতে আছে" }
  override val retentionLabel = "অটো-ডিলিট"
  override val retentionKeepAll = "সব রাখুন"
  override val retention7d = "৭ দিন"
  override val retention30d = "৩০ দিন"
  override val retention90d = "৯০ দিন"
  override val prunedLogsMsgFormat: (Int) -> String = { count -> "পুরাতন $count টি রেকর্ড মুছে ফেলা হয়েছে" }
  override val durationSecondsFormat: (Long) -> String = { ms ->
    val sec = (ms / 1000.0)
    if (sec < 60) String.format("%.1f সে.", sec) else "${(sec / 60).toInt()} মি."
  }
  override val styleName: (IndicatorStyle) -> String = { style ->
    when (style) {
      IndicatorStyle.DOT -> "গোল ডট"
      IndicatorStyle.PILL -> "আইকন পিল"
      IndicatorStyle.RING -> "পালস রিং"
    }
  }
  override val positionName: (IndicatorPosition) -> String = { pos ->
    when (pos) {
      IndicatorPosition.TOP_RIGHT -> "উপরে ডানে"
      IndicatorPosition.TOP_LEFT -> "উপরে বামে"
      IndicatorPosition.TOP_CENTER -> "উপরে মাঝে"
      IndicatorPosition.BOTTOM_RIGHT -> "নিচে ডানে"
      IndicatorPosition.BOTTOM_LEFT -> "নিচে বামে"
    }
  }
}

private object EnglishStrings : AppStrings {
  override val appName = "Privacy Dot"
  override val tagline = "Camera & Mic LED indicators for older Android phones"
  override val navMonitor = "Monitor"
  override val navCustomize = "Style"
  override val navHistory = "History"
  override val navAdvanced = "Advanced"
  override val serviceActiveTitle = "Always-On Protection Active"
  override val serviceInactiveTitle = "Enable Background Overlay"
  override val serviceActiveDesc =
    "Keep-alive service is active. Indicator lights keep working even after closing the app."
  override val serviceInactiveDesc =
    "Grant 'Display Over Apps' or Accessibility below so the LED works even when closed."
  override val alwaysOnBadge = "ALWAYS-ON"
  override val overlayPermTitle = "Display Over Other Apps"
  override val overlayPermDesc = "Keeps the indicator dot visible over all apps even when this app is closed"
  override val accessibilityPermTitle = "Accessibility (App Name Detection)"
  override val accessibilityPermDesc = "Optional: detects which app opened Camera/Mic for your history log"
  override val batteryOptTitle = "Battery Saver Exclusion"
  override val batteryOptDesc = "Set to Unrestricted so older phones never kill the background indicator"
  override val grantedLabel = "Active"
  override val grantActionLabel = "Allow"
  override val enableServiceBtn = "Enable Service"
  override val setupGuideBtn = "Guide"
  override val setupGuideTitle = "Keep Working After Closing App"
  override val setupStep1 = "1. Allow 'Display Over Other Apps' so our foreground service draws the LED anytime."
  override val setupStep2 = "2. Optionally enable Accessibility ('Privacy Dot Indicator') to log app names."
  override val setupStep3 = "3. Set Battery to 'Unrestricted' so your phone never stops the service in background."
  override val openAccessibilitySettings = "Open Accessibility Settings"
  override val closeLabel = "Close"
  override val cameraLabel = "Camera"
  override val micLabel = "Microphone"
  override val activeNow = "ACTIVE"
  override val idleNow = "SAFE"
  override val pausedLabel = "PAUSED"
  override val masterSwitchTitle = "Enable Indicator Lights"
  override val masterSwitchDesc = "Control background protection and glowing indicators"
  override val cameraLightTitle = "Camera Light (Green LED)"
  override val cameraLightDesc = "Light up whenever any app opens the camera"
  override val micLightTitle = "Microphone Light (Amber LED)"
  override val micLightDesc = "Light up whenever any app uses the microphone"
  override val vibrateTitle = "Haptic Alert"
  override val vibrateDesc = "Gentle vibration pulse when Camera or Mic activates"
  override val saveLogTitle = "Save Access History"
  override val saveLogDesc = "Keep a private local log of which app accessed sensors"
  override val testLabTitle = "Live LED Test Lab"
  override val testLabSubtitle = "Trigger the corner indicator right now to preview"
  override val previewCamLed = "Camera LED"
  override val previewMicLed = "Mic LED"
  override val previewBothLed = "Both Active"
  override val realCameraTest = "Real Camera Probe"
  override val realMicTest = "Real Mic Probe"
  override val testingHardware = "Probing hardware sensor..."
  override val hardwareUnavailableMsg = "Physical sensor unavailable here; preview LED triggered instead."
  override val permissionDeniedMsg = "Permission needed for hardware probe; showing LED preview instead."
  override val customizeTitle = "Indicator Style & Position"
  override val livePreviewLabel = "Live Phone Preview"
  override val styleSectionTitle = "Indicator Style"
  override val positionSectionTitle = "Screen Position"
  override val sizeLabel = "Dot Size"
  override val horizontalOffsetLabel = "Horizontal Offset"
  override val verticalOffsetLabel = "Vertical Offset"
  override val opacityLabel = "Brightness / Opacity"
  override val pulseAnimTitle = "Breathing Pulse Glow"
  override val pulseAnimDesc = "Smoothly pulses the LED while hardware is active"
  override val cameraColorTitle = "Camera LED Color"
  override val micColorTitle = "Microphone LED Color"
  override val resetDefaultsBtn = "Reset to Defaults"
  override val historyTitle = "Sensor Access History"
  override val todayCameraCount = "Today Camera"
  override val todayMicCount = "Today Mic"
  override val totalEventsCount = "Total Logs"
  override val filterAll = "All"
  override val filterCamera = "Camera"
  override val filterMic = "Microphone"
  override val clearAllBtn = "Clear All"
  override val clearConfirmTitle = "Clear all access logs?"
  override val clearConfirmBody = "This will permanently delete all saved camera and microphone events."
  override val confirmYes = "Clear Logs"
  override val cancelLabel = "Cancel"
  override val emptyHistoryTitle = "No Access Events Yet"
  override val emptyHistoryDesc =
    "Whenever an app opens the camera or microphone, or when you run a test, it appears here."
  override val selfTestBadge = "TEST"
  override val advancedHeaderTitle = "Advanced Control Hub"
  override val advancedHeaderSubtitle = "GitHub power-user tools, system shortcuts & ADB Lab"
  override val diagnosticsTitle = "Device Diagnostics"
  override val androidVersionLabel = "Android Version"
  override val deviceModelLabel = "Device Model"
  override val systemDotLabel = "Built-in System Dot"
  override val systemDotPresent = "Present (API 31+)"
  override val systemDotMissing = "Missing (Older OS)"
  override val keepAliveLabel = "Keep-Alive Service"
  override val runningLabel = "Running"
  override val stoppedLabel = "Stopped"
  override val smartControlsTitle = "Smart Behavior"
  override val autoHideTitle = "Auto-Hide Dot on Android 12+"
  override val autoHideDesc = "Prevent duplicate LEDs on newer OS while keeping history logs & alerts active"
  override val backgroundAlertTitle = "Background Access Alerts"
  override val backgroundAlertDesc = "Show a notification naming the app whenever Camera or Mic activates"
  override val systemShortcutsTitle = "System Shortcuts & Export"
  override val privacyControlsBtn = "Open Privacy Controls"
  override val privacyControlsDesc = "Toggle system-wide Camera & Mic hardware access on Android 12–15"
  override val developerOptionsBtn = "Developer Options"
  override val developerOptionsDesc = "Enable USB or Wireless Debugging for Shizuku / ADB commands"
  override val quickTileTipTitle = "Add Quick Settings Tile"
  override val quickTileTipDesc = "Pull down Quick Settings, tap Edit, and drag 'Privacy Dot' for 1-tap pause/resume."
  override val exportLogsBtn = "Export / Share Access Logs (JSON)"
  override val exportEmptyMsg = "No access logs available to export yet."
  override val adbLabTitle = "ADB Power-User Command Lab"
  override val adbLabSubtitle = "Tap to copy commands for PC ADB or Shizuku terminal"
  override val adbModernWarning =
    "Note: Android 16 fully locks the device_config privacy-icon flag (Android 14/15 also restrict or reset it). The Doze whitelist, AppOps, and Active bucket commands below work reliably across all versions."
  override val copyBtn = "Copy"
  override val copiedMsg = "Command copied to clipboard!"
  override val adbInspectTitle = "Inspect System Dot Flag"
  override val adbInspectDesc = "Check the current camera/mic privacy indicator flag value"
  override val adbHideDotTitle = "Disable System Dot (Android 12–13)"
  override val adbHideDotDesc = "Attempt hiding OS privacy icons (blocked by Google on Android 16+)"
  override val adbRestoreDotTitle = "Restore Default System Dot"
  override val adbRestoreDotDesc = "Re-enable Android's built-in privacy indicator icons"
  override val adbWhitelistTitle = "Bypass Doze / Battery Kill"
  override val adbWhitelistDesc = "Keep Privacy Dot permanently alive in the background (all OS versions)"
  override val adbStandbyTitle = "Force Active Standby Bucket"
  override val adbStandbyDesc = "Give Privacy Dot highest background scheduling priority"
  override val adbAccessibilityTitle = "Enable Accessibility via ADB"
  override val adbAccessibilityDesc = "Useful on older OEM phones that hide or restrict Accessibility menus"
  override val githubBuildTitle = "GitHub Build & Release Info"
  override val githubBuildDesc = "GitHub Actions automatically publishes installable APKs to Releases."
  override val versionLabel = "Version"
  override val packageLabel = "Package ID"
  override val shizukuTitle = "Shizuku Privileged Bridge"
  override val shizukuSubtitle = "Run ADB commands on-device in 1 tap without a PC"
  override val shizukuNotInstalled = "Not Installed"
  override val shizukuStopped = "Service Stopped"
  override val shizukuNeedPermission = "Permission Needed"
  override val shizukuConnected = "Connected"
  override val shizukuInstallBtn = "Get Shizuku"
  override val shizukuOpenBtn = "Open Shizuku"
  override val shizukuGrantBtn = "Grant Access"
  override val shizukuRefreshBtn = "Refresh"
  override val shizukuRunBtn = "Run"
  override val shizukuRunningCmd = "Running via Shizuku..."
  override val shizukuCmdSuccess = "Command executed successfully via Shizuku!"
  override val shizukuCmdFailed = "Command failed — check console output below."
  override val shizukuConsoleTitle = "Terminal Output"
  override val shizukuClearConsole = "Clear"
  override val directBootLabel = "Direct Boot Ready"
  override val watchdogLabel = "Auto-Heal Watchdog (15m)"
  override val activeReadyLabel = "Scheduled"
  override val autoApplyShizukuTitle = "Auto-Apply Shizuku on Reconnect"
  override val autoApplyShizukuDesc =
    "Automatically re-applies Doze whitelist & Active bucket when Shizuku connects after reboot"
  override val rebootShizukuNote =
    "Privacy Dot itself auto-starts immediately after reboot (Direct Boot + persisted Watchdog Job). On non-root phones, once Shizuku restarts via Wireless Debugging or root boot-start, Privacy Dot automatically re-applies your keep-alive commands."
  override val oemCardTitle = "Phone Brand Survival Guide (OEM)"
  override val oemDetectedPrefix = "Detected:"
  override val oemOpenManagerBtn = "Open Auto-Start / Phone Master"
  override val adbAppOpsTitle = "OEM AppOps Unlock (Tecno/Xiaomi/Oppo)"
  override val adbAppOpsDesc = "Allow unrestricted background & overlay on HiOS, XOS, MIUI & ColorOS"
  override val restrictedSettingsTitle = "Android 13–16: Restricted Setting Blocked?"
  override val restrictedSettingsDesc =
    "Sideloaded APKs lock Accessibility by default. Tap 'Open App Info', press ⋮ (top right) → 'Allow restricted settings', then enable Accessibility."
  override val openAppInfoBtn = "Open App Info"
  override val android16ShizukuNote =
    "On Android 16, install Shizuku v13.6.0+ from GitHub (older Play Store builds fail on Android 16)."
  override val appFilterCardTitle = "Per-App Indicator Rules"
  override val appFilterCardSubtitle = "Hide our LED icon in selected apps or show it only in chosen apps"
  override val appFilterOpenBtn = "Choose Apps"
  override val appFilterTitle = "Per-App Icon Rules"
  override val appFilterSubtitle = "Control which apps show or hide the Privacy Dot LED icon"
  override val appFilterModeExclude = "Hide in Selected"
  override val appFilterModeOnly = "Only in Selected"
  override val appFilterModeExcludeDesc = "Show the icon in all apps except the ones you check below."
  override val appFilterModeOnlyDesc = "Show the icon ONLY in the apps you check below."
  override val appFilterSearchHint = "Search installed apps..."
  override val appFilterClearBtn = "Clear All"
  override val appFilterSelectedFormat: (Int) -> String = { count -> "$count apps selected" }
  override val appFilterOsNote =
    "Note: This controls Privacy Dot's own LED icon, haptics, and alerts (not Android 12–16's built-in system green dot)."
  override val appFilterNeedAccessibility =
    "Enable Accessibility Service so Privacy Dot can detect which app is currently open."
  override val appFilterEmptySearch = "No matching installed apps found."
  override val appFilterLoading = "Loading installed apps..."
  override val appFilterBackDesc = "Go back"
  override val detectionEngineTitle = "Detection Engine & Fallback (API 36)"
  override val detectionEngineSubtitle = "Multi-layer camera & mic monitoring tuned for Android 16+"
  override val cameraSourceLabel = "Camera Source"
  override val micSourceLabel = "Mic Source"
  override val fallbackPollToggleTitle = "Adaptive Fallback Polling"
  override val fallbackPollToggleDesc = "Checks audio configs & VoIP call mode every 2.5s while screen is awake"
  override val shizukuSyncToggleTitle = "Privileged Shizuku Sensor Sync"
  override val shizukuSyncToggleDesc =
    "Optionally reconciles active camera/mic & client package every 10s via dumpsys"
  override val audioReflectionLabel = "Audio Pkg Reflection"
  override val cameraPriorityHookLabel = "Camera Priority Hook"
  override val callModeFallbackLabel = "VoIP / Call Mode Fallback"
  override val reRegisterBtn = "Refresh Callbacks"
  override val reRegisteredMsg = "Camera & microphone callbacks re-registered!"
  override val shizukuProbeBtn = "Probe via Shizuku"
  override val supportedLabel = "Available"
  override val restrictedLabel = "Restricted"
  override val analyticsChartTitle = "Access Trend Analytics"
  override val analyticsChartSubtitle = "Daily & weekly camera and microphone activity trends"
  override val topAppsTitle = "Top Apps"
  override val topAppsEmpty = "Top apps will appear here as sensor events are recorded."
  override val totalDurationLabel = "Total time"
  override val granularityDaily = "Daily (7D)"
  override val granularityWeekly = "Weekly (6W)"
  override val chartModeArea = "Area"
  override val chartModeBar = "Bars"
  override val periodTotalLabel = "Period Total"
  override val peakPeriodLabel = "Peak"
  override val avgPerPeriodLabel = "Avg / Period"
  override val tapChartHint = "Tap or drag across the chart to inspect any period"
  override val emptyChartHint =
    "Daily and weekly trend lines will plot here as camera and mic events are recorded."
  override val eventsUnit = "events"
  override val shizukuHubSubtitle = "Privileged bridge, auto-reapply & dumpsys sensor sync"
  override val adbLabHubSubtitle = "1-tap copy & Shizuku runner for all ADB commands"
  override val openToolLabel = "Open"
  override val tapOverlayTitle = "Tap Overlay for Privacy Controls"
  override val tapOverlayDesc = "When enabled, tapping the corner LED opens Android Privacy Controls"
  override val themeModeTitle = "App Appearance"
  override val themeDarkLabel = "Dark LED"
  override val themeLightLabel = "Light"
  override val themeSystemLabel = "System"
  override val autoDimFullscreenTitle = "Auto-Dim in Fullscreen Apps"
  override val autoDimFullscreenDesc = "Shrinks and softens the dot during landscape video or gaming"
  override val pauseTimerTitle = "Temporary Pause Timer"
  override val pause15mLabel = "15m"
  override val pause1hLabel = "1h"
  override val pauseTomorrowLabel = "Until Tomorrow"
  override val pausedBannerTitle = "Monitoring is temporarily paused"
  override val resumeNowBtn = "Resume Now"
  override val hideSelfTestsLabel = "Hide self-tests"
  override val filteredAppPrefix = "App filter"
  override val tapTopAppHint = "Tap any top app to filter its logs"
  override val setupWizardOpenBtn = "Run Setup Wizard"
  override val setupWizardOpenDesc = "Step-by-step permissions & phone brand auto-start guide"
  override val wizardSkipBtn = "Skip"
  override val wizardBackBtn = "Back"
  override val wizardNextBtn = "Next"
  override val wizardFinishBtn = "Get Started"
  override val wizardWelcomeTitle = "Welcome to Privacy Dot"
  override val wizardWelcomeDesc =
    "Stay informed with real-time emerald and amber LED alerts whenever any app accesses your camera or microphone."
  override val wizardFeature1 = "Survives app swipes & reboots with smart background protection"
  override val wizardFeature2 = "Private on-device access logs with daily & weekly trends"
  override val wizardFeature3 = "100% offline — your sensor history never leaves your phone"
  override val wizardPermsTitle = "Enable Core Permissions"
  override val wizardPermsDesc =
    "Grant these so Privacy Dot can draw over apps, identify callers, and resist battery killing."
  override val wizardOemTitle = "Phone Brand Auto-Start Guide"
  override val wizardOemDesc = "Follow these brand-specific steps so your phone keeps Privacy Dot running smoothly."
  override val wizardReadyTitle = "You're All Set!"
  override val wizardReadyDesc =
    "Trigger a quick LED test right now to preview your indicator, or jump straight into Monitor."
  override val wizardTestLedBtn = "Test LED Now"
  override val screenOffAlertTitle = "Screen-Off & Suspicious Alerts"
  override val screenOffAlertDesc =
    "Urgent alert and triple vibration when Camera/Mic turns on with screen off or by a Watchlist app"
  override val watchlistCardTitle = "Watchlist Apps"
  override val watchlistCardSubtitle = "Get high-priority alerts whenever chosen apps access Camera or Mic"
  override val watchlistScreenTitle = "Alert Watchlist"
  override val watchlistScreenSubtitle = "Checked apps trigger an urgent notification & triple vibration on access"
  override val watchlistOpenBtn = "Manage"
  override val watchlistSelectedFormat: (Int) -> String = { count -> "$count apps watched" }
  override val retentionLabel = "Auto-delete"
  override val retentionKeepAll = "Keep All"
  override val retention7d = "7 Days"
  override val retention30d = "30 Days"
  override val retention90d = "90 Days"
  override val prunedLogsMsgFormat: (Int) -> String = { count -> "Auto-deleted $count old logs" }
  override val durationSecondsFormat: (Long) -> String = { ms ->
    val sec = (ms / 1000.0)
    if (sec < 60) String.format("%.1fs", sec) else "${(sec / 60).toInt()}m"
  }
  override val styleName: (IndicatorStyle) -> String = { style ->
    when (style) {
      IndicatorStyle.DOT -> "Classic Dot"
      IndicatorStyle.PILL -> "Icon Pill"
      IndicatorStyle.RING -> "Pulse Ring"
    }
  }
  override val positionName: (IndicatorPosition) -> String = { pos ->
    when (pos) {
      IndicatorPosition.TOP_RIGHT -> "Top Right"
      IndicatorPosition.TOP_LEFT -> "Top Left"
      IndicatorPosition.TOP_CENTER -> "Top Center"
      IndicatorPosition.BOTTOM_RIGHT -> "Bottom Right"
      IndicatorPosition.BOTTOM_LEFT -> "Bottom Left"
    }
  }
}

fun stringsFor(language: AppLanguage): AppStrings =
  when (language) {
    AppLanguage.BENGALI -> BengaliStrings
    AppLanguage.ENGLISH -> EnglishStrings
  }
