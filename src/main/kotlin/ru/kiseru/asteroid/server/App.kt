package ru.kiseru.asteroid.server

import ru.kiseru.asteroid.server.infrastructure.network.Server

fun main() {
    val server = Server(6501)
    server.up()
}
