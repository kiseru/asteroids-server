package ru.kiseru.asteroid.server.domain.model;

import ru.kiseru.asteroid.server.domain.model.vo.Position;

public class Asteroid extends Point implements Crashable {

    public Asteroid(Position position) {
        super(position);
    }

    public void crash() {
        this.isVisible = false;
    }

    @Override
    public Type getType() {
        return Type.ASTEROID;
    }
}
