package org.ensodai.avalonmediacard.contract.common

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.json.Json

/**
 * Стандартный JSON-кодек для внутреннего контракта (RPC, SDUI, плагины).
 */
public val ContractJson: Json = Json {
    encodeDefaults = true
    ignoreUnknownKeys = true
    explicitNulls = true
    coerceInputValues = false
    classDiscriminator = "kind"
}

/**
 * Стандартный JSON-кодек для внешних REST API (TMDB, Trakt и др.).
 */
public val ExternalApiJson: Json = Json {
    encodeDefaults = false
    ignoreUnknownKeys = true
    explicitNulls = false
    coerceInputValues = true
}

/**
 * Безопасный аналог runCatching для suspend-функций: всегда пробрасывает CancellationException.
 */
public suspend inline fun <T> suspendRunCatching(crossinline block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (ce: CancellationException) {
        throw ce
    } catch (e: Exception) {
        currentCoroutineContext().ensureActive()
        Result.failure(e)
    }
