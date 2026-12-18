package com.example.greentime.domain.repository

import com.example.greentime.domain.model.AppLimit

interface LimitNotificationRepository {
    fun showLimitNotification(limit: AppLimit)
    fun showBlockedNotification(limit: AppLimit)
}
