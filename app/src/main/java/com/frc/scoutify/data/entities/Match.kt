package com.frc.scoutify.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "matches",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId")]
)
data class Match(
    @PrimaryKey(autoGenerate = true)
    val matchId: Long = 0,
    val userId: Long,
    val matchNumber: Int,
    val teamNumberScouted: String,
    val allianceColor: String, // "Red" or "Blue"
    val startingPosition: Int = 0, // 1, 2, 3, or 4
    val robotName: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isComplete: Boolean = false
)
