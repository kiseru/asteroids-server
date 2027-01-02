package ru.kiseru.asteroid.server.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import ru.kiseru.asteroid.server.domain.model.vo.Position
import ru.kiseru.asteroid.server.domain.model.vo.ScreenSize

class GameFieldTest {

    @Test
    fun `given empty game field - when addPoint called - then point is added to field`() {
        // given
        val screenSize = ScreenSize(5, 5)
        val gameField = GameField(screenSize)
        val asteroid = Asteroid(Position(3, 3))

        // when
        gameField.addPoint(asteroid)

        // then
        assertEquals(1, gameField.points.size)
        assertEquals(asteroid, gameField.points[0])
    }

    @Test
    fun `given mixed points - when addPoint called - then all points are added to field`() {
        // given
        val screenSize = ScreenSize(5, 5)
        val gameField = GameField(screenSize)
        val asteroid = Asteroid(Position(3, 3))
        val garbage = Garbage(Position(3, 4))

        // when
        gameField.addPoint(asteroid)
        gameField.addPoint(garbage)

        // then
        assertEquals(2, gameField.points.size)
        assertEquals(asteroid, gameField.points[0])
        assertEquals(garbage, gameField.points[1])
    }

    @Test
    fun `given point outside screen bounds - when addPoint called - then throws IllegalArgumentException`() {
        // given
        val screenSize = ScreenSize(5, 5)
        val gameField = GameField(screenSize)
        val asteroid = Asteroid(Position(6, 6))

        // when & then
        assertThrows<IllegalArgumentException> { gameField.addPoint(asteroid) }
    }

    @Test
    fun `given occupied position - when addPoint called - then throws IllegalStateException`() {
        // given
        val asteroid = Asteroid(Position(3, 3))
        val anotherAsteroid = Asteroid(Position(3, 3))

        val screenSize = ScreenSize(5, 5)
        val gameField = GameField(screenSize)
        gameField.addPoint(asteroid)

        // when & then
        assertThrows<IllegalStateException> { gameField.addPoint(anotherAsteroid) }
    }
}
