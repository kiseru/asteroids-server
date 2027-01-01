package ru.kiseru.asteroid.server.infrastructure.presentation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import ru.kiseru.asteroid.server.domain.model.Asteroid
import ru.kiseru.asteroid.server.domain.model.Garbage
import ru.kiseru.asteroid.server.domain.model.Spaceship
import ru.kiseru.asteroid.server.domain.model.user.UserId
import ru.kiseru.asteroid.server.domain.model.vo.Position
import ru.kiseru.asteroid.server.domain.model.vo.ScreenSize

class ScreenRendererTest {

    @ParameterizedTest
    @CsvSource(
        "10, 5",
        "1, 1",
        "3, 7",
    )
    fun `given width and height - when screenRenderer created - then dimensions returned`(width: Int, height: Int) {
        // given
        val screenRenderer = ScreenRenderer(ScreenSize(width, height))

        // when
        val actualSize = screenRenderer.size

        // then
        assertEquals(width, actualSize.width())
        assertEquals(height, actualSize.height())
    }

    @ParameterizedTest
    @CsvSource(
        "3, 2",
        "1, 1",
        "4, 3",
    )
    fun `given clear screen - when display called - then interior cells filled with dots`(width: Int, height: Int) {
        // given
        val screenRenderer = ScreenRenderer(ScreenSize(width, height))

        // when
        val result = screenRenderer.display(emptyList())

        // then
        val row = (1..width).joinToString("") { ".\t" } + "\n"
        val expected = row.repeat(height)
        assertEquals(expected, result)
    }

    @Test
    fun `given visible asteroid and garbage at same position - when display called - then symbol AG drawn by renderer`() {
        // given
        val screenRenderer = ScreenRenderer(ScreenSize(1, 1))

        val position = Position(1, 1)
        val asteroid = Asteroid(position)
        val garbage = Garbage(position)
        val points = listOf(asteroid, garbage)

        // when
        val result = screenRenderer.display(points)

        // then
        val lines = result.split("\n")
        assertEquals("A|G", lines[0].split("\t")[0])
    }

    @Test
    fun `given visible asteroid - when display called - then symbol A drawn by renderer`() {
        // given
        val screenRenderer = ScreenRenderer(ScreenSize(1, 1))
        val asteroid = Asteroid(Position(1, 1))

        // when
        val result = screenRenderer.display(listOf(asteroid))

        // then
        val lines = result.split("\n")
        assertEquals("A", lines[0].split("\t")[0])
    }

    @Test
    fun `given invisible asteroid - when display called - then nothing drawn by renderer`() {
        // given
        val screenRenderer = ScreenRenderer(ScreenSize(1, 1))
        val asteroid = Asteroid(Position(1, 1))
        asteroid.crash()

        // when
        val result = screenRenderer.display(listOf(asteroid))

        // then
        val lines = result.split("\n")
        assertEquals(".", lines[0].split("\t")[0])
    }


    @Test
    fun `given visible garbage - when display called - then symbol G drawn by renderer`() {
        // given
        val screenRenderer = ScreenRenderer(ScreenSize(1, 1))
        val garbage = Garbage(Position(1, 1))

        // when
        val result = screenRenderer.display(listOf(garbage))

        // then
        val lines = result.split("\n")
        assertEquals("G", lines[0].split("\t")[0])
    }

    @Test
    fun `given invisible garbage - when display called - then nothing drawn by renderer`() {
        // given
        val screenRenderer = ScreenRenderer(ScreenSize(1, 1))
        val garbage = Garbage(Position(1, 1))
        garbage.crash()

        // when
        val result = screenRenderer.display(listOf(garbage))

        // then
        val lines = result.split("\n")
        assertEquals(".", lines[0].split("\t")[0])
    }

    @Test
    fun `given visible spaceship - when display called - then owner id drawn by renderer`() {
        // given
        val screenRenderer = ScreenRenderer(ScreenSize(1, 1))
        val spaceship = Spaceship(Position(1, 1), UserId(1))

        // when
        val result = screenRenderer.display(listOf(spaceship))

        // then
        val lines = result.split("\n")
        assertEquals("1", lines[0].split("\t")[0])
    }

    @Test
    fun `given invisible spaceship - when display called - then nothing drawn by renderer`() {
        // given
        val screenRenderer = ScreenRenderer(ScreenSize(1, 1))
        val spaceship = Spaceship(Position(1, 1), UserId(1))
        spaceship.destroy()

        // when
        val result = screenRenderer.display(listOf(spaceship))

        // then
        val lines = result.split("\n")
        assertEquals(".", lines[0].split("\t")[0])
    }
}
