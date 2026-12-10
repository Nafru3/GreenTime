package com.example.greentime.data.local

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.app.usage.UsageStatsManager
import android.content.Context
import com.example.greentime.MainActivity
import com.example.greentime.domain.model.LimitType
import com.example.greentime.domain.model.LimitUnit
import com.example.greentime.domain.model.AppCategory
import com.example.greentime.domain.model.ImpactCalculator
import com.example.greentime.domain.model.ImpactFactors
import com.example.greentime.domain.model.TimeRange
import com.example.greentime.domain.repository.AppLimitRepository
import com.example.greentime.domain.repository.LimitNotificationRepository
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject

@AndroidEntryPoint
class AppLimitAccessibilityService : AccessibilityService() {
    @Inject
    lateinit var limitRepository: AppLimitRepository

    @Inject
    lateinit var notificationRepository: LimitNotificationRepository

    private val usageStats by lazy {
        getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val packageName = event?.packageName?.toString() ?: return
        if (packageName == packageNameOfThisApp()) return

        val limit = limitRepository.getLimits().firstOrNull {
            it.packageName == packageName && it.isEnabled
        } ?: return

        val range = TimeRange.today()
        val foregroundMs = usageStats
            .queryAndAggregateUsageStats(range.startMs, range.endMs)[packageName]
            ?.totalTimeInForeground
            ?: 0L

        val exceeded = if (limit.thresholdUnit == LimitUnit.HOURS) {
            foregroundMs > limit.thresholdValue * 3_600_000L
        } else {
            val usage = NetworkStatsDataSource(applicationContext)
                .wifiBytesByUid(range)
                .toMutableMap()
                .apply {
                    NetworkStatsDataSource(applicationContext).mobileBytesByUid(range).forEach {
                        merge(it.key, it.value, Long::plus)
                    }
                }
            val uid = try {
                packageManager.getApplicationInfo(packageName, 0).uid
            } catch (_: Exception) {
                -1
            }
            val bytes = usage[uid] ?: 0L
            val impact = ImpactCalculator().calculate(
                foregroundMs,
                bytes,
                AppCategory.OTHER,
                ImpactFactors()
            )
            impact.co2Kg * 1000.0 > limit.thresholdValue
        }

        if (exceeded) {
            if (limit.type == LimitType.BLOCK) {
                notificationRepository.showBlockedNotification(limit)
                performGlobalAction(GLOBAL_ACTION_HOME)
                startActivity(
                    Intent(this, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        putExtra(EXTRA_BLOCKED_PACKAGE, packageName)
                    }
                )
            } else {
                notificationRepository.showLimitNotification(limit)
            }
        }
    }

    override fun onInterrupt() = Unit

    private fun packageNameOfThisApp(): String = packageName

    companion object {
        const val EXTRA_BLOCKED_PACKAGE = "blocked_package"
    }
}
