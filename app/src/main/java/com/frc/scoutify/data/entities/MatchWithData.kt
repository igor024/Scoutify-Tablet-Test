package com.frc.scoutify.data.entities

import androidx.room.Embedded
import androidx.room.Relation

data class MatchWithData(
    @Embedded val match: Match,
    @Relation(
        parentColumn = "matchId",
        entityColumn = "matchId"
    )
    val matchData: MatchData?
)

data class CompleteMatchData(
    @Embedded val match: Match,
    @Relation(
        parentColumn = "matchId",
        entityColumn = "matchId"
    )
    val matchData: MatchData?,
    @Relation(
        parentColumn = "userId",
        entityColumn = "userId"
    )
    val user: User
)
