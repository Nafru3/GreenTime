package com.example.greentime.data.local

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.app.usage.UsageStatsManager
import android.content.Context
import android.util.Log
import com.example.greentime.MainActivity
import com.example.greentime.domain.model.LimitType
import com.example.greentime.domain.model.LimitUnit
import com.example.greentime.domain.model.AppCategory
import com.example.greentime.domain.model.ImpactCalculator
import com.example.greentime.domain.model.TimeRange
import com.example.greentime.domain.repository.AppLimitRepository
import com.example.greentime.domain.repository.LimitNotificationRepository
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

@AndroidEntryPoint
class AppLimitAccessibilityService : AccessibilityService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val packagesBeingChecked = ConcurrentHashMap.newKeySet<String>()

    @Inject
    lateinit var limitRepository: AppLimitRepository

    @Inject
    lateinit var notificationRepository: LimitNotificationRepository

    @Inject
    lateinit var networkStatsDataSource: NetworkStatsDataSource

    @Inject
    lateinit var installedAppsDataSource: InstalledAppsDataSource

    @Inject
    lateinit var impactCalculator: ImpactCalculator

    private val usageStats by lazy {
        getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val packageName = event?.packageName?.toString() ?: return
        if (packageName == packageNameOfThisApp()) return
        if (!packagesBeingChecked.add(packageName)) return

        serviceScope.launch {
            try {
                checkLimit(packageName)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(TAG, "Impossible de vérifier la limite pour $packageName.", exception)
            } finally {
                packagesBeingChecked.remove(packageName)
            }
        }
    }

    private suspend fun checkLimit(packageName: String) {
        val limit = limitRepository.getLimits().firstOrNull {
            it.packageName == packageName && it.isEnabled
        } ?: return

        val range = TimeRange.today()
        val foregroundMs = usageStats
            .queryAndAggregateUsageStats(range.startMs, range.endMs)[packageName]
            ?.totalTimeInForeground
            ?: 0L

        val exceeded = when (limit.thresholdUnit) {
            LimitUnit.HOURS -> foregroundMs > limit.thresholdValue * MILLIS_PER_HOUR
            LimitUnit.GRAMS_CO2 -> {
                val app = installedAppsDataSource.getInstalledApp(packageName) ?: return
                val bytesByUid = networkStatsDataSource.wifiBytesByUid(range).toMutableMap()
                networkStatsDataSource.mobileBytesByUid(range).forEach { (uid, bytes) ->
                    bytesByUid.merge(uid, bytes, Long::plus)
                }
                val impact = impactCalculator.calculate(
                    foregroundTimeMs = foregroundMs,
                    totalBytes = bytesByUid[app.uid] ?: 0L,
                    category = app.category
                )
                impact.co2Kg * GRAMS_PER_KILOGRAM > limit.thresholdValue
            }
        }

        if (!exceeded) return
        withContext(Dispatchers.Main.immediate) {
            if (limit.type == LimitType.BLOCK) {
                notificationRepository.showBlockedNotification(limit)
                performGlobalAction(GLOBAL_ACTION_HOME)
                startActivity(
                    Intent(this@AppLimitAccessibilityService, MainActivity::class.java).apply {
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

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun packageNameOfThisApp(): String = packageName

    companion object {
        private const val TAG = "AppLimitAccessibility"
        private const val MILLIS_PER_HOUR = 3_600_000L
        private const val GRAMS_PER_KILOGRAM = 1000.0
        const val EXTRA_BLOCKED_PACKAGE = "blocked_package"
    }
}
