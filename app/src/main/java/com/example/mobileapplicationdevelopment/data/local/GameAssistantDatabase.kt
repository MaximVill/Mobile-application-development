package com.example.mobileapplicationdevelopment.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Local Room database for caching games, deals, news, and giveaways for offline access.
 */
@Database(
    entities = [
        GameEntity::class,
        DealEntity::class,
        NewsEntity::class,
        GiveawayEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GameAssistantDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
    abstract fun dealDao(): DealDao
    abstract fun newsDao(): NewsDao
    abstract fun giveawayDao(): GiveawayDao

    companion object {
        @Volatile
        private var instance: GameAssistantDatabase? = null

        fun getDatabase(context: Context): GameAssistantDatabase {
            return instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    GameAssistantDatabase::class.java,
                    "game_assistant_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
