package ru.kiseru.asteroid.server.generator

/**
 * Генератор уникальных идентификаторов.
 */
interface IdGenerator {

    /**
     * Возвращает следующий идентификатор.
     *
     * @return очередной идентификатор
     */
    fun nextId(): Long
}
