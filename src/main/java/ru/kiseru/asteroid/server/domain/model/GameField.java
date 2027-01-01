package ru.kiseru.asteroid.server.domain.model;

import ru.kiseru.asteroid.server.domain.model.vo.ScreenSize;

/**
 * Игровое поле, задающее размер экрана, в пределах которого располагаются объекты игры.
 */
public class GameField {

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
     * Возвращает размер экрана игрового поля.
     *
     * @return размер экрана игрового поля
     */
    public ScreenSize getSize() {
        return size;
    }
}
