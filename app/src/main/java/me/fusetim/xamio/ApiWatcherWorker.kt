package me.fusetim.xamio

import android.app.Activity
import android.content.Context
import android.util.Log
import android.view.View
import androidx.work.CoroutineWorker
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
        val reqPer = PeriodicWorkRequestBuilder<RefreshApiDataWorker>(
            repeatInterval = 15,
            repeatIntervalTimeUnit = TimeUnit.HOURS,
        ).build();
        WorkManager.getInstance(this.appContext)
            .enqueue(reqPer);
        // Indicate whether the work finished successfully with the Result
        return Result.success()
    }
}

class RefreshApiDataWorker(val appContext: Context, workerParams: WorkerParameters):
    CoroutineWorker(appContext, workerParams) {
    private val logTag = "RefreshApiDataWorker";


    override suspend fun doWork(): Result {
        Log.i("RefreshApiDataWorker", "Executing...")

        val api = IotlabApi(API_ENDPOINT)
        val data = api.getLastData()

        if (data != null) {
            Log.i("RefreshApiDataWorker", "Dispatching")
            SensorEvents.latestSensorData.emit(data)
            Log.i("RefreshApiDataWorker", "Dispatched!")
        }

        return Result.success()
    }
}