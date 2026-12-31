package ru.kiseru.asteroid.server.generator.impl

import ru.kiseru.asteroid.server.generator.IdGenerator

/**
 * Генератор идентификаторов на основе последовательного счётчика.
 *
 * @param currentId текущее значение счётчика
 */
class IdGeneratorImpl(private var currentId: Long) : IdGenerator {

    /**
     * Возвращает текущее значение счётчика и увеличивает его на единицу.
     *
     * @return очередной идентификатор
     */
    override fun nextId(): Long = currentId++
}
