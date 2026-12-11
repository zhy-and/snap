package com.snap.intelligence.musics.analytics

/** Only the FCM arrival event is in scope for backend uploads in this migration. */
internal object PushBackendEventPolicy {
    fun shouldReport(eventType: String): Boolean = eventType == "10018"
}
