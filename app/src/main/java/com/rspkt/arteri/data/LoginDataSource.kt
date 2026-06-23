package com.rspkt.arteri.data

import android.content.Context
import com.rspkt.arteri.data.model.LoggedInUser
import java.io.IOException

/**
 * Class that handles authentication w/ login credentials and retrieves user information.
 */
class LoginDataSource(context: Context) {

    private val dbHelper = DatabaseHelper(context)

    fun login(username: String, password: String): Result<LoggedInUser> {
        return try {
            if (dbHelper.checkUser(username, password)) {
                val user = LoggedInUser(java.util.UUID.randomUUID().toString(), username)
                Result.Success(user)
            } else {
                Result.Error(IOException("Invalid username or password"))
            }
        } catch (e: Throwable) {
            Result.Error(IOException("Error logging in", e))
        }
    }

    fun logout() {
        // TODO: revoke authentication
    }
}
