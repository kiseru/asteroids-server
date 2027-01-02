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
