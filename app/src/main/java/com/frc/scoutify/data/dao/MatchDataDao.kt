package com.frc.scoutify.data.dao

import androidx.room.*
import com.frc.scoutify.data.entities.MatchData
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDataDao {
    @Query("SELECT * FROM match_data WHERE matchId = :matchId")
    suspend fun getMatchData(matchId: Long): MatchData?

    @Query("SELECT * FROM match_data WHERE dataId = :dataId")
    suspend fun getMatchDataById(dataId: Long): MatchData?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatchData(matchData: MatchData): Long

    @Update
    suspend fun updateMatchData(matchData: MatchData)

    @Delete
    suspend fun deleteMatchData(matchData: MatchData)

    @Query("DELETE FROM match_data WHERE matchId = :matchId")
    suspend fun deleteMatchDataByMatchId(matchId: Long)

    @Query("DELETE FROM match_data")
    suspend fun deleteAllMatchData()

    // Analytics queries
    @Query("""
        SELECT AVG(autoHighGoals + autoMidGoals + autoLowGoals)
        FROM match_data
        INNER JOIN matches ON match_data.matchId = matches.matchId
        WHERE matches.teamNumberScouted = :teamNumber
    """)
    suspend fun getAverageAutoScoreForTeam(teamNumber: String): Double?

    @Query("""
        SELECT AVG(teleopHighGoals + teleopMidGoals + teleopLowGoals)
        FROM match_data
        INNER JOIN matches ON match_data.matchId = matches.matchId
        WHERE matches.teamNumberScouted = :teamNumber
    """)
    suspend fun getAverageTeleopScoreForTeam(teamNumber: String): Double?

    @Query("""
        SELECT AVG(overallRating)
        FROM match_data
        INNER JOIN matches ON match_data.matchId = matches.matchId
        WHERE matches.teamNumberScouted = :teamNumber
    """)
    suspend fun getAverageRatingForTeam(teamNumber: String): Double?
}
