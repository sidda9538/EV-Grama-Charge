package com.evgrama.charge.workers

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.evgrama.charge.R
import com.evgrama.charge.utils.Constants
import com.evgrama.charge.utils.NotificationUtils

class SlotReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        NotificationUtils.ensureChannel(applicationContext)

        val message = inputData.getString("message") ?: "Your charging slot starts in 10 minutes"

        val notification = NotificationCompat.Builder(applicationContext, Constants.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_app_icon)
            .setContentTitle("EV-Grama Charge")
            .setContentText(message)
            .setAutoCancel(true)
            .build()

        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(1001, notification)

        return Result.success()
    }
}
