package org.ensodai.avalonmediacard.contract.common

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonClassDiscriminator

/**
 * Базовый маркер типизированных доменных ошибок.
 */
public interface DomainError {
    public val message: String
}

/**
 * Явный результат доменной операции с обязательной проверкой вызывающим кодом.
 */
@MustUseReturnValues
public sealed interface DomainResult<out T, out E : DomainError> {
    public data class Success<out T>(public val value: T) : DomainResult<T, Nothing>
    public data class Failure<out E : DomainError>(public val error: E) : DomainResult<Nothing, E>
}

/**
 * Кросс-платформенный результат вызова @Rpc-методов (безопасен для WasmJs).
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
@JsonClassDiscriminator("status")
public sealed interface RpcOutcome<out T, out E> {
    @Serializable
    @SerialName("ok")
    public class Ok<out T>(public val data: T) : RpcOutcome<T, Nothing>

    @Serializable
    @SerialName("err")
    public class Err<out E>(public val error: E) : RpcOutcome<Nothing, E>
}
