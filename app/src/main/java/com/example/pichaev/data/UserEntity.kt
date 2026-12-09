package com.example.pichaev.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Модель строки таблицы users.
 * Уникальный login нужен, чтобы невозможно было создать двух
 * пользователей с одинаковым логином.
 */
@Entity(tableName = "users", indices = [Index(value = ["login"], unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val login: String,
    val passwordHash: String,
    val passwordSalt: String,
    val fio: String,
    val email: String,
    val phone: String,
    val birthDate: String,
    val gender: String,
    val avatar: Int,
    val isAdmin: Boolean = false
)
