package com.streamz.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [LocalStream::class, Favorite::class],
    version = 1,
    exportSchema = false
)
abstract class StreamzDatabase : RoomDatabase() {
    
    abstract fun streamDao(): StreamDao
    abstract fun favoriteDao(): FavoriteDao
    
    companion object {
        @Volatile
        private var INSTANCE: StreamzDatabase? = null
        
        fun getDatabase(context: Context): StreamzDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StreamzDatabase::class.java,
                    "streamz_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
