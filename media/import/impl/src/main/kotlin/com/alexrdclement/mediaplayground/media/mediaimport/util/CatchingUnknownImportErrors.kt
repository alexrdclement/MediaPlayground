package com.alexrdclement.mediaplayground.media.mediaimport.util

import com.alexrdclement.mediaplayground.media.mediaimport.model.MediaImportError
import com.alexrdclement.mediaplayground.model.result.Result
import kotlinx.coroutines.CancellationException
import java.io.IOException

/**
 * Runs [block], turning the exceptions an import can hit on IO, metadata or DB access into
 * [MediaImportError.Unknown]. Cancellation is rethrown so a cancelled import stays cancelled.
 */
internal inline fun <T> catchingUnknownImportErrors(
    block: () -> Result<T, MediaImportError>,
): Result<T, MediaImportError> = try {
    block()
} catch (e: IOException) {
    Result.Failure(MediaImportError.Unknown(throwable = e))
} catch (e: SecurityException) {
    Result.Failure(MediaImportError.Unknown(throwable = e))
} catch (e: IllegalArgumentException) {
    Result.Failure(MediaImportError.Unknown(throwable = e))
} catch (e: CancellationException) {
    throw e
} catch (e: IllegalStateException) {
    Result.Failure(MediaImportError.Unknown(throwable = e))
} catch (e: ClassCastException) {
    Result.Failure(MediaImportError.Unknown(throwable = e))
}
