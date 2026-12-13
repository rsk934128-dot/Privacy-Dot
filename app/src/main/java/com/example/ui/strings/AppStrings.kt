package com.example.ui.strings

import com.example.data.AppLanguage
import com.example.data.IndicatorPosition
import com.example.data.IndicatorStyle

data class AppStrings(
  val appName: String,
  val tagline: String,
  val navMonitor: String,
  val navCustomize: String,
  val navHistory: String,
  val serviceActiveTitle: String,
  val serviceInactiveTitle: String,
  val serviceActiveDesc: String,
  val serviceInactiveDesc: String,
  val alwaysOnBadge: String,
  val overlayPermTitle: String,
  val overlayPermDesc: String,
  val accessibilityPermTitle: String,
  val accessibilityPermDesc: String,
  val batteryOptTitle: String,
  val batteryOptDesc: String,
  val grantedLabel: String,
  val grantActionLabel: String,
  val enableServiceBtn: String,
  val setupGuideBtn: String,
  val setupGuideTitle: String,
  val setupStep1: String,
  val setupStep2: String,
  val setupStep3: String,
  val openAccessibilitySettings: String,
  val closeLabel: String,
  val cameraLabel: String,
  val micLabel: String,
  val activeNow: String,
  val idleNow: String,
  val pausedLabel: String,
  val masterSwitchTitle: String,
  val masterSwitchDesc: String,
  val cameraLightTitle: String,
  val cameraLightDesc: String,
  val micLightTitle: String,
  val micLightDesc: String,
  val vibrateTitle: String,
  val vibrateDesc: String,
  val saveLogTitle: String,
  val saveLogDesc: String,
  val testLabTitle: String,
  val testLabSubtitle: String,
  val previewCamLed: String,
  val previewMicLed: String,
  val previewBothLed: String,
  val realCameraTest: String,
  val realMicTest: String,
  val testingHardware: String,
  val hardwareUnavailableMsg: String,
  val permissionDeniedMsg: String,
  val customizeTitle: String,
  val livePreviewLabel: String,
  val styleSectionTitle: String,
  val positionSectionTitle: String,
  val sizeLabel: String,
  val horizontalOffsetLabel: String,
  val verticalOffsetLabel: String,
  val opacityLabel: String,
  val pulseAnimTitle: String,
  val pulseAnimDesc: String,
  val cameraColorTitle: String,
  val micColorTitle: String,
  val resetDefaultsBtn: String,
  val historyTitle: String,
  val todayCameraCount: String,
  val todayMicCount: String,
  val totalEventsCount: String,
  val filterAll: String,
  val filterCamera: String,
  val filterMic: String,
  val clearAllBtn: String,
  val clearConfirmTitle: String,
  val clearConfirmBody: String,
  val confirmYes: String,
  val cancelLabel: String,
  val emptyHistoryTitle: String,
  val emptyHistoryDesc: String,
  val selfTestBadge: String,
  val durationSecondsFormat: (Long) -> String,
  val styleName: (IndicatorStyle) -> String,
  val positionName: (IndicatorPosition) -> String,
)

private val BengaliStrings =
  AppStrings(
    appName = "প্রাইভেসি ডট",
    tagline = "পুরাতন ফোনে ক্যামেরা ও মাইক ইন্ডিকেটর লাইট",
    navMonitor = "মনিটর",
    navCustomize = "কাস্টমাইজ",
    navHistory = "হিস্ট্রি",
    serviceActiveTitle = "অ্যাপ কেটে দিলেও সুরক্ষা চালু আছে",
    serviceInactiveTitle = "ব্যাকগ্রাউন্ড লাইট চালু করুন",
    serviceActiveDesc =
      "ব্যাকগ্রাউন্ড সার্ভিস চালু আছে। অ্যাপ রিসেন্ট থেকে কেটে দিলেও ক্যামেরা/মাইক খুললে লাইট জ্বলবে।",
    serviceInactiveDesc =
      "অ্যাপ কেটে দেওয়ার পরও সবসময় কাজ করতে নিচের 'Display Over Apps' বা Accessibility অন করুন।",
    alwaysOnBadge = "ALWAYS-ON",
    overlayPermTitle = "অন্যান্য অ্যাপের উপরে দেখান",
    overlayPermDesc = "অ্যাপ কেটে দিলেও স্ক্রিনের কোণায় লাইট দেখাতে এটি সবচেয়ে জরুরি",
    accessibilityPermTitle = "অ্যাক্সেসিবিলিটি (অ্যাপের নাম শনাক্ত)",
    accessibilityPermDesc = "কোন অ্যাপ ক্যামেরা/মাইক খুলল তা হিস্ট্রিতে দেখাতে সাহায্য করে",
    batteryOptTitle = "ব্যাটারি সেভার বন্ধ রাখুন",
    batteryOptDesc = "পুরাতন ফোনে সিস্টেম যেন ব্যাকগ্রাউন্ড সার্ভিস বন্ধ না করে তার জন্য 'Unrestricted' দিন",
    grantedLabel = "চালু আছে",
    grantActionLabel = "অন করুন",
    enableServiceBtn = "সার্ভিস চালু করুন",
    setupGuideBtn = "নিয়ম দেখুন",
    setupGuideTitle = "অ্যাপ কেটে দিলেও চালু রাখার নিয়ম",
    setupStep1 = "১. প্রথমে 'অন্যান্য অ্যাপের উপরে দেখান' অন করুন যাতে ব্যাকগ্রাউন্ড সার্ভিস লাইট দেখাতে পারে।",
    setupStep2 = "২. কোন অ্যাপ ক্যামেরা খুলল তা জানতে Accessibility থেকে 'Privacy Dot Indicator' অন করুন।",
    setupStep3 = "৩. ব্যাটারি সেটিংসে 'Unrestricted / Don't Optimize' দিলে ফোন রিস্টার্ট বা অ্যাপ ক্লোজ করলেও চলবে।",
    openAccessibilitySettings = "Accessibility সেটিংস খুলুন",
    closeLabel = "বন্ধ করুন",
    cameraLabel = "ক্যামেরা",
    micLabel = "মাইক্রোফোন",
    activeNow = "চালু আছে",
    idleNow = "নিরাপদ",
    pausedLabel = "বিরতি",
    masterSwitchTitle = "ইন্ডিকেটর লাইট চালু রাখুন",
    masterSwitchDesc = "সার্ভিস ও ব্যাকগ্রাউন্ড প্রোটেকশন চালু বা বিরতি দিন",
    cameraLightTitle = "ক্যামেরা লাইট (সবুজ LED)",
    cameraLightDesc = "কোনো অ্যাপ ক্যামেরা ব্যবহার করলে লাইট জ্বলবে",
    micLightTitle = "মাইক্রোফোন লাইট (কমলা LED)",
    micLightDesc = "কোনো অ্যাপ মাইক/রেকর্ডার ব্যবহার করলে লাইট জ্বলবে",
    vibrateTitle = "ভাইব্রেশন অ্যালার্ট",
    vibrateDesc = "ক্যামেরা বা মাইক চালু হলে হালকা ভাইব্রেশন দেবে",
    saveLogTitle = "অ্যাক্সেস হিস্ট্রি সংরক্ষণ",
    saveLogDesc = "কোন অ্যাপ কখন ক্যামেরা/মাইক খুলল তা ফোনে সেভ রাখবে",
    testLabTitle = "লাইভ লাইট টেস্ট",
    testLabSubtitle = "এখনই স্ক্রিনের কোণায় লাইট জ্বালিয়ে পরীক্ষা করুন",
    previewCamLed = "ক্যামেরা লাইট",
    previewMicLed = "মাইক লাইট",
    previewBothLed = "দুটো একসাথে",
    realCameraTest = "রিয়েল ক্যামেরা টেস্ট",
    realMicTest = "রিয়েল মাইক টেস্ট",
    testingHardware = "হার্ডওয়্যার পরীক্ষা চলছে...",
    hardwareUnavailableMsg = "এই ডিভাইসে রিয়েল হার্ডওয়্যার পাওয়া যায়নি, প্রিভিউ লাইট চালানো হয়েছে।",
    permissionDeniedMsg = "রিয়েল টেস্টের জন্য পারমিশন প্রয়োজন, তবে প্রিভিউ লাইট চালু করা হয়েছে।",
    customizeTitle = "লাইট ডিজাইন ও অবস্থান",
    livePreviewLabel = "লাইভ ফোন প্রিভিউ",
    styleSectionTitle = "লাইটের ধরন",
    positionSectionTitle = "স্ক্রিনের অবস্থান",
    sizeLabel = "ডটের আকার",
    horizontalOffsetLabel = "ডান-বাম দূরত্ব",
    verticalOffsetLabel = "উপর-নিচ দূরত্ব",
    opacityLabel = "উজ্জ্বলতা (Opacity)",
    pulseAnimTitle = "পালসিং গ্লো অ্যানিমেশন",
    pulseAnimDesc = "লাইট জ্বলার সময় ধীরে ধীরে জ্বলবে-নিভবে",
    cameraColorTitle = "ক্যামেরা লাইটের রঙ",
    micColorTitle = "মাইক্রোফোন লাইটের রঙ",
    resetDefaultsBtn = "ডিফল্ট সেটিংস ফিরিয়ে আনুন",
    historyTitle = "ক্যামেরা ও মাইক হিস্ট্রি",
    todayCameraCount = "আজকের ক্যামেরা",
    todayMicCount = "আজকের মাইক",
    totalEventsCount = "মোট রেকর্ড",
    filterAll = "সবগুলো",
    filterCamera = "ক্যামেরা",
    filterMic = "মাইক্রোফোন",
    clearAllBtn = "সব মুছুন",
    clearConfirmTitle = "সব হিস্ট্রি মুছে ফেলবেন?",
    clearConfirmBody = "সংরক্ষিত সব ক্যামেরা ও মাইক্রোফোন ব্যবহারের রেকর্ড স্থায়ীভাবে মুছে যাবে।",
    confirmYes = "হ্যাঁ, মুছুন",
    cancelLabel = "বাতিল",
    emptyHistoryTitle = "এখনো কোনো রেকর্ড নেই",
    emptyHistoryDesc =
      "যেকোনো অ্যাপ ক্যামেরা বা মাইক্রোফোন চালু করলে অথবা টেস্ট বাটনে চাপ দিলে এখানে তালিকা দেখা যাবে।",
    selfTestBadge = "টেস্ট",
    durationSecondsFormat = { ms ->
      val sec = (ms / 1000.0)
      if (sec < 60) String.format("%.1f সে.", sec) else "${(sec / 60).toInt()} মি."
    },
    styleName = { style ->
      when (style) {
        IndicatorStyle.DOT -> "গোল ডট"
        IndicatorStyle.PILL -> "আইকন পিল"
        IndicatorStyle.RING -> "পালস রিং"
      }
    },
    positionName = { pos ->
      when (pos) {
        IndicatorPosition.TOP_RIGHT -> "উপরে ডানে"
        IndicatorPosition.TOP_LEFT -> "উপরে বামে"
        IndicatorPosition.TOP_CENTER -> "উপরে মাঝে"
        IndicatorPosition.BOTTOM_RIGHT -> "নিচে ডানে"
        IndicatorPosition.BOTTOM_LEFT -> "নিচে বামে"
      }
    },
  )

private val EnglishStrings =
  AppStrings(
    appName = "Privacy Dot",
    tagline = "Camera & Mic LED indicators for older Android phones",
    navMonitor = "Monitor",
    navCustomize = "Style",
    navHistory = "History",
    serviceActiveTitle = "Always-On Protection Active",
    serviceInactiveTitle = "Enable Background Overlay",
    serviceActiveDesc =
      "Keep-alive service is active. Indicator lights keep working even after closing the app.",
    serviceInactiveDesc =
      "Grant 'Display Over Apps' or Accessibility below so the LED works even when closed.",
    alwaysOnBadge = "ALWAYS-ON",
    overlayPermTitle = "Display Over Other Apps",
    overlayPermDesc = "Keeps the indicator dot visible over all apps even when this app is closed",
    accessibilityPermTitle = "Accessibility (App Name Detection)",
    accessibilityPermDesc = "Optional: detects which app opened Camera/Mic for your history log",
    batteryOptTitle = "Battery Saver Exclusion",
    batteryOptDesc = "Set to Unrestricted so older phones never kill the background indicator",
    grantedLabel = "Active",
    grantActionLabel = "Allow",
    enableServiceBtn = "Enable Service",
    setupGuideBtn = "Guide",
    setupGuideTitle = "Keep Working After Closing App",
    setupStep1 = "1. Allow 'Display Over Other Apps' so our foreground service draws the LED anytime.",
    setupStep2 = "2. Optionally enable Accessibility ('Privacy Dot Indicator') to log app names.",
    setupStep3 = "3. Set Battery to 'Unrestricted' so your phone never stops the service in background.",
    openAccessibilitySettings = "Open Accessibility Settings",
    closeLabel = "Close",
    cameraLabel = "Camera",
    micLabel = "Microphone",
    activeNow = "ACTIVE",
    idleNow = "SAFE",
    pausedLabel = "PAUSED",
    masterSwitchTitle = "Enable Indicator Lights",
    masterSwitchDesc = "Control background protection and glowing indicators",
    cameraLightTitle = "Camera Light (Green LED)",
    cameraLightDesc = "Light up whenever any app opens the camera",
    micLightTitle = "Microphone Light (Amber LED)",
    micLightDesc = "Light up whenever any app uses the microphone",
    vibrateTitle = "Haptic Alert",
    vibrateDesc = "Gentle vibration pulse when Camera or Mic activates",
    saveLogTitle = "Save Access History",
    saveLogDesc = "Keep a private local log of which app accessed sensors",
    testLabTitle = "Live LED Test Lab",
    testLabSubtitle = "Trigger the corner indicator right now to preview",
    previewCamLed = "Camera LED",
    previewMicLed = "Mic LED",
    previewBothLed = "Both Active",
    realCameraTest = "Real Camera Probe",
    realMicTest = "Real Mic Probe",
    testingHardware = "Probing hardware sensor...",
    hardwareUnavailableMsg = "Physical sensor unavailable here; preview LED triggered instead.",
    permissionDeniedMsg = "Permission needed for hardware probe; showing LED preview instead.",
    customizeTitle = "Indicator Style & Position",
    livePreviewLabel = "Live Phone Preview",
    styleSectionTitle = "Indicator Style",
    positionSectionTitle = "Screen Position",
    sizeLabel = "Dot Size",
    horizontalOffsetLabel = "Horizontal Offset",
    verticalOffsetLabel = "Vertical Offset",
    opacityLabel = "Brightness / Opacity",
    pulseAnimTitle = "Breathing Pulse Glow",
    pulseAnimDesc = "Smoothly pulses the LED while hardware is active",
    cameraColorTitle = "Camera LED Color",
    micColorTitle = "Microphone LED Color",
    resetDefaultsBtn = "Reset to Defaults",
    historyTitle = "Sensor Access History",
    todayCameraCount = "Today Camera",
    todayMicCount = "Today Mic",
    totalEventsCount = "Total Logs",
    filterAll = "All",
    filterCamera = "Camera",
    filterMic = "Microphone",
    clearAllBtn = "Clear All",
    clearConfirmTitle = "Clear all access logs?",
    clearConfirmBody = "This will permanently delete all saved camera and microphone events.",
    confirmYes = "Clear Logs",
    cancelLabel = "Cancel",
    emptyHistoryTitle = "No Access Events Yet",
    emptyHistoryDesc =
      "Whenever an app opens the camera or microphone, or when you run a test, it appears here.",
    selfTestBadge = "TEST",
    durationSecondsFormat = { ms ->
      val sec = (ms / 1000.0)
      if (sec < 60) String.format("%.1fs", sec) else "${(sec / 60).toInt()}m"
    },
    styleName = { style ->
      when (style) {
        IndicatorStyle.DOT -> "Classic Dot"
        IndicatorStyle.PILL -> "Icon Pill"
        IndicatorStyle.RING -> "Pulse Ring"
      }
    },
    positionName = { pos ->
      when (pos) {
        IndicatorPosition.TOP_RIGHT -> "Top Right"
        IndicatorPosition.TOP_LEFT -> "Top Left"
        IndicatorPosition.TOP_CENTER -> "Top Center"
        IndicatorPosition.BOTTOM_RIGHT -> "Bottom Right"
        IndicatorPosition.BOTTOM_LEFT -> "Bottom Left"
      }
    },
  )

fun stringsFor(language: AppLanguage): AppStrings =
  when (language) {
    AppLanguage.BENGALI -> BengaliStrings
    AppLanguage.ENGLISH -> EnglishStrings
  }
