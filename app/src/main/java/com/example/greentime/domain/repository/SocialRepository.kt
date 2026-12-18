package com.example.greentime.domain.repository

import com.example.greentime.domain.model.SocialAccount
import com.example.greentime.domain.model.SocialProfile

interface SocialRepository {
    fun isSignedIn(): Boolean
    suspend fun currentAccount(): SocialAccount?
    suspend fun createAccount(email: String, password: String, username: String): SocialAccount
    suspend fun signIn(email: String, password: String): SocialAccount
    fun signOut()
    suspend fun publishImpact(account: SocialAccount, co2Kg: Double, waterLiters: Double, energyKwh: Double, treeDays: Double)
    suspend fun globalRanking(): List<SocialProfile>
    suspend fun friendsRanking(account: SocialAccount): List<SocialProfile>
    suspend fun addFriend(account: SocialAccount, username: String)
}
