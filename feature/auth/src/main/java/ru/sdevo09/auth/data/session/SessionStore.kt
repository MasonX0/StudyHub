package ru.sdevo09.auth.data.session

import android.content.Context
import ru.sdevo09.auth.domain.model.Session

class SessionStore(context: Context) {
    private val preferences = context.getSharedPreferences("studyhub_session_" + android.net.Uri.encode(ru.sdevo09.auth.BuildConfig.API_URL), Context.MODE_PRIVATE)
    fun current(): Session? {
        val userId = preferences.getString("userId", null) ?: run {
            android.util.Log.d("SessionStore", "No userId"); return null
        }
        val cookie = preferences.getString("cookie", null) ?: run {
            android.util.Log.d("SessionStore", "No cookie"); return null
        }
        val expiresAt = preferences.getLong("expiresAt", 0)
        val session = Session(userId, cookie, expiresAt)
        android.util.Log.d("SessionStore", "Session: $session, valid=${session.expiresAt > System.currentTimeMillis()}")
        return session.takeIf { it.expiresAt > System.currentTimeMillis() }
    }
    fun save(session: Session) {
        preferences.edit().putString("userId", session.userId).putString("cookie", session.cookie)
            .putLong("expiresAt", session.expiresAt).apply()
    }
    fun clear() { preferences.edit().clear().apply() }
}