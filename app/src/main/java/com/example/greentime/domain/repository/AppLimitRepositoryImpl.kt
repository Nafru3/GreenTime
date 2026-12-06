package com.example.greentime.domain.repository

import com.example.greentime.data.local.AppLimitDataSource
import com.example.greentime.domain.model.AppLimit
import jakarta.inject.Inject
import jakarta.inject.Singleton

@Singleton
class AppLimitRepositoryImpl @Inject constructor(
    private val dataSource: AppLimitDataSource
) : AppLimitRepository {
    override fun getLimits(): List<AppLimit> = dataSource.getLimits()

    override fun saveLimit(limit: AppLimit) {
        val limits = getLimits()
            .filterNot { it.id == limit.id } + limit
        dataSource.saveLimits(limits)
    }

    override fun deleteLimit(limitId: String) {
        dataSource.saveLimits(getLimits().filterNot { it.id == limitId })
    }

    override fun saveLimits(limits: List<AppLimit>) {
        dataSource.saveLimits(limits)
    }
}
