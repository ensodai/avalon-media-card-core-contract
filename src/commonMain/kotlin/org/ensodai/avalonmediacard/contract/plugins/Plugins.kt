package org.ensodai.avalonmediacard.contract.plugins

import kotlinx.serialization.modules.SerializersModule

/**
 * Базовый интерфейс для любого плагина в системе Avalon.
 *
 * Жизненный цикл:
 * - Инициализируется один раз при старте сервера через [onInitialize].
 * - Регистрирует публичные сервисы через [onBind].
 * - Уничтожается при остановке сервера через [onDestroy].
 */
interface AvalonPlugin {
    val id: String
    val name: String
    val version: String
    val author: String

    fun onInitialize(context: PluginContext) {}
    fun onBind(registry: ServiceRegistry) {}
    fun onDestroy() {}
    fun provideSerializers(): SerializersModule? = null
}
