package com.example.greentime.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.greentime.domain.model.AppLimit
import com.example.greentime.domain.model.LimitType
import com.example.greentime.domain.model.LimitUnit
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import jakarta.inject.Singleton
import org.json.JSONArray
import org.json.JSONObject

@Singleton
class AppLimitDataSource @Inject constructor(
    @ApplicationContext context: Context
) {
    private val preferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getLimits(): List<AppLimit> {
        val json = preferences.getString(KEY_LIMITS, "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val id = item.optString("id")
                    if (id.isBlank()) continue

                    add(
                        AppLimit(
                            id = id,
                            packageName = item.optString("packageName"),
                            appName = item.optString("appName"),
                            type = runCatching {
                                LimitType.valueOf(item.optString("type", LimitType.BLOCK.name))
                            }.getOrDefault(LimitType.BLOCK),
                            thresholdValue = item.optDouble("thresholdValue", 1.0).toFloat(),
                            thresholdUnit = runCatching {
                                LimitUnit.valueOf(
                                    item.optString("thresholdUnit", LimitUnit.HOURS.name)
                                )
                            }.getOrDefault(LimitUnit.HOURS),
                            isEnabled = item.optBoolean("isEnabled", true)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveLimits(limits: List<AppLimit>) {
        val array = JSONArray()
        limits.forEach { limit ->
            array.put(
                JSONObject()
                    .put("id", limit.id)
                    .put("packageName", limit.packageName)
                    .put("appName", limit.appName)
                    .put("type", limit.type.name)
                    .put("thresholdValue", limit.thresholdValue)
                    .put("thresholdUnit", limit.thresholdUnit.name)
                    .put("isEnabled", limit.isEnabled)
            )
        }
        preferences.edit().putString(KEY_LIMITS, array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "green_time_limits"
        private const val KEY_LIMITS = "app_limits"
    }
}
