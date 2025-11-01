package com.frc.scoutify.utils

import com.frc.scoutify.data.entities.MatchWithData
import com.google.gson.Gson
import com.google.gson.GsonBuilder

object DataExporter {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    fun exportToJson(matches: List<MatchWithData>): String {
        val exportData = ExportData(
            version = "1.0",
            exportDate = System.currentTimeMillis(),
            matchCount = matches.size,
            matches = matches.map { matchWithData ->
                ExportMatch(
                    matchId = matchWithData.match.matchId,
                    matchNumber = matchWithData.match.matchNumber,
                    teamNumber = matchWithData.match.teamNumberScouted,
                    allianceColor = matchWithData.match.allianceColor,
                    startingPosition = matchWithData.match.startingPosition,
                    robotName = matchWithData.match.robotName,
                    timestamp = matchWithData.match.timestamp,
                    isComplete = matchWithData.match.isComplete,
                    data = matchWithData.matchData?.let {
                        ExportMatchData(
                            autoHighGoals = it.autoHighGoals,
                            autoMidGoals = it.autoMidGoals,
                            autoLowGoals = it.autoLowGoals,
                            autoMobility = it.autoMobility,
                            autoNotes = it.autoNotes,
                            teleopHighGoals = it.teleopHighGoals,
                            teleopMidGoals = it.teleopMidGoals,
                            teleopLowGoals = it.teleopLowGoals,
                            teleopFloorPickups = it.teleopFloorPickups,
                            teleopHumanPlayerPickups = it.teleopHumanPlayerPickups,
                            defenseRating = it.defenseRating,
                            defendedRating = it.defendedRating,
                            endgameStatus = it.endgameStatus,
                            trapScoring = it.trapScoring,
                            overallRating = it.overallRating,
                            brokeDown = it.brokeDown,
                            disabled = it.disabled,
                            fouls = it.fouls,
                            techFouls = it.techFouls,
                            yellowCard = it.yellowCard,
                            redCard = it.redCard,
                            notes = it.notes
                        )
                    }
                )
            }
        )
        return gson.toJson(exportData)
    }

    fun exportToCsv(matches: List<MatchWithData>): String {
        val header = "Match Number,Team Number,Alliance,Starting Position,Robot Name," +
                "Auto High,Auto Mid,Auto Low,Auto Mobility," +
                "Teleop High,Teleop Mid,Teleop Low,Floor Pickups,HP Pickups," +
                "Defense Rating,Defended Rating,Endgame Status,Trap Scoring," +
                "Overall Rating,Broke Down,Disabled,Fouls,Tech Fouls,Yellow Card,Red Card," +
                "Auto Notes,Notes,Timestamp"

        val rows = matches.map { matchWithData ->
            val match = matchWithData.match
            val data = matchWithData.matchData

            listOf(
                match.matchNumber,
                match.teamNumberScouted,
                match.allianceColor,
                match.startingPosition,
                match.robotName,
                data?.autoHighGoals ?: 0,
                data?.autoMidGoals ?: 0,
                data?.autoLowGoals ?: 0,
                data?.autoMobility ?: false,
                data?.teleopHighGoals ?: 0,
                data?.teleopMidGoals ?: 0,
                data?.teleopLowGoals ?: 0,
                data?.teleopFloorPickups ?: 0,
                data?.teleopHumanPlayerPickups ?: 0,
                data?.defenseRating ?: 0,
                data?.defendedRating ?: 0,
                data?.endgameStatus ?: "",
                data?.trapScoring ?: 0,
                data?.overallRating ?: 0,
                data?.brokeDown ?: false,
                data?.disabled ?: false,
                data?.fouls ?: 0,
                data?.techFouls ?: 0,
                data?.yellowCard ?: false,
                data?.redCard ?: false,
                "\"${data?.autoNotes?.replace("\"", "\"\"") ?: ""}\"",
                "\"${data?.notes?.replace("\"", "\"\"") ?: ""}\"",
                match.timestamp
            ).joinToString(",")
        }

        return "$header\n${rows.joinToString("\n")}"
    }
}

data class ExportData(
    val version: String,
    val exportDate: Long,
    val matchCount: Int,
    val matches: List<ExportMatch>
)

data class ExportMatch(
    val matchId: Long,
    val matchNumber: Int,
    val teamNumber: String,
    val allianceColor: String,
    val startingPosition: Int,
    val robotName: String,
    val timestamp: Long,
    val isComplete: Boolean,
    val data: ExportMatchData?
)

data class ExportMatchData(
    val autoHighGoals: Int,
    val autoMidGoals: Int,
    val autoLowGoals: Int,
    val autoMobility: Boolean,
    val autoNotes: String,
    val teleopHighGoals: Int,
    val teleopMidGoals: Int,
    val teleopLowGoals: Int,
    val teleopFloorPickups: Int,
    val teleopHumanPlayerPickups: Int,
    val defenseRating: Int,
    val defendedRating: Int,
    val endgameStatus: String,
    val trapScoring: Int,
    val overallRating: Int,
    val brokeDown: Boolean,
    val disabled: Boolean,
    val fouls: Int,
    val techFouls: Int,
    val yellowCard: Boolean,
    val redCard: Boolean,
    val notes: String
)
