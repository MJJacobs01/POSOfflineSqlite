package za.co.jacobs.mj.database.model

import androidx.room.*

/**
 * A registered application user (a shop *owner*).
 *
 * The credentials are never stored in clear text: [password] holds a salted SHA-512 hash and
 * [secretKey] a hash derived from the username/email pair (see the data layer's password hasher).
 *
 * @property username Natural primary key – the unique login handle chosen at registration.
 * @property name     The user's display name.
 * @property email    Contact e-mail. A unique index prevents two accounts sharing one address.
 * @property level    Authorisation level, e.g. `"owner"`. Kept as free text for forward-compatibility.
 * @property createdAt Creation timestamp in epoch milliseconds (defaults to "now").
 * @property password Salted SHA-512 hash of the chosen password – never the plain value.
 * @property secretKey Hash derived from `username&email`, retained from the original schema.
 */
@Entity(
    tableName = "user",
    indices = [Index(value = ["email"], unique = true)]
)
data class User(
    @PrimaryKey(autoGenerate = false)
    val username: String,
    val name: String,
    val email: String,
    val level: String,
    val createdAt: Long = System.currentTimeMillis(),
    val password: String,
    val secretKey: String,
)
