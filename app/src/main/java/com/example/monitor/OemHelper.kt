package com.example.monitor

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.data.AppLanguage

enum class OemBrand(val displayName: String) {
  TRANSSION("Tecno / Infinix / itel"),
  XIAOMI("Xiaomi / Redmi / POCO"),
  OPPO_REALME("Oppo / Realme / OnePlus"),
  VIVO("Vivo / iQOO"),
  SAMSUNG("Samsung"),
  HUAWEI("Huawei / Honor"),
  OTHER("Android"),
}

data class OemGuideInfo(
  val brand: OemBrand,
  val osSkin: String,
  val stepsBn: List<String>,
  val stepsEn: List<String>,
)

object OemHelper {

  fun detectCurrentBrand(): OemBrand {
    val raw = "${Build.MANUFACTURER} ${Build.BRAND}".lowercase()
    return when {
      raw.contains("tecno") || raw.contains("infinix") || raw.contains("itel") || raw.contains("transsion") ->
        OemBrand.TRANSSION
      raw.contains("xiaomi") || raw.contains("redmi") || raw.contains("poco") -> OemBrand.XIAOMI
      raw.contains("oppo") || raw.contains("realme") || raw.contains("oneplus") -> OemBrand.OPPO_REALME
      raw.contains("vivo") || raw.contains("iqoo") -> OemBrand.VIVO
      raw.contains("samsung") -> OemBrand.SAMSUNG
      raw.contains("huawei") || raw.contains("honor") -> OemBrand.HUAWEI
      else -> OemBrand.OTHER
    }
  }

  fun guideFor(brand: OemBrand): OemGuideInfo =
    when (brand) {
      OemBrand.TRANSSION ->
        OemGuideInfo(
          brand = brand,
          osSkin = "HiOS / XOS / itelOS",
          stepsBn =
            listOf(
              "১. Phone Master → Toolbox / App Management → Auto-start Management-এ গিয়ে Privacy Dot অন করুন।",
              "২. Settings → Power Marathon / Battery Lab → Background Settings-এ Privacy Dot-কে 'Unrestricted / Don't Optimize' দিন।",
              "৩. Recent Apps (মাল্টিটাস্ক) থেকে Privacy Dot কার্ডটি নিচে টেনে Lock (তালা) আইকন চালু করুন।",
              "৪. Apps → Privacy Dot → Display Over Other Apps এবং Notifications দুটিই Allow রাখুন।",
            ),
          stepsEn =
            listOf(
              "1. Open Phone Master → Toolbox / App Management → Auto-start Management and turn ON Privacy Dot.",
              "2. Go to Settings → Power Marathon / Battery Lab and allow Privacy Dot to run unrestricted in background.",
              "3. In Recent Apps, pull down / tap menu on Privacy Dot and tap Lock so it is never cleared.",
              "4. Confirm Display Over Other Apps and Notifications are both allowed in App Info.",
            ),
        )
      OemBrand.XIAOMI ->
        OemGuideInfo(
          brand = brand,
          osSkin = "MIUI / HyperOS",
          stepsBn =
            listOf(
              "১. App Info → Autostart (অটোস্টার্ট) অন করুন।",
              "২. Battery Saver → No Restrictions নির্বাচন করুন।",
              "৩. Other Permissions → 'Display pop-up windows while running in the background' Allow করুন।",
              "৪. Recent Apps থেকে Privacy Dot চেপে ধরে Lock (তালা) করে রাখুন।",
            ),
          stepsEn =
            listOf(
              "1. App Info → enable Autostart for Privacy Dot.",
              "2. Battery Saver → select 'No restrictions'.",
              "3. Other Permissions → allow 'Display pop-up windows while running in the background'.",
              "4. Long-press Privacy Dot in Recent Apps and tap Lock.",
            ),
        )
      OemBrand.OPPO_REALME ->
        OemGuideInfo(
          brand = brand,
          osSkin = "ColorOS / RealmeUI / OxygenOS",
          stepsBn =
            listOf(
              "১. App Info → Battery Usage → Allow Background Activity & Allow Auto-launch অন করুন।",
              "২. Phone Manager → Privacy / Startup Manager-এ Privacy Dot Allow করুন।",
              "৩. Recent Apps-এ থ্রি-ডট মেনু থেকে Privacy Dot Lock করুন।",
            ),
          stepsEn =
            listOf(
              "1. App Info → Battery Usage → enable Allow Background Activity and Allow Auto-launch.",
              "2. Phone Manager → Startup Manager → allow Privacy Dot.",
              "3. In Recent Apps, tap the menu on Privacy Dot and select Lock.",
            ),
        )
      OemBrand.VIVO ->
        OemGuideInfo(
          brand = brand,
          osSkin = "FuntouchOS / OriginOS",
          stepsBn =
            listOf(
              "১. Settings → Apps → Privacy Dot → Battery → Background Power Consumption → Unrestricted দিন।",
              "২. iManager → App Manager → Autostart Manager → Privacy Dot অন করুন।",
              "৩. Recent Apps থেকে নিচে টেনে Privacy Dot Lock করে রাখুন।",
            ),
          stepsEn =
            listOf(
              "1. Settings → Apps → Privacy Dot → Battery → enable Unrestricted background usage.",
              "2. iManager → App Manager → Autostart → enable Privacy Dot.",
              "3. Pull down Privacy Dot in Recent Apps and tap Lock.",
            ),
        )
      OemBrand.SAMSUNG ->
        OemGuideInfo(
          brand = brand,
          osSkin = "One UI",
          stepsBn =
            listOf(
              "১. Settings → Apps → Privacy Dot → Battery → Unrestricted দিন।",
              "২. Device Care → Battery → Background usage limits → Never sleeping apps-এ Privacy Dot যুক্ত করুন।",
              "৩. Accessibility ও Display Over Other Apps পারমিশন চালু রাখুন।",
            ),
          stepsEn =
            listOf(
              "1. Settings → Apps → Privacy Dot → Battery → choose Unrestricted.",
              "2. Device Care → Battery → Background usage limits → add Privacy Dot to 'Never sleeping apps'.",
              "3. Keep Accessibility and Appear on Top enabled.",
            ),
        )
      OemBrand.HUAWEI ->
        OemGuideInfo(
          brand = brand,
          osSkin = "EMUI / MagicOS",
          stepsBn =
            listOf(
              "১. Settings → Battery → App launch → Privacy Dot-এ Automatic বন্ধ করে Manage Manually দিন।",
              "২. Auto-launch, Secondary launch ও Run in background তিনটিই অন করুন।",
              "৩. Recent Apps থেকে Privacy Dot নিচে টেনে Lock করুন।",
            ),
          stepsEn =
            listOf(
              "1. Settings → Battery → App launch → switch Privacy Dot to Manage Manually.",
              "2. Turn ON Auto-launch, Secondary launch, and Run in background.",
              "3. Pull down Privacy Dot in Recent Apps to lock it.",
            ),
        )
      OemBrand.OTHER ->
        OemGuideInfo(
          brand = brand,
          osSkin = "Standard Android",
          stepsBn =
            listOf(
              "১. App Info → Battery → Unrestricted / Don't Optimize নির্বাচন করুন।",
              "২. Display Over Other Apps ও Accessibility (Privacy Dot Indicator) চালু রাখুন।",
              "৩. নোটিফিকেশন প্যানেলে Privacy Dot Quick Settings টাইল যোগ করে রাখুন।",
            ),
          stepsEn =
            listOf(
              "1. App Info → Battery → set to Unrestricted / Don't Optimize.",
              "2. Keep Display Over Other Apps and Accessibility enabled.",
              "3. Add the Privacy Dot Quick Settings tile for easy toggling.",
            ),
        )
    }

  fun stepsFor(brand: OemBrand, language: AppLanguage): List<String> {
    val info = guideFor(brand)
    return if (language == AppLanguage.BENGALI) info.stepsBn else info.stepsEn
  }

  /**
   * Attempts to open the manufacturer's real Auto-Start / Background Power Manager screen.
   * Safely falls back to App Details Settings if the OEM renamed or removed that activity.
   */
  fun openOemAutoStartSettings(context: Context, brand: OemBrand = detectCurrentBrand()): Boolean {
    val candidates =
      when (brand) {
        OemBrand.TRANSSION ->
          listOf(
            ComponentName(
              "com.transsion.phonemaster",
              "com.cyin.himgr.autostart.AutoStartActivity",
            ),
            ComponentName(
              "com.transsion.phonemaster",
              "com.transsion.phonemaster.main.MainActivity",
            ),
            ComponentName(
              "com.transsion.powercenter",
              "com.transsion.powercenter.MainActivity",
            ),
            ComponentName(
              "com.transsion.phonemanager",
              "com.itel.autobootmanager.activity.AutoBootMgrActivity",
            ),
          )
        OemBrand.XIAOMI ->
          listOf(
            ComponentName(
              "com.miui.securitycenter",
              "com.miui.permcenter.autostart.AutoStartManagementActivity",
            ),
            ComponentName(
              "com.miui.powerkeeper",
              "com.miui.powerkeeper.ui.HiddenAppsConfigActivity",
            ),
          )
        OemBrand.OPPO_REALME ->
          listOf(
            ComponentName(
              "com.coloros.safecenter",
              "com.coloros.safecenter.permission.startup.StartupAppListActivity",
            ),
            ComponentName(
              "com.coloros.safecenter",
              "com.coloros.safecenter.startupapp.StartupAppListActivity",
            ),
            ComponentName(
              "com.oppo.safe",
              "com.oppo.safe.permission.startup.StartupAppListActivity",
            ),
          )
        OemBrand.VIVO ->
          listOf(
            ComponentName(
              "com.iqoo.secure",
              "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity",
            ),
            ComponentName(
              "com.iqoo.secure",
              "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager",
            ),
            ComponentName(
              "com.vivo.permissionmanager",
              "com.vivo.permissionmanager.activity.BgStartUpManagerActivity",
            ),
          )
        OemBrand.SAMSUNG ->
          listOf(
            ComponentName(
              "com.samsung.android.lool",
              "com.samsung.android.sm.battery.ui.BatteryActivity",
            ),
            ComponentName(
              "com.samsung.android.sm_cn",
              "com.samsung.android.sm.ui.battery.BatteryActivity",
            ),
          )
        OemBrand.HUAWEI ->
          listOf(
            ComponentName(
              "com.huawei.systemmanager",
              "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity",
            ),
            ComponentName(
              "com.huawei.systemmanager",
              "com.huawei.systemmanager.optimize.process.ProtectActivity",
            ),
          )
        OemBrand.OTHER -> emptyList()
      }

    for (component in candidates) {
      val intent =
        Intent().apply {
          setComponent(component)
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      try {
        if (context.packageManager.resolveActivity(intent, 0) != null) {
          context.startActivity(intent)
          return true
        }
      } catch (_: Throwable) {}
    }

    // Fallback: open Battery Optimization or App Info screen cleanly
    return try {
      context.startActivity(
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}"),
          )
          .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
      )
      true
    } catch (_: Throwable) {
      false
    }
  }
}
