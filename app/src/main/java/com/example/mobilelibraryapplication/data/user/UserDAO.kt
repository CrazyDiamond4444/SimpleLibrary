package com.example.mobilelibraryapplication.data.user

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE id = :id")
    fun getUserById(id: Int): User

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    @Query("UPDATE users SET name = :name, picture = :picture, issuedBooks = :issuedBooks WHERE id = :id")
    suspend fun updateUser(id: Int, name: String, picture: String, issuedBooks: List<Pair<String, Boolean>>)

    @Query("UPDATE users SET issuedBooks = :issuedBooks WHERE id = :id")
    suspend fun updateIssuedBooks(id: Int, issuedBooks: List<Pair<String, Boolean>>)
}

@Entity(tableName = "users")
data class User(
    @ColumnInfo(name = "name") val name: String?,
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "picture") val pic: String?,
    @ColumnInfo(name = "issuedBooks") val issuedBooks: List<Pair<String, Boolean>>? = null
)