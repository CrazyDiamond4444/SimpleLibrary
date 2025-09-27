package com.example.mobilelibraryapplication.data.book

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mobilelibraryapplication.data.user.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

// Updated ViewModel to match the repository changes
class BookViewModel(private val bookRepository: BookRepository) : ViewModel() {
    val books: Flow<List<Book>> = bookRepository.getAllBooks()

    fun insertBook(book: Book) {
        viewModelScope.launch {
            bookRepository.insertBook(book)
        }
    }

    fun deleteBook(book: Book) {
        viewModelScope.launch {
            bookRepository.deleteBook(book)
        }
    }

    fun updateBook(book: Book) {
        viewModelScope.launch {
            bookRepository.updateBook(
                book.id,
                book.title ?: "",
                book.author ?: "",
                book.bookedUsers ?: emptyList(),
                book.available ?: true,
                book.bookedBy ?: User("", 0, "", listOf())
            )
        }
    }

    fun updateBookAvailability(id: Int, available: Boolean) {
        viewModelScope.launch {
            bookRepository.updateBookAvailability(id, available)
        }
    }

    // Fixed: Changed parameter type to List<User>
    fun updateBookBookedUsers(id: Int, bookedUsers: List<User>) {
        viewModelScope.launch {
            bookRepository.updateBookBookedUsers(id, bookedUsers)
        }
    }

    fun updateIssuedUser(id: Int, issuedUser: String) {
        viewModelScope.launch {
            bookRepository.updateIssuedUser(id, issuedUser)
        }
    }

    fun getBookWithId(id: Int): Book {
        return bookRepository.getBookById(id)
    }
}

class BookViewModelFactory(private val bookRepository: BookRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BookViewModel(bookRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}