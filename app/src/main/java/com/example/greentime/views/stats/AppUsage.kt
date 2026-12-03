package com.example.greentime.views.stats

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
//import com.example.greentime.domain.model.AppUsage
import com.example.greentime.domain.model.TimeRange

data class AppUsage(
    val packageName: String,
    val appName: String,
    val timeInMillis: Long
)

fun getAppUsageForDays(context: Context, numberOfDays: Int): List<List<AppUsage>> {
    val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    val pm = context.packageManager
    val installedApps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        .associate { it.packageName to pm.getApplicationLabel(it).toString() }

    val today = TimeRange.today()
    val dayMs = 24L * 3_600_000L
    val result = mutableListOf<List<AppUsage>>()

    for (i in 0 until numberOfDays) {
        val startMs = if (i == 0) today.startMs else today.startMs - i * dayMs
        val endMs = if (i == 0) System.currentTimeMillis() else today.startMs - (i - 1) * dayMs

        val statsMap = usageStatsManager.queryAndAggregateUsageStats(startMs, endMs)

        val dayUsages = installedApps.mapNotNull { (packageName, appName) ->
            val time = statsMap[packageName]?.totalTimeInForeground ?: 0L
            if (time > 0) {
                AppUsage(
                    packageName = packageName,

                    appName = appName,
                    timeInMillis = time
                )
            } else null
        }.sortedByDescending { it.timeInMillis }

        result.add(dayUsages)
    }

    return result
}
