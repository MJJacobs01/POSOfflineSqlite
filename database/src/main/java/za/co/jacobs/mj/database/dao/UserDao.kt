package za.co.jacobs.mj.database.dao

import androidx.room.*
import za.co.jacobs.mj.database.model.User

/**
 * Room DAO for the `user` table (registration and login lookups).
 *
 * Credential checks operate on already-hashed values – hashing happens in the repository layer.
 */
@Dao
interface UserDao {

    /**
     * Inserts a new user. Uses [OnConflictStrategy.ABORT] so a duplicate username/email throws,
     * letting the repository surface a "registration failed" result instead of silently overwriting.
     */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: User)

    /**
     * Returns the user with [username], or `null` if no such account exists.
     *
     * Login fetches by username and then verifies the password against the stored salted hash in
     * code (the per-user salt rules out a plain SQL `where password = ?` comparison).
     */
    @Query("select * from user where username = :username limit 1")
    suspend fun getUserByUsername(username: String): User?
}
