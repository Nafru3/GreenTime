package com.example.greentime.data.remote

import android.content.Context
import com.example.greentime.domain.model.SocialAccount
import com.example.greentime.domain.model.SocialProfile
import com.example.greentime.domain.repository.SocialRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class FirebaseSocialRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) : SocialRepository {

    override fun isSignedIn(): Boolean = auth().currentUser != null

    override suspend fun currentAccount(): SocialAccount? {
        val firebaseAuth = auth()
        val user = firebaseAuth.currentUser ?: return null
        val profile = firestore().collection(USERS).document(user.uid).get().await()
        val username = profile.getString("username")
            ?: throw IllegalStateException("Le profil Firebase de ce compte est incomplet.")
        return SocialAccount(user.uid, username)
    }

    override suspend fun createAccount(
        email: String,
        password: String,
        username: String
    ): SocialAccount {
        val trimmedUsername = username.trim()
        val normalizedUsername = trimmedUsername.lowercase(Locale.ROOT)
        require(USERNAME_PATTERN.matches(normalizedUsername)) {
            "Le nom d'utilisateur doit contenir 3 à 20 lettres, chiffres ou traits de soulignement."
        }
        val database = firestore()
        val user = auth().createUserWithEmailAndPassword(email.trim(), password).await().user
            ?: throw IllegalStateException("Firebase n'a pas retourné de compte utilisateur.")
        try {
            val userReference = database.collection(USERS).document(user.uid)
            val usernameReference = database.collection(USERNAMES).document(normalizedUsername)
            database.runTransaction { transaction ->
                check(!transaction.get(usernameReference).exists()) {
                    "Ce nom d'utilisateur est déjà utilisé."
                }
                transaction.set(
                    userReference,
                    mapOf(
                        "username" to trimmedUsername,
                        "usernameNormalized" to normalizedUsername,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                transaction.set(usernameReference, mapOf("uid" to user.uid))
                null
            }.await()
        } catch (error: Exception) {
            try {
                user.delete().await()
            } catch (cleanupError: Exception) {
                error.addSuppressed(cleanupError)
            }
            throw error
        }
        return SocialAccount(user.uid, trimmedUsername)
    }

    override suspend fun signIn(email: String, password: String): SocialAccount {
        auth().signInWithEmailAndPassword(email.trim(), password).await()
        return currentAccount()
            ?: throw IllegalStateException("La connexion Firebase n'a pas créé de session.")
    }

    override fun signOut() {
        auth().signOut()
    }

    override suspend fun publishImpact(
        account: SocialAccount,
        co2Kg: Double,
        waterLiters: Double,
        energyKwh: Double,
        treeDays: Double
    ) {
        firestore()
            .collection(DAILY_IMPACTS)
            .document(todayKey())
            .collection(SCORES)
            .document(account.uid)
            .set(
                mapOf(
                    "uid" to account.uid,
                    "username" to account.username,
                    "co2Kg" to co2Kg,
                    "waterLiters" to waterLiters,
                    "energyKwh" to energyKwh,
                    "treeDays" to treeDays,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            .await()
    }

    override suspend fun globalRanking(): List<SocialProfile> =
        firestore()
            .collection(DAILY_IMPACTS)
            .document(todayKey())
            .collection(SCORES)
            .orderBy("co2Kg", Query.Direction.ASCENDING)
            .limit(LEADERBOARD_SIZE)
            .get()
            .await()
            .documents
            .mapNotNull { it.toSocialProfile() }

    override suspend fun friendsRanking(account: SocialAccount): List<SocialProfile> {
        val database = firestore()
        val friendIds = database.collection(USERS)
            .document(account.uid)
            .collection(FRIENDS)
            .get()
            .await()
            .documents
            .map { it.id }
            .plus(account.uid)
            .distinct()

        val scores = friendIds.mapNotNull { uid ->
            database.collection(DAILY_IMPACTS)
                .document(todayKey())
                .collection(SCORES)
                .document(uid)
                .get()
                .await()
                .toSocialProfile()
        }
        return scores.sortedBy { it.co2Kg }
    }

    override suspend fun addFriend(account: SocialAccount, username: String) {
        val normalizedUsername = username.trim().removePrefix("@").lowercase(Locale.ROOT)
        require(normalizedUsername.isNotBlank()) { "Saisissez un nom d'utilisateur." }
        val database = firestore()
        val matches = database.collection(USERS)
            .whereEqualTo("usernameNormalized", normalizedUsername)
            .limit(1)
            .get()
            .await()
        val friend = matches.documents.firstOrNull()
            ?: throw IllegalArgumentException("Aucun compte ne correspond à ce nom d'utilisateur.")
        require(friend.id != account.uid) { "Vous ne pouvez pas vous ajouter vous-même." }
        val friendReference = database.collection(USERS)
            .document(account.uid)
            .collection(FRIENDS)
            .document(friend.id)
        if (!friendReference.get().await().exists()) {
            friendReference.set(mapOf("createdAt" to FieldValue.serverTimestamp())).await()
        }
    }

    private fun auth(): FirebaseAuth {
        ensureFirebaseConfigured()
        return FirebaseAuth.getInstance()
    }

    private fun firestore(): FirebaseFirestore {
        ensureFirebaseConfigured()
        return FirebaseFirestore.getInstance()
    }

    private fun ensureFirebaseConfigured() {
        if (FirebaseApp.getApps(context).isEmpty() && FirebaseApp.initializeApp(context) == null) {
            throw IllegalStateException(
                "Firebase n'est pas configuré. Ajoutez app/google-services.json et suivez FIREBASE_SETUP.md."
            )
        }
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toSocialProfile(): SocialProfile? {
        val username = getString("username") ?: return null
        return SocialProfile(
            uid = getString("uid") ?: id,
            username = username,
            co2Kg = getDouble("co2Kg") ?: 0.0,
            waterLiters = getDouble("waterLiters") ?: 0.0,
            energyKwh = getDouble("energyKwh") ?: 0.0,
            treeDays = getDouble("treeDays") ?: 0.0
        )
    }

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date())

    private companion object {
        const val USERS = "users"
        const val FRIENDS = "friends"
        const val USERNAMES = "usernames"
        const val DAILY_IMPACTS = "dailyImpacts"
        const val SCORES = "scores"
        const val LEADERBOARD_SIZE = 50L
        val USERNAME_PATTERN = Regex("^[a-z0-9_]{3,20}$")
    }
}
