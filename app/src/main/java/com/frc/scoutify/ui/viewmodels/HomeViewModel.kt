package com.frc.scoutify.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.frc.scoutify.data.entities.MatchWithData
import com.frc.scoutify.data.repository.ScoutifyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: ScoutifyRepository
) : ViewModel() {

    private val _matchCount = MutableStateFlow(0)
    val matchCount: StateFlow<Int> = _matchCount.asStateFlow()

    private val _teamCount = MutableStateFlow(0)
    val teamCount: StateFlow<Int> = _teamCount.asStateFlow()

    private val _recentMatches = MutableStateFlow<List<MatchWithData>>(emptyList())
    val recentMatches: StateFlow<List<MatchWithData>> = _recentMatches.asStateFlow()

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            _matchCount.value = repository.getMatchCount()
            _teamCount.value = repository.getUniqueTeamCount()

            repository.getAllMatchesWithData().collect { matches ->
                _recentMatches.value = matches.take(5)
            }
        }
    }

    fun deleteMatch(matchId: Long) {
        viewModelScope.launch {
            repository.deleteCompleteMatch(matchId)
            loadDashboardData()
        }
    }
}
