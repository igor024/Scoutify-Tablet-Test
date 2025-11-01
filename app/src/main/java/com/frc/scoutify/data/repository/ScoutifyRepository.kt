package com.frc.scoutify.data.repository

import com.frc.scoutify.data.dao.MatchDao
import com.frc.scoutify.data.dao.MatchDataDao
import com.frc.scoutify.data.dao.UserDao
import com.frc.scoutify.data.entities.Match
import com.frc.scoutify.data.entities.MatchData
import com.frc.scoutify.data.entities.MatchWithData
import com.frc.scoutify.data.entities.User
import kotlinx.coroutines.flow.Flow

class ScoutifyRepository(
    private val userDao: UserDao,
    private val matchDao: MatchDao,
    private val matchDataDao: MatchDataDao
) {
    // User operations
    fun getAllUsers(): Flow<List<User>> = userDao.getAllUsers()

    suspend fun getUserById(userId: Long): User? = userDao.getUserById(userId)

    suspend fun getUserByCredentials(username: String, teamNumber: String): User? =
        userDao.getUserByCredentials(username, teamNumber)

    suspend fun insertUser(user: User): Long = userDao.insertUser(user)

    suspend fun updateUser(user: User) = userDao.updateUser(user)

    suspend fun deleteUser(user: User) = userDao.deleteUser(user)

    // Match operations
    fun getAllMatchesWithData(): Flow<List<MatchWithData>> = matchDao.getAllMatchesWithData()

    suspend fun getMatchWithData(matchId: Long): MatchWithData? = matchDao.getMatchWithData(matchId)

    fun getMatchesByTeam(teamNumber: String): Flow<List<MatchWithData>> =
        matchDao.getMatchesByTeam(teamNumber)

    fun getMatchesByUser(userId: Long): Flow<List<MatchWithData>> = matchDao.getMatchesByUser(userId)

    fun getDraftMatches(): Flow<List<MatchWithData>> = matchDao.getDraftMatches()

    suspend fun getMatch(matchId: Long): Match? = matchDao.getMatch(matchId)

    suspend fun insertMatch(match: Match): Long = matchDao.insertMatch(match)

    suspend fun updateMatch(match: Match) = matchDao.updateMatch(match)

    suspend fun deleteMatch(match: Match) = matchDao.deleteMatch(match)

    suspend fun deleteMatchById(matchId: Long) = matchDao.deleteMatchById(matchId)

    suspend fun getMatchCount(): Int = matchDao.getMatchCount()

    suspend fun getUniqueTeamCount(): Int = matchDao.getUniqueTeamCount()

    // MatchData operations
    suspend fun getMatchData(matchId: Long): MatchData? = matchDataDao.getMatchData(matchId)

    suspend fun insertMatchData(matchData: MatchData): Long = matchDataDao.insertMatchData(matchData)

    suspend fun updateMatchData(matchData: MatchData) = matchDataDao.updateMatchData(matchData)

    suspend fun deleteMatchData(matchData: MatchData) = matchDataDao.deleteMatchData(matchData)

    suspend fun deleteMatchDataByMatchId(matchId: Long) = matchDataDao.deleteMatchDataByMatchId(matchId)

    // Analytics
    suspend fun getAverageAutoScoreForTeam(teamNumber: String): Double? =
        matchDataDao.getAverageAutoScoreForTeam(teamNumber)

    suspend fun getAverageTeleopScoreForTeam(teamNumber: String): Double? =
        matchDataDao.getAverageTeleopScoreForTeam(teamNumber)

    suspend fun getAverageRatingForTeam(teamNumber: String): Double? =
        matchDataDao.getAverageRatingForTeam(teamNumber)

    // Combined operations
    suspend fun saveCompleteMatch(match: Match, matchData: MatchData): Long {
        val matchId = insertMatch(match)
        insertMatchData(matchData.copy(matchId = matchId))
        return matchId
    }

    suspend fun updateCompleteMatch(match: Match, matchData: MatchData) {
        updateMatch(match)
        updateMatchData(matchData)
    }

    suspend fun deleteCompleteMatch(matchId: Long) {
        deleteMatchDataByMatchId(matchId)
        deleteMatchById(matchId)
    }
}
