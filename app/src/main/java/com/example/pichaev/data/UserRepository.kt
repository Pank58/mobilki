package com.example.pichaev.data

import android.content.Context

data class RegistrationData(
    val login: String,
    val password: String,
    val fio: String,
    val email: String,
    val phone: String,
    val birthDate: String,
    val gender: String,
    val avatar: Int
)

enum class RegisterResult { REGISTERED, LOGIN_TAKEN }

/**
 * Методы синхронные. Запускаются из ThreadTask (в фоне), а не из Compose/UI.
 * Сохраняем бизнес-логику и таблицу из ЛР №5.
 */
class UserRepository(
    private val db: AppDatabase,
    context: Context
) {
    private val dao = db.userDao()
    private val appContext = context.applicationContext

    fun register(data: RegistrationData): RegisterResult {
        DbDelay.pause(appContext)
        return db.runInTransaction<RegisterResult> {
            val login = data.login.trim()
            if (dao.findByLogin(login) != null) {
                return@runInTransaction RegisterResult.LOGIN_TAKEN
            }

            val firstUser = dao.countUsers() == 0
            val (hash, salt) = PasswordHasher.hash(data.password)
            dao.insert(
                UserEntity(
                    login = login,
                    passwordHash = hash,
                    passwordSalt = salt,
                    fio = data.fio,
                    email = data.email,
                    phone = data.phone,
                    birthDate = data.birthDate,
                    gender = data.gender,
                    avatar = data.avatar,
                    isAdmin = firstUser
                )
            )
            RegisterResult.REGISTERED
        }
    }

    fun signIn(login: String, password: String): UserEntity? {
        DbDelay.pause(appContext)
        val user = dao.findByLogin(login.trim()) ?: return null
        return if (PasswordHasher.verify(
                password, user.passwordHash, user.passwordSalt
            )
        ) user else null
    }

    fun findUser(id: Long): UserEntity? {
        DbDelay.pause(appContext)
        return dao.findById(id)
    }

    /** Возвращает null при отсутствии прав, либо список (в т.ч. пустой). */
    fun listUsersForAdmin(currentUserId: Long): List<UserEntity>? {
        DbDelay.pause(appContext)
        return db.runInTransaction<List<UserEntity>?> {
            if (dao.findById(currentUserId)?.isAdmin != true) null
            else dao.listUsers()
        }
    }

    fun makeAdmin(currentUserId: Long, targetUserId: Long): Boolean {
        DbDelay.pause(appContext)
        return db.runInTransaction<Boolean> {
            val currentUser = dao.findById(currentUserId)
            if (currentUser?.isAdmin != true) return@runInTransaction false
            if (dao.findById(targetUserId) == null) return@runInTransaction false
            dao.grantAdmin(targetUserId) > 0
        }
    }
}
