package org.ensodai.avalonmediacard.contract.plugins

import org.ensodai.avalonmediacard.contract.logging.AppLogger
import org.ensodai.avalonmediacard.contract.logging.AppLogging

/**
 * Интерфейс логгера для плагинов с поддержкой уровней (trace, debug, info, warn, error)
 * и автоматической изоляции по тегу плагина.
 */
interface PluginLogger : AppLogger {
    fun info(message: String) = i(message)
    fun warn(message: String) = w(message)
    fun error(message: String, throwable: Throwable? = null) = e(message, throwable)
    fun debug(message: String) = d(message)
}

/**
 * Стандартная реализация логгера для плагинов, делегирующая в мультиплатформенный [AppLogger].
 */
class DefaultPluginLogger(
    val pluginName: String,
    private val delegate: AppLogger = AppLogging.logger(pluginName)
) : PluginLogger, AppLogger by delegate
