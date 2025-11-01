package com.frc.scoutify.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.frc.scoutify.data.dao.MatchDao
import com.frc.scoutify.data.dao.MatchDataDao
import com.frc.scoutify.data.dao.UserDao
import com.frc.scoutify.data.entities.Match
import com.frc.scoutify.data.entities.MatchData
import com.frc.scoutify.data.entities.User

@Database(
    entities = [User::class, Match::class, MatchData::class],
    version = 1,
    exportSchema = false
)
abstract class ScoutifyDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun matchDao(): MatchDao
    abstract fun matchDataDao(): MatchDataDao

    companion object {
        @Volatile
        private var INSTANCE: ScoutifyDatabase? = null

        fun getDatabase(context: Context): ScoutifyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ScoutifyDatabase::class.java,
                    "scoutify_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
