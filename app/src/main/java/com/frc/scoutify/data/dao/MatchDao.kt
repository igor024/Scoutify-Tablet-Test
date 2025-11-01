package com.frc.scoutify.data.dao

import androidx.room.*
import com.frc.scoutify.data.entities.CompleteMatchData
import com.frc.scoutify.data.entities.Match
import com.frc.scoutify.data.entities.MatchWithData
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Transaction
    @Query("SELECT * FROM matches ORDER BY matchNumber DESC, timestamp DESC")
    fun getAllMatchesWithData(): Flow<List<MatchWithData>>

    @Transaction
    @Query("SELECT * FROM matches WHERE matchId = :matchId")
    suspend fun getMatchWithData(matchId: Long): MatchWithData?

    @Transaction
    @Query("SELECT * FROM matches WHERE teamNumberScouted = :teamNumber ORDER BY matchNumber")
    fun getMatchesByTeam(teamNumber: String): Flow<List<MatchWithData>>

    @Transaction
    @Query("SELECT * FROM matches WHERE userId = :userId ORDER BY matchNumber DESC")
    fun getMatchesByUser(userId: Long): Flow<List<MatchWithData>>

    @Transaction
    @Query("SELECT * FROM matches WHERE isComplete = 0 ORDER BY timestamp DESC")
    fun getDraftMatches(): Flow<List<MatchWithData>>

    @Query("SELECT * FROM matches WHERE matchId = :matchId")
    suspend fun getMatch(matchId: Long): Match?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: Match): Long

    @Update
    suspend fun updateMatch(match: Match)

    @Delete
    suspend fun deleteMatch(match: Match)

    @Query("DELETE FROM matches WHERE matchId = :matchId")
    suspend fun deleteMatchById(matchId: Long)

    @Query("DELETE FROM matches")
    suspend fun deleteAllMatches()

    @Query("SELECT COUNT(*) FROM matches")
    suspend fun getMatchCount(): Int

    @Query("SELECT COUNT(DISTINCT teamNumberScouted) FROM matches")
    suspend fun getUniqueTeamCount(): Int
}
