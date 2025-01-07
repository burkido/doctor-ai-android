package com.burkido.core.database

import android.database.sqlite.SQLiteFullException
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result

suspend fun <T> safeDbCall(action: suspend () -> T): EmptyDataResult<DataError.Local> {
    return try {
        action()
        Result.Success(Unit)
    } catch (e: SQLiteFullException) {
        Result.Failure(DataError.Local.DISK_FULL)
    } catch (e: Exception) {
        Result.Failure(DataError.Local.UNKNOWN)
    }

}

suspend fun <T> safeDbCallData(action: suspend () -> T): Result<T, DataError.Local> {
    return try {
        Result.Success(action())
    } catch (e: SQLiteFullException) {
        Result.Failure(DataError.Local.DISK_FULL)
    } catch (e: Exception) {
        Result.Failure(DataError.Local.UNKNOWN)
    }
}