package me.fusetim.xamio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.lang.Exception
import kotlin.math.log

class BootBroadcastReceiver : BroadcastReceiver() {
    private val logTag = "BootBroadcastRx";

    override fun onReceive(context: Context?, intent: Intent?) {
        Log.println(Log.DEBUG, logTag, "Intent received.");
        if (context == null || intent == null) {
            Log.println(Log.WARN, logTag, "ctx or intent is null");
            return;
        }

        if (intent.action == "android.intent.action.BOOT_COMPLETED") {
            Log.println(Log.INFO, logTag, "BOOT_COMPLETED > intent received.");
            val prefs = context.getSharedPreferences("prefs", Context.MODE_PRIVATE);
            val shallStart = prefs.getBoolean("start_on_boot", false);
            // Do something if boot
            if (shallStart) {
                Log.println(Log.INFO, logTag, "BOOT_COMPLETED > starting API watcher...");
                val reqWatcher = OneTimeWorkRequestBuilder<SetupApiWatcherWorker>().build()
                WorkManager
                    .getInstance(context)
                    .enqueue(reqWatcher)
            }
        }
    }
}