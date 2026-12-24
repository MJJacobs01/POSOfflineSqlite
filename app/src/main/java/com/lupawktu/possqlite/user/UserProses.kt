package com.lupawktu.possqlite.user

import android.content.ContentValues
import android.util.Log
import com.lupawktu.possqlite.PublicMethod.SHA512Password
import com.lupawktu.possqlite.db.DBApps
import com.lupawktu.possqlite.db.TableClass
import com.lupawktu.possqlite.reponse.ResponseModel
import com.lupawktu.possqlite.reponse.ResponseView

/**
 * Legacy user registration / login logic.
 *
 * Phase-02: converted from Java, behaviour-identical — same SQL, same
 * SHA-512+salt hashing (the PBKDF2 upgrade is a LATER phase), same
 * ResponseView success/failure flow with the same pesan strings and codes,
 * same Log tags ("status", "count user", "no user").
 *
 * Conversion notes (behaviour-identical, no restructuring):
 *  - The legacy private fields `model` / `userModel` were written and read
 *    only within a single method call (never across calls, never outside —
 *    they are private and nothing reflects on them), so they became method
 *    locals. Same values, same callback flow.
 *  - Parameters are non-null: the only callers (RegisterActivity,
 *    LoginActivity) validate every input with TextUtils.isEmpty before
 *    calling, so null never reaches these methods in the app.
 *  - Legacy quirks kept AS-IS (locked in by UserProsesTest):
 *    1. insertDataUser ignores SQLiteDatabase.insert()'s return value and
 *       always returns true — a duplicate username makes insert() return -1
 *       SILENTLY (no exception), the row is dropped, yet "Registration
 *       Success." still fires (silent false success).
 *    2. The `user` table's UNIQUE(email) ON CONFLICT REPLACE means a
 *       duplicate EMAIL silently deletes the earlier row.
 *    3. checkUser/checkStore leak their Cursors (never closed) — kept;
 *       cleanup belongs to a later phase.
 */
class UserProses(private val view: ResponseView) {

    @Suppress("FunctionNaming") // legacy PascalCase method name — kept for Java interop
    fun SaveDataUserToDbLokal(
        username: String,
        name: String,
        email: String,
        password: String,
        dateNow: String,
        dbApps: DBApps,
    ) {
        val secretKey = SHA512Password().Hash(username + "&" + email, SHA512Password().acak())
        val hashedPassword = SHA512Password().Hash(password, SHA512Password().acak())
        val userModel = UserModel(
            username = username,
            name = name,
            email = email,
            level = "owner",
            create_at = dateNow,
            password = hashedPassword,
            secret_key = secretKey,
        )
        val insertData = insertDataUser(userModel, dbApps)
        Log.e("status", insertData.toString())

        val model = ResponseModel()
        if (insertData) {
            model.data = null
            model.pesan = "Registration Success."
            model.code = 200
            view.success(model)
        } else {
            model.data = null
            model.pesan = "Registration fail. Please change username or email."
            model.code = 422
            view.failure(model)
        }
    }

    private fun insertDataUser(userModel: UserModel, dbApps: DBApps): Boolean {
        val sqLiteDatabase = dbApps.writableDatabase
        val values = ContentValues()
        values.put("username", userModel.username)
        values.put("name", userModel.name)
        values.put("email", userModel.email)
        values.put("level", userModel.level)
        values.put("create_at", userModel.create_at)
        values.put("password", userModel.password)
        values.put("secret_key", userModel.secret_key)
        // Legacy: the insert result is IGNORED — insert() returns -1 silently
        // on a PRIMARY KEY conflict (no exception), so this always reports
        // success even when the row was dropped. Preserved (quirk #1 above).
        sqLiteDatabase.insert(TableClass.user, null, values)
        return true
    }

    fun checkLoginUser(username: String, password: String, dbApps: DBApps) {
        val hashedPassword = SHA512Password().Hash(password, SHA512Password().acak())
        val count = checkUser(username, hashedPassword, dbApps)

        val model = ResponseModel()
        if (count > 0) {
            Log.e("count user", count.toString())
            model.data = null
            model.pesan = count.toString()
            model.code = 200
            view.success(model)
        } else {
            Log.e("no user", "no user")
            model.data = null
            model.pesan = "no user $count"
            model.code = 422
            view.failure(model)
        }
    }

    private fun checkUser(username: String, password: String?, dbApps: DBApps): Int {
        val sqLiteDatabase = dbApps.readableDatabase
        // Legacy passed [username, null] straight through when hashing
        // produced null (SQL "password = NULL" matches nothing). The nullable
        // element is kept in the args array to reproduce that exactly.
        val args: Array<String?> = arrayOf(username, password)
        val res = sqLiteDatabase.rawQuery(
            "select username from " + TableClass.user + " " +
                "where username = ? and password = ?",
            args,
        )
        return res.count // legacy: Cursor intentionally not closed (quirk #3)
    }

    fun checkStore(username: String, dbApps: DBApps): Int {
        val sqLiteDatabase = dbApps.readableDatabase
        val cursor = sqLiteDatabase.rawQuery(
            "select id_store from " + TableClass.store + " " +
                "join user " +
                "on " + TableClass.store + ".username = " + TableClass.user + ".username " +
                "where " + TableClass.user + ".username = ?",
            arrayOf(username),
        )
        return cursor.count // legacy: Cursor intentionally not closed (quirk #3)
    }
}
