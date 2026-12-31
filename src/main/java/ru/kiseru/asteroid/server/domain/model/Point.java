package ru.kiseru.asteroid.server.domain.model;

import ru.kiseru.asteroid.server.domain.model.vo.Position;

public abstract class Point {

    protected Position position;
    protected boolean isVisible;

    public Point(Position position) {
        this.position = position;
        isVisible = true;
    }

    abstract public Type getType();

    public int getX() {
        return position.x();
    }

    public int getY() {
        return position.y();
    }

    public Position getPosition() {
        return position;
    }

    public boolean isVisible() {
        return isVisible;
    }
}
