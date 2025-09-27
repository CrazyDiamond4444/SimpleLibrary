package com.example.mobilelibraryapplication.data

import androidx.room.TypeConverter
import com.example.mobilelibraryapplication.data.user.User
import com.google.firebase.crashlytics.buildtools.reloc.com.google.common.reflect.TypeToken
import com.google.gson.Gson

// Fixed Converters class - remove duplicates and ensure consistency
class Converters {
    private val gson = Gson()

    // String List converters
    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return value?.let {
            try {
                val listType = object : TypeToken<List<String>>() {}.type
                gson.fromJson(it, listType)
            } catch (e: Exception) {
                // Handle malformed JSON
                emptyList()
            }
        }
    }

    // User List converters
    @TypeConverter
    fun fromUserList(value: List<User>?): String? {
        return value?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toUserList(value: String?): List<User>? {
        return value?.let {
            try {
                val listType = object : TypeToken<List<User>>() {}.type
                gson.fromJson(it, listType)
            } catch (e: Exception) {
                // Handle malformed JSON
                emptyList()
            }
        }
    }

    // Single User converters
    @TypeConverter
    fun fromUser(value: User?): String? {
        return value?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toUser(value: String?): User? {
        return value?.let {
            try {
                gson.fromJson(it, User::class.java)
            } catch (e: Exception) {
                // Handle malformed JSON
                null
            }
        }
    }

    // Pair List converters
    @TypeConverter
    fun fromPairList(value: List<Pair<String, Boolean>>?): String? {
        return value?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toPairList(value: String?): List<Pair<String, Boolean>>? {
        return value?.let {
            try {
                val listType = object : TypeToken<List<Pair<String, Boolean>>>() {}.type
                gson.fromJson(it, listType)
            } catch (e: Exception) {
                // Handle malformed JSON
                emptyList()
            }
        }
    }
}