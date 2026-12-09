package com.example.pichaev.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * Синхронные запросы Room. В ЛР №6 вызываем их ТОЛЬКО из дочернего Thread,
 * никогда из UI-потока (Room не разрешает запросы в основном потоке).
 */
@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE login = :login LIMIT 1")
    fun findByLogin(login: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun findById(id: Long): UserEntity?

    @Query("SELECT * FROM users ORDER BY id")
    fun listUsers(): List<UserEntity>

    @Query("SELECT COUNT(*) FROM users")
    fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insert(user: UserEntity): Long

    @Query("UPDATE users SET isAdmin = 1 WHERE id = :id")
    fun grantAdmin(id: Long): Int
}
