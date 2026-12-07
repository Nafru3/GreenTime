package com.example.greentime.domain.repository

import com.example.greentime.domain.model.AppLimit

interface AppLimitRepository {
    fun getLimits(): List<AppLimit>
    fun saveLimit(limit: AppLimit)
    fun deleteLimit(limitId: String)
    fun saveLimits(limits: List<AppLimit>)
}
