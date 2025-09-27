package com.example.mobilelibraryapplication.data.user

import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {
    fun getAllUsers(): Flow<List<User>> = userDao.getAllUsers()

    fun getUserById(id: Int): User = userDao.getUserById(id)
    suspend fun insertUser(user: User) = userDao.insertUser(user)

    suspend fun deleteUser(user: User) = userDao.deleteUser(user)
    suspend fun updateUser(id: Int, name: String, picture: String, issuedBooks: List<Pair<String, Boolean>>) =
        userDao.updateUser(id, name, picture, issuedBooks)

    suspend fun updateIssuedBooks(id: Int, issuedBooks: List<Pair<String, Boolean>>) =
        userDao.updateIssuedBooks(id, issuedBooks)

}