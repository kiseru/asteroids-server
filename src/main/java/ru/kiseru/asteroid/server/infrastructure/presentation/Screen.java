package ru.kiseru.asteroid.server.infrastructure.presentation;

import ru.kiseru.asteroid.server.domain.model.Asteroid;
import ru.kiseru.asteroid.server.domain.model.Garbage;
import ru.kiseru.asteroid.server.domain.model.Point;
import ru.kiseru.asteroid.server.domain.model.Spaceship;
import ru.kiseru.asteroid.server.domain.model.vo.Position;
import ru.kiseru.asteroid.server.domain.model.vo.ScreenSize;

import java.util.Arrays;

public class Screen {

    private final ScreenSize size;
    private final String[][] mainMatrix;

    public Screen(ScreenSize size) {
        this.size = size;
        mainMatrix = new String[size.height() + 2][size.width() + 2];
        generateClearScreen();
    }

    /**
     * Рисует точку на экране, если она видима. Символ отображения зависит от типа точки:
     * астероид отображается символом "A", мусор - "G", корабль - идентификатором пользователя
     *
     * @param point - точка, которую нужно отобразить
     */
    public void drawPoint(Point point) {
        if (point instanceof Asteroid a) {
            if (a.isVisible()) {
                draw(a.getPosition(), "A");
            }
        } else if (point instanceof Garbage g) {
            if (g.isVisible()) {
                draw(g.getPosition(), "G");
            }
        } else if (point instanceof Spaceship s) {
            if (s.isVisible()) {
                draw(s.getPosition(), String.valueOf(s.getUserId().id()));
            }
        }
    }

    /**
     * Рисует на экране точку
     * @param position - по какой координате
     * @param symbol - символ, которым отображается точка
     */
    private synchronized void draw(Position position, String symbol) {
        if (mainMatrix[position.y()][position.x()].equals(".")) {
            mainMatrix[position.y()][position.x()] = symbol;
        } else {
            mainMatrix[position.y()][position.x()] =
                String.format("%s|%s", mainMatrix[position.y()][position.x()], symbol);
        }
    }

    /**
     * Обновляет экран
     */
    public synchronized void update() {
        generateClearScreen();
    }

    /**
     * Отображает экран
     */
    public synchronized String display() {
        StringBuilder result = new StringBuilder();
        for (int i = 1; i < size.height() + 1; i++) {
            for (int j = 1; j < size.width() + 1; j++) {
                result.append(mainMatrix[i][j]);
                result.append("\t");
            }
            result.append("\n");
        }
        return result.toString();
    }

    private void generateClearScreen() {
        for (int i = 0; i < size.height() + 2; i++) {
            if (i == 0 || i == size.height() + 1) {
                Arrays.fill(mainMatrix[i], "*");
            } else {
                Arrays.fill(mainMatrix[i], ".");
                mainMatrix[i][0] = "*";
                mainMatrix[i][size.width() + 1] = "*";
            }
        }
    }

    public ScreenSize getSize() {
        return size;
    }
}
