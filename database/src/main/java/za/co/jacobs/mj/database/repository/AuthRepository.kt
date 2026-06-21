package za.co.jacobs.mj.database.repository

import za.co.jacobs.mj.database.dao.UserDao
import za.co.jacobs.mj.database.model.User
import za.co.jacobs.mj.database.util.PasswordHasher
import javax.inject.Inject

/** Outcome of a registration attempt. */
sealed interface RegisterResult {
    /** Account created; [user] is the freshly stored record. */
    data class Success(val user: User) : RegisterResult

    /** Registration failed (e.g. username/email already taken); [message] is user-facing. */
    data class Failure(val message: String) : RegisterResult
}

/** Outcome of a login attempt. */
sealed interface LoginResult {
    /** Credentials valid; [user] is the authenticated account. */
    data class Success(val user: User) : LoginResult

    /** Username unknown or password incorrect. */
    data object InvalidCredentials : LoginResult
}

/**
 * Authentication operations (registration and login) against the local user store.
 *
 * All functions are `suspend` one-shot writes/reads. Passwords are salted-and-hashed here so the
 * rest of the app never handles plain-text credentials.
 */
interface AuthRepository {

    /**
     * Registers a new "owner" account.
     *
     * @return [RegisterResult.Success] with the stored user, or [RegisterResult.Failure] when the
     *         username or e-mail is already in use.
     */
    suspend fun register(username: String, name: String, email: String, password: String): RegisterResult

    /**
     * Verifies credentials for [username].
     *
     * @return [LoginResult.Success] with the user on a match, otherwise [LoginResult.InvalidCredentials].
     */
    suspend fun login(username: String, password: String): LoginResult
}

/**
 * Offline-first [AuthRepository] backed by Room's [UserDao] and [PasswordHasher].
 */
class OfflineFirstAuthRepository @Inject constructor(
    private val userDao: UserDao,
) : AuthRepository {

    override suspend fun register(
        username: String,
        name: String,
        email: String,
        password: String,
    ): RegisterResult {
        //  Pre-check for a clearer message than a raw constraint violation.
        if (userDao.getUserByUsername(username) != null) {
            return RegisterResult.Failure("Username already taken.")
        }
        val user = User(
            username = username,
            name = name,
            email = email,
            level = "owner",
            password = PasswordHasher.hash(password),
            secretKey = PasswordHasher.secretKey(username, email),
        )
        return try {
            userDao.insertUser(user)
            RegisterResult.Success(user)
        } catch (e: Exception) {
            //  Most likely the unique e-mail index – surface a friendly message.
            RegisterResult.Failure("Registration failed. Please change username or email.")
        }
    }

    override suspend fun login(username: String, password: String): LoginResult {
        val user = userDao.getUserByUsername(username) ?: return LoginResult.InvalidCredentials
        return if (PasswordHasher.verify(password, user.password)) {
            LoginResult.Success(user)
        } else {
            LoginResult.InvalidCredentials
        }
    }
}
