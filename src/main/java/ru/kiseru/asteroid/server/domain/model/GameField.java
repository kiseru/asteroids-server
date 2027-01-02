package ru.kiseru.asteroid.server.domain.model;

import ru.kiseru.asteroid.server.domain.model.vo.ScreenSize;

import java.util.ArrayList;
import java.util.List;

/**
 * Игровое поле, задающее размер экрана, в пределах которого располагаются объекты игры.
 */
public class GameField {

    private final List<Point> points = new ArrayList<>();

    private final ScreenSize size;

    /**
     * Создает игровое поле с переданным размером экрана.
     *
     * @param size размер экрана игрового поля
     */
    public GameField(ScreenSize size) {
        this.size = size;
    }

    /**
     * Добавляет точку на игровое поле.
     *
     * @param newPoint точка для добавления
     */
    public void addPoint(Point newPoint) {
        var newPointPosition = newPoint.getPosition();
        if (!size.isInBounds(newPointPosition)) {
            throw new IllegalArgumentException("Point position is out of bounds");
        }

        var isPositionBusy = points.stream()
            .anyMatch(point -> newPointPosition.equals(point.getPosition()));
        if (isPositionBusy) {
            throw new IllegalStateException("Position is already occupied");
        }

        points.add(newPoint);
    }

    /**
     * Возвращает список точек, расположенных на игровом поле.
     *
     * @return список точек игрового поля
     */
    public List<Point> getPoints() {
        return points;
    }

    /**
     * Возвращает размер экрана игрового поля.
     *
     * @return размер экрана игрового поля
     */
    public ScreenSize getSize() {
        return size;
    }
}
