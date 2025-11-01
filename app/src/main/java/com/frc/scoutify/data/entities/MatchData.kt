package com.frc.scoutify.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "match_data",
    foreignKeys = [
        ForeignKey(
            entity = Match::class,
            parentColumns = ["matchId"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("matchId")]
)
data class MatchData(
    @PrimaryKey(autoGenerate = true)
    val dataId: Long = 0,
    val matchId: Long,

    // Autonomous Period
    val autoHighGoals: Int = 0,
    val autoMidGoals: Int = 0,
    val autoLowGoals: Int = 0,
    val autoMobility: Boolean = false,
    val autoNotes: String = "",

    // Teleoperated Period
    val teleopHighGoals: Int = 0,
    val teleopMidGoals: Int = 0,
    val teleopLowGoals: Int = 0,
    val teleopFloorPickups: Int = 0,
    val teleopHumanPlayerPickups: Int = 0,
    val defenseRating: Int = 0, // 0-5 scale
    val defendedRating: Int = 0, // 0-5 scale

    // Endgame
    val endgameStatus: String = "None", // None, Failed, Parked, Climbed, Harmony
    val trapScoring: Int = 0,

    // Post-Match
    val overallRating: Int = 0, // 1-5 stars
    val brokeDown: Boolean = false,
    val disabled: Boolean = false,
    val fouls: Int = 0,
    val techFouls: Int = 0,
    val yellowCard: Boolean = false,
    val redCard: Boolean = false,
    val notes: String = "",
    val photoPath: String = ""
)
