package com.vireon.customs.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.vireon.customs.domain.repository.HsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber

@HiltWorker
class TariffSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val hsRepository: HsRepository
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        Timber.d("TariffSyncWorker: Starting sync")

        return try {
            hsRepository.refreshCache()
                .onSuccess {
                    Timber.d("TariffSyncWorker: Sync completed successfully")
                }
                .onError { error ->
                    Timber.e(error, "TariffSyncWorker: Sync failed")
                }

            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "TariffSyncWorker: Unexpected error")
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}