package ru.kiseru.asteroid.server.infrastructure.network

import ru.kiseru.asteroid.server.generator.impl.IdGeneratorImpl
import ru.kiseru.asteroid.server.room.Room
import java.net.ServerSocket
import java.util.Scanner
import java.util.concurrent.CopyOnWriteArrayList

class Server(private val port: Int) {

    fun up() {
        val server = ServerSocket(port)
        val idGenerator = IdGeneratorImpl(INITIAL_ID)
        val connectionReceiver = ConnectionReceiver(server, idGenerator)
        Thread(connectionReceiver::handle).start()
        val sc = Scanner(System.`in`)
        while (true) {
            when (sc.nextLine()) {
                "rating" -> rooms.forEach { println(it.rating) }
                "gamefield" -> rooms.forEach {
                    val message = it.game?.let { game ->
                        it.screen?.let { screen ->
                            val points = synchronized(game) { game.pointsOnScreen.toList() }
                            screen.update()
                            points.forEach(screen::drawPoint)
                            screen.display()
                        }
                    }
                        ?: "Game has not started"
                    println(message)
                }
            }
        }
    }

    companion object {

        private const val INITIAL_ID = 1L

        private val rooms: MutableList<Room> = CopyOnWriteArrayList()
        private var notFullRoom = Room()

        @Synchronized
        fun getNotFullRoom(): Room {
            if (!notFullRoom.isFull) return notFullRoom

            rooms.add(notFullRoom)
            notFullRoom = Room()
            return notFullRoom
        }
    }
}
