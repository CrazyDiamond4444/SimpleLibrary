package com.example.mobilelibraryapplication.data.book

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import com.example.mobilelibraryapplication.data.user.User
import kotlinx.coroutines.flow.Flow

// Fixed DAO - make parameter types consistent
@Dao
interface BookDao {

    @Query("SELECT * FROM books")
    fun getAllBooks(): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE id = :id")
    fun getBookById(id: Int): Book

    @Query("SELECT * FROM books WHERE title LIKE :title")
    suspend fun findByTitle(title: String): Book

    @Query("SELECT * FROM books WHERE author LIKE :author")
    suspend fun findByAuthor(author: String): Book

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBook(book: Book)

    @Delete
    suspend fun deleteBook(book: Book)

    @Query("UPDATE books SET title = :title, bookedUsers = :bookedUsers, author = :author, available = :available, bookedBy = :bookedBy WHERE id = :id")
    suspend fun updateBook(id: Int, title: String, author: String, bookedUsers: List<User>, available: Boolean, bookedBy: User)

    @Query("UPDATE books SET available = :available WHERE id = :id")
    suspend fun updateBookAvailability(id: Int, available: Boolean)

    @Query("UPDATE books SET bookedBy = :bookedBy WHERE id = :id")
    suspend fun updateIssuedUser(id: Int, bookedBy: String)

    // Fixed: Changed parameter type to List<User> to match the entity
    @Query("UPDATE books SET bookedUsers = :bookedUsers WHERE id = :id")
    suspend fun updateBookBookedUsers(id: Int, bookedUsers: List<User>)
}
@Entity(tableName = "books")
data class Book(
    @ColumnInfo(name = "title") val title: String = "",
    @ColumnInfo(name = "author") val author: String = "",
    @ColumnInfo(name = "bookedUsers") val bookedUsers: List<User> = emptyList(),
    @ColumnInfo(name = "bookedBy") val bookedBy: User? = null,
    @ColumnInfo(name = "available") val available: Boolean = true,
    @PrimaryKey(autoGenerate = true) val id: Int = 0
)




