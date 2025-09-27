package com.example.mobilelibraryapplication.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.mobilelibraryapplication.data.book.Book
import com.example.mobilelibraryapplication.data.book.BookDao
import com.example.mobilelibraryapplication.data.Converters
import com.example.mobilelibraryapplication.data.user.User
import com.example.mobilelibraryapplication.data.user.UserDao

@Database(entities = [Book::class, User::class], version = 5, exportSchema = false)
@androidx.room.TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun BookDao(): BookDao
    abstract fun UserDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: android.content.Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .fallbackToDestructiveMigration(false)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
