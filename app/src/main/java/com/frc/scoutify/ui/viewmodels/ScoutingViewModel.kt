package com.frc.scoutify.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.frc.scoutify.data.entities.Match
import com.frc.scoutify.data.entities.MatchData
import com.frc.scoutify.data.entities.MatchWithData
import com.frc.scoutify.data.repository.ScoutifyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ScoutingViewModel(
    private val repository: ScoutifyRepository
) : ViewModel() {

    private val _scoutingState = MutableStateFlow(ScoutingFormState())
    val scoutingState: StateFlow<ScoutingFormState> = _scoutingState.asStateFlow()

    private val _saveState = MutableStateFlow<SaveState>(SaveState.Idle)
    val saveState: StateFlow<SaveState> = _saveState.asStateFlow()

    fun loadMatch(matchId: Long) {
        viewModelScope.launch {
            val matchWithData = repository.getMatchWithData(matchId)
            matchWithData?.let {
                _scoutingState.value = ScoutingFormState(
                    matchId = it.match.matchId,
                    matchNumber = it.match.matchNumber,
                    teamNumber = it.match.teamNumberScouted,
                    allianceColor = it.match.allianceColor,
                    startingPosition = it.match.startingPosition,
                    robotName = it.match.robotName,
                    isComplete = it.match.isComplete,

                    // Auto
                    autoHighGoals = it.matchData?.autoHighGoals ?: 0,
                    autoMidGoals = it.matchData?.autoMidGoals ?: 0,
                    autoLowGoals = it.matchData?.autoLowGoals ?: 0,
                    autoMobility = it.matchData?.autoMobility ?: false,
                    autoNotes = it.matchData?.autoNotes ?: "",

                    // Teleop
                    teleopHighGoals = it.matchData?.teleopHighGoals ?: 0,
                    teleopMidGoals = it.matchData?.teleopMidGoals ?: 0,
                    teleopLowGoals = it.matchData?.teleopLowGoals ?: 0,
                    teleopFloorPickups = it.matchData?.teleopFloorPickups ?: 0,
                    teleopHumanPlayerPickups = it.matchData?.teleopHumanPlayerPickups ?: 0,
                    defenseRating = it.matchData?.defenseRating ?: 0,
                    defendedRating = it.matchData?.defendedRating ?: 0,

                    // Endgame
                    endgameStatus = it.matchData?.endgameStatus ?: "None",
                    trapScoring = it.matchData?.trapScoring ?: 0,

                    // Post-match
                    overallRating = it.matchData?.overallRating ?: 0,
                    brokeDown = it.matchData?.brokeDown ?: false,
                    disabled = it.matchData?.disabled ?: false,
                    fouls = it.matchData?.fouls ?: 0,
                    techFouls = it.matchData?.techFouls ?: 0,
                    yellowCard = it.matchData?.yellowCard ?: false,
                    redCard = it.matchData?.redCard ?: false,
                    notes = it.matchData?.notes ?: "",
                    photoPath = it.matchData?.photoPath ?: ""
                )
            }
        }
    }

    fun updateFormState(updater: (ScoutingFormState) -> ScoutingFormState) {
        _scoutingState.value = updater(_scoutingState.value)
    }

    fun saveMatch(userId: Long, isComplete: Boolean = false) {
        val state = _scoutingState.value

        if (state.matchNumber == 0 || state.teamNumber.isBlank()) {
            _saveState.value = SaveState.Error("Match number and team number are required")
            return
        }

        viewModelScope.launch {
            try {
                _saveState.value = SaveState.Saving

                val match = Match(
                    matchId = state.matchId,
                    userId = userId,
                    matchNumber = state.matchNumber,
                    teamNumberScouted = state.teamNumber,
                    allianceColor = state.allianceColor,
                    startingPosition = state.startingPosition,
                    robotName = state.robotName,
                    isComplete = isComplete
                )

                val matchData = MatchData(
                    dataId = 0,
                    matchId = state.matchId,
                    autoHighGoals = state.autoHighGoals,
                    autoMidGoals = state.autoMidGoals,
                    autoLowGoals = state.autoLowGoals,
                    autoMobility = state.autoMobility,
                    autoNotes = state.autoNotes,
                    teleopHighGoals = state.teleopHighGoals,
                    teleopMidGoals = state.teleopMidGoals,
                    teleopLowGoals = state.teleopLowGoals,
                    teleopFloorPickups = state.teleopFloorPickups,
                    teleopHumanPlayerPickups = state.teleopHumanPlayerPickups,
                    defenseRating = state.defenseRating,
                    defendedRating = state.defendedRating,
                    endgameStatus = state.endgameStatus,
                    trapScoring = state.trapScoring,
                    overallRating = state.overallRating,
                    brokeDown = state.brokeDown,
                    disabled = state.disabled,
                    fouls = state.fouls,
                    techFouls = state.techFouls,
                    yellowCard = state.yellowCard,
                    redCard = state.redCard,
                    notes = state.notes,
                    photoPath = state.photoPath
                )

                if (state.matchId == 0L) {
                    repository.saveCompleteMatch(match, matchData)
                } else {
                    repository.updateCompleteMatch(match, matchData)
                }

                _saveState.value = SaveState.Success
            } catch (e: Exception) {
                _saveState.value = SaveState.Error(e.message ?: "Failed to save match")
            }
        }
    }

    fun resetForm() {
        _scoutingState.value = ScoutingFormState()
        _saveState.value = SaveState.Idle
    }

    fun resetSaveState() {
        _saveState.value = SaveState.Idle
    }
}

data class ScoutingFormState(
    val matchId: Long = 0,
    val matchNumber: Int = 0,
    val teamNumber: String = "",
    val allianceColor: String = "Red",
    val startingPosition: Int = 1,
    val robotName: String = "",
    val isComplete: Boolean = false,

    // Auto
    val autoHighGoals: Int = 0,
    val autoMidGoals: Int = 0,
    val autoLowGoals: Int = 0,
    val autoMobility: Boolean = false,
    val autoNotes: String = "",

    // Teleop
    val teleopHighGoals: Int = 0,
    val teleopMidGoals: Int = 0,
    val teleopLowGoals: Int = 0,
    val teleopFloorPickups: Int = 0,
    val teleopHumanPlayerPickups: Int = 0,
    val defenseRating: Int = 0,
    val defendedRating: Int = 0,

    // Endgame
    val endgameStatus: String = "None",
    val trapScoring: Int = 0,

    // Post-match
    val overallRating: Int = 0,
    val brokeDown: Boolean = false,
    val disabled: Boolean = false,
    val fouls: Int = 0,
    val techFouls: Int = 0,
    val yellowCard: Boolean = false,
    val redCard: Boolean = false,
    val notes: String = "",
    val photoPath: String = ""
)

sealed class SaveState {
    object Idle : SaveState()
    object Saving : SaveState()
    object Success : SaveState()
    data class Error(val message: String) : SaveState()
}
