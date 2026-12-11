package com.snap.intelligence.musics.runtime

import android.app.job.JobParameters
import android.app.job.JobService

/** Only the ~4 second fallback for a rejected foreground-service start. */
class SnapFgsRecoveryJobService : JobService() {
    override fun onStartJob(params: JobParameters?): Boolean {
        SnapRuntime.runRecoveryJob(this)
        jobFinished(params, false)
        return false
    }

    override fun onStopJob(params: JobParameters?): Boolean = true
}
