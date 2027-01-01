package ru.kiseru.asteroid.server.infrastructure.network

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.mockito.kotlin.any
import org.mockito.kotlin.atLeastOnce
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.timeout
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import ru.kiseru.asteroid.server.domain.model.Game
import ru.kiseru.asteroid.server.domain.model.Spaceship
import ru.kiseru.asteroid.server.domain.model.user.User
import ru.kiseru.asteroid.server.domain.model.user.UserId
import ru.kiseru.asteroid.server.domain.model.vo.Direction
import ru.kiseru.asteroid.server.domain.model.vo.Position
import ru.kiseru.asteroid.server.domain.model.vo.Score
import ru.kiseru.asteroid.server.domain.model.vo.ScreenSize
import ru.kiseru.asteroid.server.domain.model.vo.Steps
import ru.kiseru.asteroid.server.infrastructure.presentation.Screen
import ru.kiseru.asteroid.server.room.Room
import java.io.BufferedReader
import java.io.PrintWriter

class UserHandlerTest {

    @Test
    fun `given userHandler with spaceship - when score requested - then spaceship score returned`() {
        // given
        val userId = UserId(1)
        val spaceship = Spaceship(Position(1, 1), userId)
        spaceship.score = Score(100)

        val game = mock<Game>()
        whenever(game.getSpaceshipScore(eq(spaceship)))
            .thenReturn(100)

        val room = mock<Room>()
        whenever(room.game)
            .thenReturn(game)

        val userHandler = createUserHandler(room = room)
        userHandler.spaceship = spaceship

        // when
        val actual = userHandler.score

        // then
        assertEquals(100, actual)
    }

    @Test
    fun `given userHandler without spaceship - when score requested - then zero returned`() {
        // given
        val userHandler = createUserHandler()

        // when
        val actual = userHandler.score

        // then
        assertEquals(0, actual)
    }

    @Test
    fun `given userHandler and room - when room requested - then same room returned`() {
        // given
        val room = mock<Room>()
        val userHandler = createUserHandler(room = room)

        // when
        val actual = userHandler.room

        // then
        assertSame(room, actual)
    }

    @Test
    fun `given userHandler - when message sent - then writer receives message`() {
        // given
        val writer = mock<PrintWriter>()
        val userHandler = createUserHandler(writer = writer)

        // when
        userHandler.sendMessage("hello")

        // then
        verify(writer).println("hello")
    }

    @Test
    fun `given alive spaceship - when died - then spaceship destroyed and death messages sent`() {
        // given
        val writer = mock<PrintWriter>()

        val spaceship = mockSpaceship()

        val game = mock<Game>()
        whenever(game.getSpaceshipScore(eq(spaceship)))
            .thenReturn(100)

        val room = mock<Room>()
        whenever(room.game)
            .thenReturn(game)

        val userHandler = createUserHandler(writer = writer, room = room)
        userHandler.spaceship = spaceship

        // when
        userHandler.died()

        // then
        verify(game).destroySpaceship(eq(spaceship))
        verify(writer).println("died")
        verify(writer).println("You have collected 100 score")
    }

    @Test
    fun `given userHandler and not full room - when run - then userHandler added to room and messages sent`() {
        // given
        val reader = mock<BufferedReader>()
        val writer = mock<PrintWriter>()

        val game = mock<Game>()

        val room = mock<Room>()
        whenever(room.game).thenReturn(game)

        val spaceship = mockSpaceship()
        whenever(room.isFull).thenReturn(false)
        whenever(room.isGameFinished).thenReturn(false, true)
        whenever(reader.readLine()).thenReturn("unknown")
        val userHandler = createUserHandler(reader, writer, room)
        userHandler.spaceship = spaceship

        // when
        runUserHandlerUntilFinished(userHandler)

        // then
        verify(room).addUser(userHandler)
        verify(writer).println("You need to keep a space garbage.")
        verify(writer).println("Your ID is 1")
        verify(writer).println("Good luck, Commander!")
        verify(writer).println("Unknown command")
        verify(game).changeSpaceshipDirection(eq(spaceship), eq(Direction.UP))
    }

    @Test
    fun `given user - when userHandler created - then same user returned`() {
        // given
        val userId = UserId(7)
        val user = User(userId, "alice")

        // when
        val userHandler = createUserHandler(user = user)

        // then
        assertSame(user, userHandler.user)
    }

    @Test
    fun `given room that delegates userHandler to another room - when run - then userHandler room updated`() {
        // given
        val reader = mock<BufferedReader>()
        val initialRoom = mock<Room>()
        val actualRoom = mock<Room>()
        val spaceship = mockSpaceship()
        whenever(initialRoom.addUser(any())).thenReturn(actualRoom)
        whenever(actualRoom.isFull).thenReturn(false)
        whenever(actualRoom.isGameFinished).thenReturn(false, true)
        whenever(reader.readLine()).thenReturn("unknown")
        val userHandler = UserHandler(reader, mock(), initialRoom, User(UserId(1), "alice"))
        userHandler.spaceship = spaceship

        // when
        runUserHandlerUntilFinished(userHandler)

        // then
        assertSame(actualRoom, userHandler.room)
    }

    @Test
    fun `given userHandler and full room - when run - then room started`() {
        // given
        val reader = mock<BufferedReader>()
        val writer = mock<PrintWriter>()
        val room = mock<Room>()
        val spaceship = mockSpaceship()
        whenever(room.isFull).thenReturn(true)
        whenever(room.isGameFinished).thenReturn(false, true)
        whenever(reader.readLine()).thenReturn("unknown")
        val userHandler = createUserHandler(reader, writer, room)
        userHandler.spaceship = spaceship

        // when
        runUserHandlerUntilFinished(userHandler)

        // then
        verify(room, timeout(5000)).run()
    }

    @Test
    fun `given userHandler - when run finishes - then room notified that no alive users left`() {
        // given
        val reader = mock<BufferedReader>()

        val game = mock<Game>()

        val room = mock<Room>()
        whenever(room.game).thenReturn(game)

        val spaceship = mockSpaceship()
        whenever(room.isFull).thenReturn(false)
        whenever(room.isGameFinished).thenReturn(false, true)
        whenever(reader.readLine()).thenReturn("unknown")
        val userHandler = createUserHandler(reader, mock(), room)
        userHandler.spaceship = spaceship

        // when
        runUserHandlerUntilFinished(userHandler)

        // then
        verify(game).destroySpaceship(eq(spaceship))
        verify(room).notifyIfNoAliveUsers()
    }

    @Test
    fun `given userHandler in game - when go command received - then spaceship moves and score sent`() {
        // given
        val reader = mock<BufferedReader>()
        val writer = mock<PrintWriter>()

        val spaceship = mockSpaceship()

        val game = mock<Game>()
        whenever(game.getSpaceshipScore(eq(spaceship)))
            .thenReturn(100)

        val room = mock<Room>()
        whenever(room.game)
            .thenReturn(game)

        whenever(room.isFull).thenReturn(false)
        whenever(room.isGameFinished).thenReturn(false, true)
        whenever(room.game).thenReturn(game)
        whenever(reader.readLine()).thenReturn("go")
        val userHandler = createUserHandler(reader, writer, room)
        userHandler.spaceship = spaceship

        // when
        runUserHandlerUntilFinished(userHandler)

        // then
        verify(game).moveSpaceship(eq(spaceship))
        verify(writer).println("100")
    }

    @ParameterizedTest
    @CsvSource("left,LEFT", "right,RIGHT", "up,UP", "down,DOWN")
    fun `given userHandler in game - when direction command received - then spaceship direction changed and success sent`(
        command: String,
        direction: Direction,
    ) {
        // given
        val reader = mock<BufferedReader>()
        val writer = mock<PrintWriter>()
        val room = mock<Room>()
        val game = mock<Game>()
        val spaceship = mockSpaceship()
        whenever(room.isFull).thenReturn(false)
        whenever(room.isGameFinished).thenReturn(false, true)
        whenever(room.game).thenReturn(game)
        whenever(reader.readLine()).thenReturn(command)
        val userHandler = createUserHandler(reader, writer, room)
        userHandler.spaceship = spaceship

        // when
        runUserHandlerUntilFinished(userHandler)

        // then
        verify(game, atLeastOnce()).changeSpaceshipDirection(eq(spaceship), eq(direction))
        verify(writer).println("success")
    }

    @Test
    fun `given userHandler in game - when isAsteroid command received and asteroid ahead - then t sent`() {
        // given
        val reader = mock<BufferedReader>()
        val writer = mock<PrintWriter>()
        val spaceship = mockSpaceship()

        val game = mock<Game>()
        whenever(game.isAsteroidAheadOf(eq(spaceship))).thenReturn(true)

        val room = mock<Room>()
        whenever(room.game).thenReturn(game)
        whenever(room.isFull).thenReturn(false)
        whenever(room.isGameFinished).thenReturn(false, true)
        whenever(reader.readLine()).thenReturn("isAsteroid")
        val userHandler = createUserHandler(reader, writer, room)
        userHandler.spaceship = spaceship

        // when
        runUserHandlerUntilFinished(userHandler)

        // then
        verify(writer).println("t")
    }

    @Test
    fun `given userHandler in game - when isGarbage command received and no garbage ahead - then f sent`() {
        // given
        val reader = mock<BufferedReader>()
        val writer = mock<PrintWriter>()
        val spaceship = mockSpaceship()

        val game = mock<Game>()
        whenever(game.isGarbageAheadOf(eq(spaceship))).thenReturn(false)

        val room = mock<Room>()
        whenever(room.game).thenReturn(game)
        whenever(room.isFull).thenReturn(false)
        whenever(room.isGameFinished).thenReturn(false, true)
        whenever(reader.readLine()).thenReturn("isGarbage")
        val userHandler = createUserHandler(reader, writer, room)
        userHandler.spaceship = spaceship

        // when
        runUserHandlerUntilFinished(userHandler)

        // then
        verify(writer).println("f")
    }

    @Test
    fun `given userHandler in game - when isWall command received and wall ahead - then t sent`() {
        // given
        val reader = mock<BufferedReader>()
        val writer = mock<PrintWriter>()
        val spaceship = mockSpaceship()

        val game = mock<Game>()
        whenever(game.isWallAheadOf(eq(spaceship))).thenReturn(true)

        val room = mock<Room>()
        whenever(room.game).thenReturn(game)
        whenever(room.isFull).thenReturn(false)
        whenever(room.isGameFinished).thenReturn(false, true)
        whenever(reader.readLine()).thenReturn("isWall")
        val userHandler = createUserHandler(reader, writer, room)
        userHandler.spaceship = spaceship

        // when
        runUserHandlerUntilFinished(userHandler)

        // then
        verify(writer).println("t")
    }

    @Test
    fun `given userHandler in game - when 1500 steps performed - then userHandler died`() {
        // given
        val reader = mock<BufferedReader>()
        val writer = mock<PrintWriter>()
        val room = mock<Room>()
        val game = Game(Screen(ScreenSize(5, 5)), 1, 1) {}
        whenever(room.isFull).thenReturn(false)
        whenever(room.isGameFinished).thenReturn(false)
        whenever(room.game).thenReturn(game)
        whenever(reader.readLine()).thenAnswer { "go" }
        val userHandler = createUserHandler(reader, writer, room)

        val userId = UserId(1)
        val spaceship = Spaceship(Position(1, 1500), userId)
        userHandler.spaceship = spaceship

        // when
        runUserHandlerUntilFinished(userHandler)

        // then
        assertEquals(Spaceship.Status.DESTROYED, spaceship.status)
        verify(writer).println("died")
        verify(writer).println("You have collected 0 score")
    }

    private fun createUserHandler(
        reader: BufferedReader = mock(),
        writer: PrintWriter = mock(),
        room: Room = mock(),
        user: User = User(UserId(1), "alice"),
    ): UserHandler {
        whenever(room.addUser(any())).thenReturn(room)
        return UserHandler(reader, writer, room, user)
    }

    private fun mockSpaceship(): Spaceship {
        val spaceship = mock<Spaceship>()
        whenever(spaceship.steps).thenReturn(Steps())
        whenever(spaceship.score).thenReturn(Score(100))
        whenever(spaceship.status).thenReturn(Spaceship.Status.ALIVE)
        return spaceship
    }

    private fun runUserHandlerUntilFinished(userHandler: UserHandler) {
        val thread = Thread { userHandler.run() }
        thread.start()
        thread.join(5000)
    }
}
