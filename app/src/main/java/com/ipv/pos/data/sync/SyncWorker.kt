package com.ipv.pos.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.ipv.pos.IpvApplication
import java.util.concurrent.TimeUnit

/**
 * Drena el outbox y descarga deltas cuando hay red (arquitectura §5.1).
 * WorkManager reintenta con backoff exponencial; el cursor y el outbox persisten
 * en SQLite → el sync es reanudable tras reinicios o cortes a mitad.
 */
class SyncWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        val graph = (applicationContext as IpvApplication).graph
        val report = graph.syncEngine.syncNow()
        return if (report.ok) Result.success() else Result.retry()
    }

    companion object {
        private const val WORK_NAME = "ipv_sync_periodic"

        /** Registra el trabajo periódico (15 min, solo con red). Idempotente. */
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }

        /** Disparo manual inmediato (botón "Sincronizar ahora"). */
        fun syncNow(context: Context) {
            val request = androidx.work.OneTimeWorkRequestBuilder<SyncWorker>().build()
            WorkManager.getInstance(context).enqueue(request)
        }
    }
}
