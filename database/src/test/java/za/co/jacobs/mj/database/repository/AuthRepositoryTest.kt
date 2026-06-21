package za.co.jacobs.mj.database.repository

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import za.co.jacobs.mj.database.dao.UserDao
import za.co.jacobs.mj.database.model.User

/**
 * In-memory fake [UserDao] backed by a map. Mirrors Room's ABORT-on-conflict behaviour by throwing
 * when a username is reused. Fakes are preferred over mocks for fast, behaviour-level tests.
 */
private class FakeUserDao : UserDao {
    private val users = mutableMapOf<String, User>()

    override suspend fun insertUser(user: User) {
        if (users.containsKey(user.username)) error("duplicate username")
        users[user.username] = user
    }

    override suspend fun getUserByUsername(username: String): User? = users[username]
}

/** Unit tests for [OfflineFirstAuthRepository] using a fake DAO. */
class AuthRepositoryTest {

    private val repository = OfflineFirstAuthRepository(FakeUserDao())

    @Test
    fun `register then login succeeds with the same credentials`() = runTest {
        val register = repository.register("mj", "MJ", "mj@example.com", "pw123")
        assertTrue(register is RegisterResult.Success)

        val login = repository.login("mj", "pw123")
        assertTrue(login is LoginResult.Success)
        assertEquals("mj", (login as LoginResult.Success).user.username)
    }

    @Test
    fun `login fails with a wrong password`() = runTest {
        repository.register("mj", "MJ", "mj@example.com", "pw123")
        assertEquals(LoginResult.InvalidCredentials, repository.login("mj", "nope"))
    }

    @Test
    fun `login fails for an unknown user`() = runTest {
        assertEquals(LoginResult.InvalidCredentials, repository.login("ghost", "pw"))
    }

    @Test
    fun `registering a duplicate username fails`() = runTest {
        repository.register("mj", "MJ", "mj@example.com", "pw123")
        val second = repository.register("mj", "Other", "other@example.com", "pw456")
        assertTrue(second is RegisterResult.Failure)
    }

    @Test
    fun `stored password is hashed, not plain text`() = runTest {
        val result = repository.register("mj", "MJ", "mj@example.com", "pw123") as RegisterResult.Success
        assertTrue(result.user.password != "pw123")
        assertTrue(result.user.password.contains(":")) // salt:hash format
    }
}
