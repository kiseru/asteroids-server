package ru.kiseru.asteroid.server.infrastructure.network;

import ru.kiseru.asteroid.server.domain.model.Spaceship;
import ru.kiseru.asteroid.server.domain.model.user.User;
import ru.kiseru.asteroid.server.domain.model.vo.Direction;
import ru.kiseru.asteroid.server.room.Room;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

public final class UserHandler {

    private final BufferedReader reader;
    private final PrintWriter writer;
    private volatile Room room;

    private final User user;
    private Spaceship spaceship;

    public UserHandler(
        BufferedReader reader,
        PrintWriter writer,
        Room room,
        User user
    ) {
        this.reader = reader;
        this.writer = writer;
        this.room = room;
        this.user = user;
    }

    public int getScore() {
        if (room == null) {
            return 0;
        }

        var game = room.getGame();
        if (game == null) {
            return 0;
        }

        return game.getSpaceshipScore(spaceship);
    }

    public void run() {
        try {
            System.out.println(user.username() + " has joined the server!");
            writer.println("You need to keep a space garbage.");
            writer.println("Your ID is " + getUser().id().id());
            writer.println("Good luck, Commander!");
            room = room.addUser(this);
            if (room.isFull()) {
                Server.Companion.getNotFullRoom();
                new Thread(room::run).start();
            }
            try {
                room.awaitStart();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            var game = room.getGame();
            game.changeSpaceshipDirection(spaceship, Direction.UP);
            while (!room.isGameFinished() && spaceship.getStatus() == Spaceship.Status.ALIVE) {
                String userMessage = reader.readLine();
                switch (userMessage) {
                    case "go" -> {
                        game.moveSpaceship(spaceship);
                        sendMessage(Integer.toString(getScore()));
                    }
                    case "left" -> {
                        game.changeSpaceshipDirection(spaceship, Direction.LEFT);
                        sendMessage("success");
                    }
                    case "right" -> {
                        game.changeSpaceshipDirection(spaceship, Direction.RIGHT);
                        sendMessage("success");
                    }
                    case "up" -> {
                        game.changeSpaceshipDirection(spaceship, Direction.UP);
                        sendMessage("success");
                    }
                    case "down" -> {
                        game.changeSpaceshipDirection(spaceship, Direction.DOWN);
                        sendMessage("success");
                    }
                    case "isAsteroid" -> sendMessage(game.isAsteroidAheadOf(spaceship) ? "t" : "f");
                    case "isGarbage" -> sendMessage(game.isGarbageAheadOf(spaceship) ? "t" : "f");
                    case "isWall" -> sendMessage(game.isWallAheadOf(spaceship) ? "t" : "f");
                    default -> sendMessage("Unknown command");
                }
                var nextSteps = game.incrementSpaceshipSteps(spaceship);
                if (nextSteps.getValue() >= 1500 || getScore() < 0) {
                    died();
                }
            }
        } catch (IOException e) {
            System.out.println("Connection problems with user " + user.username());
        } finally {
            synchronized (spaceship) {
                var game = room.getGame();
                if (game != null) {
                    game.destroySpaceship(spaceship);
                }
            }
            room.notifyIfNoAliveUsers();
        }
    }

    @Override
    public String toString() {
        return String.format("%s %d", user.username(), getScore());
    }

    public User getUser() {
        return user;
    }

    public void sendMessage(String message) {
        writer.println(message);
    }

    public void died() {
        synchronized (spaceship) {
            var game = room.getGame();
            game.destroySpaceship(spaceship);
        }
        this.sendMessage("died");
        String scoreMessage = String.format("You have collected %d score", getScore());
        this.sendMessage(scoreMessage);
    }

    public void setSpaceship(Spaceship spaceship) {
        this.spaceship = spaceship;
    }

    public Spaceship getSpaceship() {
        return spaceship;
    }

    public Room getRoom() {
        return room;
    }
}
