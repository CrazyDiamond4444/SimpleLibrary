package com.example.mobilelibraryapplication.data.book

import com.example.mobilelibraryapplication.data.user.User
import kotlinx.coroutines.flow.Flow

// Updated Repository to match the fixed DAO
class BookRepository(private val bookDao: BookDao) {

    fun getAllBooks(): Flow<List<Book>> = bookDao.getAllBooks()

    fun getBookById(id: Int): Book = bookDao.getBookById(id)

    suspend fun insertBook(book: Book) = bookDao.insertBook(book)

    suspend fun findByTitle(name: String): Book = bookDao.findByTitle(name)

    suspend fun deleteBook(book: Book) = bookDao.deleteBook(book)

    suspend fun updateBook(
        id: Int,
        title: String,
        author: String,
        bookedUsers: List<User>,
        available: Boolean,
        bookedBy: User
    ) = bookDao.updateBook(id, title, author, bookedUsers, available, bookedBy)

    suspend fun updateBookAvailability(id: Int, available: Boolean) =
        bookDao.updateBookAvailability(id, available)

    // Fixed: Changed parameter type to List<User>
    suspend fun updateBookBookedUsers(id: Int, bookedUsers: List<User>) =
        bookDao.updateBookBookedUsers(id, bookedUsers)

    suspend fun updateIssuedUser(id: Int, bookedBy: String) =
        bookDao.updateIssuedUser(id, bookedBy)
}