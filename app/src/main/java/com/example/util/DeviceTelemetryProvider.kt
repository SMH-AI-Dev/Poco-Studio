package com.example.util

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import com.example.model.DeviceTelemetry
import com.example.ui.components.toPersianDigits
import java.util.Calendar

object DeviceTelemetryProvider {

    fun read(context: Context): DeviceTelemetry {
        val batteryStatus = try {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        } catch (_: Exception) {
            null
        }
        val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: 82
        val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 82
        val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val (ramUsedPct, ramTotalGb) = try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val mi = ActivityManager.MemoryInfo()
            am.getMemoryInfo(mi)
            val total = mi.totalMem.coerceAtLeast(1L)
            val used = (total - mi.availMem).coerceAtLeast(0L)
            ((used * 100L) / total).toInt() to (total / (1024f * 1024f * 1024f))
        } catch (_: Exception) {
            46 to 8.0f
        }

        val (freeGb, totalGb) = try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val free = stat.availableBlocksLong * stat.blockSizeLong
            val total = stat.blockCountLong * stat.blockSizeLong
            (free / (1024f * 1024f * 1024f)) to (total / (1024f * 1024f * 1024f))
        } catch (_: Exception) {
            64f to 128f
        }

        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val timeText = toPersianDigits(String.format("%02d:%02d", hour, minute))
        val jalali = gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        val jalaliText = toPersianDigits(String.format("%04d/%02d/%02d", jalali[0], jalali[1], jalali[2]))

        return DeviceTelemetry(
            batteryPct = batteryPct.coerceIn(0, 100),
            isCharging = isCharging,
            ramUsedPct = ramUsedPct.coerceIn(0, 100),
            ramTotalGb = ramTotalGb,
            storageFreeGb = freeGb,
            storageTotalGb = totalGb,
            androidVersion = "Android ${Build.VERSION.RELEASE}",
            jalaliDateFa = jalaliText,
            timeText = timeText
        )
    }

    private fun gregorianToJalali(gy: Int, gm: Int, gd: Int): IntArray {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return intArrayOf(jy, jm, jd)
    }
}
