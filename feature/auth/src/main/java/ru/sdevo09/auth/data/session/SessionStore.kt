package ru.sdevo09.auth.data.session

import android.content.Context
import ru.sdevo09.auth.domain.model.Session

interface SessionDataSource {
    fun current(): Session?
    fun save(session: Session)
    fun clear()
}

class SessionStore(context: Context) : SessionDataSource {
    private val preferences = context.getSharedPreferences("studyhub_session_" + android.net.Uri.encode(ru.sdevo09.auth.BuildConfig.API_URL), Context.MODE_PRIVATE)
    override fun current(): Session? {
        val userId = preferences.getString("userId", null) ?: return null
        val cookie = preferences.getString("cookie", null) ?: return null
        val expiresAt = preferences.getLong("expiresAt", 0)
        val session = Session(userId, cookie, expiresAt)
        return session.takeIf { it.expiresAt > System.currentTimeMillis() }
    }
    override fun save(session: Session) {
        preferences.edit().putString("userId", session.userId).putString("cookie", session.cookie)
            .putLong("expiresAt", session.expiresAt).apply()
    }
    override fun clear() { preferences.edit().clear().apply() }
}
