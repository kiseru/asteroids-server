package ru.kiseru.asteroid.server.domain.model;

import ru.kiseru.asteroid.server.domain.model.user.UserId;
import ru.kiseru.asteroid.server.domain.model.vo.Direction;
import ru.kiseru.asteroid.server.domain.model.vo.Position;
import ru.kiseru.asteroid.server.domain.model.vo.Score;
import ru.kiseru.asteroid.server.domain.model.vo.Steps;

public class Spaceship extends Point {

    private final UserId userId;

    private Steps steps = new Steps();
    private Score score = new Score();
    private Status status = Status.ALIVE;
    private Direction direction;

    /**
     * Создаёт корабль пользователя в указанной позиции
     *
     * @param position начальная позиция корабля
     * @param userId идентификатор пользователя, которому принадлежит корабль
     */
    public Spaceship(Position position, UserId userId) {
        super(position);
        this.userId = userId;
    }

    /**
     * Делает шаг в текущем направлении
     */
    public void go() {
        position = position.aheadOf(direction);
    }

    /**
     * Увеличивает очки корабля за собранный мусор
     *
     * @throws IllegalStateException если корабль разрушен
     */
    public void addScore() {
        ensureAlive();
        score = score.increaseBy(10);
    }

    /**
     * Уменьшает очки корабля при столкновении
     *
     * @throws IllegalStateException если корабль разрушен
     */
    public void subtractScore() {
        ensureAlive();
        if (score.value() < 0) {
            return;
        }
        score = score.decreaseBy(50);
        if (score.value() < 0 && status == Status.ALIVE) {
            destroy();
        }
    }

    /**
     * Разрушает корабль, делая его неживым и невидимым
     *
     * @throws IllegalStateException если корабль не жив
     */
    public void destroy() {
        ensureAlive();
        status = Status.DESTROYED;
        isVisible = false;
    }

    /**
     * Возвращает позицию, в которую переместится корабль при следующем шаге
     *
     * @return позиция на один шаг впереди в текущем направлении
     */
    public Position positionAhead() {
        return position.aheadOf(direction);
    }

    /**
     * Увеличивает количество шагов корабля на один
     *
     * @return новое количество шагов корабля
     * @throws IllegalStateException если корабль не жив
     * @throws IllegalStateException если достигнут предел шагов
     */
    public Steps incrementSteps() {
        ensureAlive();
        steps = steps.increment();
        return steps;
    }

    /**
     * Проверяет, что корабль жив
     *
     * @throws IllegalStateException если корабль не жив
     */
    private void ensureAlive() {
        if (status != Status.ALIVE) {
            throw new IllegalStateException("spaceship is not alive");
        }
    }

    public Status getStatus() {
        return status;
    }

    public Steps getSteps() {
        return steps;
    }

    public void setSteps(Steps steps) {
        this.steps = steps;
    }

    public Score getScore() {
        return score;
    }

    public void setScore(Score score) {
        this.score = score;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    @Override
    public Type getType() {
        return Type.SPACESHIP;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public UserId getUserId() {
        return userId;
    }

    public enum Status {
        ALIVE,
        DESTROYED
    }
}
