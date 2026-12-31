package ru.kiseru.asteroid.server.generator.impl

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class IdGeneratorImplTest {

    @Test
    fun `given default generator - when nextId called - then first id is zero`() {
        // given
        val idGenerator = IdGeneratorImpl(0)

        // when
        val actual = idGenerator.nextId()

        // then
        assertEquals(0L, actual)
    }

    @Test
    fun `given generator with start id - when nextId called - then first id equals start id`() {
        // given
        val idGenerator = IdGeneratorImpl(10)

        // when
        val actual = idGenerator.nextId()

        // then
        assertEquals(10L, actual)
    }

    @Test
    fun `given generator - when nextId called repeatedly - then ids increase sequentially`() {
        // given
        val idGenerator = IdGeneratorImpl(1)

        // when
        val actual = listOf(idGenerator.nextId(), idGenerator.nextId(), idGenerator.nextId())

        // then
        assertEquals(listOf(1L, 2L, 3L), actual)
    }
}
