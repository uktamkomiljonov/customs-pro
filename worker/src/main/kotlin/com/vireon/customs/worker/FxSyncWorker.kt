package com.vireon.customs.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.vireon.customs.domain.repository.FxRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@HiltWorker
class FxSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val fxRepository: FxRepository
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val date = inputData.getString("date")
            ?: LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

        Timber.d("FxSyncWorker: Syncing rates for $date")

        return try {
            fxRepository.refreshRates(date)
                .onSuccess {
                    Timber.d("FxSyncWorker: Rates synced for $date")
                }
                .onError { error ->
                    Timber.e(error, "FxSyncWorker: Failed to sync rates")
                }

            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "FxSyncWorker: Unexpected error")
            Result.retry()
        }
    }
}