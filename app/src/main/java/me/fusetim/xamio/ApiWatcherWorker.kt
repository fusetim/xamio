package me.fusetim.xamio

import android.content.Context
import android.util.Log
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class SetupApiWatcherWorker(val appContext: Context, workerParams: WorkerParameters):
    Worker(appContext, workerParams) {
    private val logTag = "SetupApiWchWk";

    override fun doWork(): Result {
        Log.println(Log.INFO, logTag, "Setup...")

        // Setup a new periodic task
        val reqPer = PeriodicWorkRequestBuilder<PeriodicApiWatcher>(
            repeatInterval = 15,
            repeatIntervalTimeUnit = TimeUnit.HOURS,
        ).build();
        WorkManager.getInstance(this.appContext)
            .enqueue(reqPer);
        // Indicate whether the work finished successfully with the Result
        return Result.success()
    }
}

class PeriodicApiWatcher(appContext: Context, workerParams: WorkerParameters):
    Worker(appContext, workerParams) {
    private val logTag = "PerApiWchWk";

    override fun doWork(): Result {
        Log.println(Log.INFO, logTag, "Executing...")

        // Indicate whether the work finished successfully with the Result
        return Result.success()
    }
}