package com.example.greentime.views.social

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.greentime.domain.model.EnvironmentalImpact
import com.example.greentime.domain.model.ImpactCalculator
import com.example.greentime.domain.model.ImpactFactors
import com.example.greentime.domain.model.SocialAccount
import com.example.greentime.domain.model.SocialProfile
import com.example.greentime.domain.model.TimeRange
import com.example.greentime.domain.repository.AppRepository
import com.example.greentime.domain.repository.SocialRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SocialUiState(
    val account: SocialAccount? = null,
    val todayImpact: EnvironmentalImpact = EnvironmentalImpact.ZERO,
    val globalRanking: List<SocialProfile> = emptyList(),
    val friendsRanking: List<SocialProfile> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

@HiltViewModel
class SocialViewModel @Inject constructor(
    private val appRepository: AppRepository,
    private val socialRepository: SocialRepository,
    private val calculator: ImpactCalculator
) : ViewModel() {

    private val _state = MutableStateFlow(SocialUiState())
    val state = _state.asStateFlow()

    private val factors = ImpactFactors()

    init {
        refresh()
    }

    fun refresh() = viewModelScope.launch {
        _state.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
        try {
            val impact = calculateTodayImpact()
            val account = socialRepository.currentAccount()
            if (account == null) {
                _state.update {
                    it.copy(
                        account = null,
                        todayImpact = impact,
                        globalRanking = emptyList(),
                        friendsRanking = emptyList(),
                        isLoading = false
                    )
                }
                return@launch
            }
            _state.update { it.copy(account = account) }
            loadRankings(account, impact)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            showError(error)
        }
    }

    fun createAccount(email: String, password: String, username: String) = viewModelScope.launch {
        authenticate {
            socialRepository.createAccount(email, password, username)
        }
    }

    fun signIn(email: String, password: String) = viewModelScope.launch {
        authenticate {
            socialRepository.signIn(email, password)
        }
    }

    fun signOut() {
        try {
            socialRepository.signOut()
            _state.update {
                it.copy(
                    account = null,
                    globalRanking = emptyList(),
                    friendsRanking = emptyList(),
                    errorMessage = null,
                    infoMessage = "Vous êtes déconnecté."
                )
            }
        } catch (error: Exception) {
            showError(error)
        }
    }

    fun addFriend(username: String) = viewModelScope.launch {
        val account = _state.value.account ?: return@launch
        _state.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
        try {
            socialRepository.addFriend(account, username)
            loadRankings(account, calculateTodayImpact())
            _state.update { it.copy(infoMessage = "@${username.trim().removePrefix("@")} ajouté à vos contacts.") }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            showError(error)
        }
    }

    private suspend fun authenticate(action: suspend () -> SocialAccount) {
        _state.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
        try {
            val account = action()
            _state.update { it.copy(account = account) }
            loadRankings(account, calculateTodayImpact())
            _state.update { it.copy(infoMessage = "Bienvenue, @${account.username} !") }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            showError(error)
        }
    }

    private suspend fun loadRankings(account: SocialAccount, impact: EnvironmentalImpact) {
        socialRepository.publishImpact(
            account = account,
            co2Kg = impact.co2Kg,
            waterLiters = impact.waterLiters,
            energyKwh = impact.energyKwh,
            treeDays = impact.treeDays
        )
        val global = socialRepository.globalRanking()
        val friends = socialRepository.friendsRanking(account)
        _state.update {
            it.copy(
                account = account,
                todayImpact = impact,
                globalRanking = global,
                friendsRanking = friends,
                isLoading = false,
                errorMessage = null
            )
        }
    }

    private suspend fun calculateTodayImpact(): EnvironmentalImpact {
        val today = TimeRange.today()
        return appRepository.getAppsWithUsage(today).fold(EnvironmentalImpact.ZERO) { total, item ->
            total + calculator.calculate(
                foregroundTimeMs = item.usage.foregroundTimeMs,
                totalBytes = item.usage.totalBytes,
                category = item.app.category,
                f = factors
            )
        }
    }

    private fun showError(error: Exception) {
        _state.update {
            it.copy(
                isLoading = false,
                errorMessage = error.message ?: "Une erreur est survenue. Réessayez."
            )
        }
    }
}
