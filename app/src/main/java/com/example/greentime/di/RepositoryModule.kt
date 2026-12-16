package com.example.greentime.di

import com.example.greentime.domain.repository.AppRepositoryImpl
import com.example.greentime.domain.repository.AppRepository
import com.example.greentime.domain.repository.AppLimitRepository
import com.example.greentime.domain.repository.AppLimitRepositoryImpl
import com.example.greentime.data.remote.FirebaseSocialRepository
import com.example.greentime.domain.repository.SocialRepository
import com.example.greentime.domain.repository.LimitNotificationRepository
import com.example.greentime.data.local.LimitNotificationRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindAppRepository(impl: AppRepositoryImpl): AppRepository

    @Binds
    abstract fun bindAppLimitRepository(impl: AppLimitRepositoryImpl): AppLimitRepository

    @Binds
    abstract fun bindSocialRepository(impl: FirebaseSocialRepository): SocialRepository

    @Binds
    abstract fun bindLimitNotificationRepository(
        impl: LimitNotificationRepositoryImpl
    ): LimitNotificationRepository
}