package com.vireon.customs.core.common.extensions

import kotlinx.coroutines.flow.*

fun <T> Flow<T>.throttleFirst(windowDuration: Long): Flow<T> = flow {
    var lastEmissionTime = 0L
    collect { value ->
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastEmissionTime >= windowDuration) {
            lastEmissionTime = currentTime
            emit(value)
        }
    }
}

fun <T> Flow<T>.debounce(timeoutMillis: Long): Flow<T> =
    debounce(timeoutMillis)