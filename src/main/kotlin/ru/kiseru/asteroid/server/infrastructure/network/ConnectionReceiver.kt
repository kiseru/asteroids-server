package ru.kiseru.asteroid.server.infrastructure.network

import ru.kiseru.asteroid.server.domain.model.user.User
import ru.kiseru.asteroid.server.domain.model.user.UserId
import ru.kiseru.asteroid.server.generator.IdGenerator
import ru.kiseru.asteroid.server.room.Room
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.ServerSocket

class ConnectionReceiver(
    private val connectionReceiver: ServerSocket,
    private val idGenerator: IdGenerator,
) {

    fun handle() {
        while (true) {
            try {
                val newConnection = connectionReceiver.accept()
                val notFullRoom: Room = Server.getNotFullRoom()
                val reader = BufferedReader(InputStreamReader(newConnection.inputStream))
                val writer = PrintWriter(newConnection.outputStream, true)
                writer.println("Welcome To Asteroids Server")
                writer.println("Please, introduce yourself!")
                val userId = UserId(idGenerator.nextId())
                val user = User(userId, reader.readLine())
                val userHandler = UserHandler(reader, writer, notFullRoom, user)
                Thread(userHandler::run).start()
            } catch (e: IOException) {
                throw RuntimeException(e)
            }
        }
    }
}
