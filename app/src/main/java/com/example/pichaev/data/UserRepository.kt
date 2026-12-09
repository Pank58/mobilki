
package com.example.pichaev.data

import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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

enum class RegisterResult {
    REGISTERED,
    LOGIN_TAKEN
}

class UserRepository(private val db: AppDatabase) {
    private val dao = db.userDao()

    suspend fun register(data: RegistrationData): RegisterResult =
        withContext(Dispatchers.IO) {
            db.withTransaction {
                val login = data.login.trim()

                if (dao.findByLogin(login) != null) {
                    return@withTransaction RegisterResult.LOGIN_TAKEN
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

    suspend fun signIn(login: String, password: String): UserEntity? =
        withContext(Dispatchers.IO) {
            val user = dao.findByLogin(login.trim())
                ?: return@withContext null

            if (PasswordHasher.verify(
                    password,
                    user.passwordHash,
                    user.passwordSalt
                )
            ) user else null
        }

    suspend fun findUser(id: Long): UserEntity? =
        dao.findById(id)


    suspend fun makeAdmin(
        currentUserId: Long,
        targetUserId: Long
    ): Boolean = withContext(Dispatchers.IO) {
        db.withTransaction {
            val currentUser = dao.findById(currentUserId)

            if (currentUser?.isAdmin != true) {
                return@withTransaction false
            }

            if (dao.findById(targetUserId) == null) {
                return@withTransaction false
            }

            dao.grantAdmin(targetUserId) > 0
        }
    }

}
