package ru.kiseru.asteroid.server.domain.model;

import ru.kiseru.asteroid.server.domain.model.user.UserId;
import ru.kiseru.asteroid.server.domain.model.vo.Direction;
import ru.kiseru.asteroid.server.domain.model.vo.Position;
import ru.kiseru.asteroid.server.domain.model.vo.Steps;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class Game {

    private final GameField gameField;
    private final List<Spaceship> spaceships = new ArrayList<>();
    private final AtomicInteger collectedGarbageCount = new AtomicInteger(0);
    private final int garbageNumber;
    private final Runnable onAllGarbageCollected;

    /**
     * Конструктор создания игровой сессии с обработчиком сбора всего мусора
     * @param gameField - игровое поле
     * @param garbageNumber - количество мусора для первоначальной генерации
     * @param asteroidNumber - количество астероидов для первоначальной генерации
     * @param onAllGarbageCollected - действие, выполняемое при сборе всего мусора
     */
    public Game(GameField gameField, int garbageNumber, int asteroidNumber, Runnable onAllGarbageCollected) {
        this.garbageNumber = garbageNumber;
        this.gameField = gameField;
        this.onAllGarbageCollected = onAllGarbageCollected;

        // генерируем мусор
        var points = gameField.getPoints();
        for (int i = 0; i < garbageNumber; i++) {
            Garbage garbage = new Garbage(generateUniqueRandomCoordinates());
            points.add(garbage);
        }
        // генерируем астероиды
        for (int i = 0; i < asteroidNumber; i++) {
            Asteroid asteroid = new Asteroid(generateUniqueRandomCoordinates());
            points.add(asteroid);
        }
    }

    /**
     * Создает корабль на свободных координатах и регистрирует его в игре
     *
     * @param userId - идентификатор пользователя, которому принадлежит корабль
     * @return созданный и зарегистрированный корабль
     */
    public Spaceship registerSpaceship(UserId userId) {
        var spaceship = new Spaceship(generateUniqueRandomCoordinates(), userId);
        var points = gameField.getPoints();
        points.add(spaceship);
        spaceships.add(spaceship);
        return spaceship;
    }

    /**
     * Перемещает корабль на один шаг в текущем направлении и обновляет состояние игры
     *
     * @param spaceship - корабль, который совершает шаг
     */
    public void moveSpaceship(Spaceship spaceship) {
        spaceship.go();
        refresh();
    }

    /**
     * Меняет направление корабля на переданное направление
     *
     * @param spaceship - корабль, которому меняют направление
     * @param direction - новое направление корабля
     */
    public void changeSpaceshipDirection(Spaceship spaceship, Direction direction) {
        spaceship.setDirection(direction);
    }

    /**
     * Выполняет один шаг игрового цикла: проверяет столкновения всех кораблей с объектами на экране и со стеной
     */
    public synchronized void refresh() {
        spaceships.forEach(this::check);
    }

    /**
     * Проверяет столкновения корабля с объектами на экране и со стеной и применяет последствия столкновения
     *
     * @param spaceship - корабль, для которого проверяются столкновения
     */
    private void check(Spaceship spaceship) {
        var isCollision = false;
        Point collisionPoint = null;
        var points = gameField.getPoints();
        for (var point : points) {
            if (point.getType() != Type.SPACESHIP &&
                    point.isVisible() &&
                    point.getPosition().equals(spaceship.getPosition())) {
                isCollision = true;
                collisionPoint = point;
                break;
            }
        }
        if (isCollision) {
            crash(collisionPoint.getType(), spaceship);
            ((Crashable) collisionPoint).crash();
        } else {
            // проверка на столкновение со стеной
            if (!gameField.getSize().isInBounds(spaceship.getPosition())) {
                crash(Type.WALL, spaceship);
            }
        }
    }

    /**
     * Вызывается при выявлении столкновения корабля с чем-либо
     *
     * @param type      - тип объекта, с которым произошло столкновение
     * @param spaceship - корабль, столкнувшийся с объектом
     */
    private synchronized void crash(Type type, Spaceship spaceship) {
        if (type == Type.ASTEROID) {
            spaceship.subtractScore();
        } else if (type == Type.GARBAGE) {
            spaceship.addScore();
            var collected = incrementCollectedGarbageCount();
            if (collected >= getGarbageNumber()) {
                onAllGarbageCollected.run();
            }
        } else if (type == Type.WALL) {
            // возвращаемся назад, чтобы не находится на стене
            var position = spaceship.getPosition();
            spaceship.setPosition(position.aheadOf(spaceship.getDirection().opposite()));
            spaceship.subtractScore();
        }
    }

    public boolean isAnyoneAlive() {
        return gameField.getPoints()
            .stream()
            .filter(point -> point.getType() == Type.SPACESHIP)
            .anyMatch(point -> point instanceof Spaceship s && s.getStatus() == Spaceship.Status.ALIVE);
    }

    private Position generateUniqueRandomCoordinates() {
        Random random = new Random();
        Position randomPosition = null;
        // если по случайно созданным координатам уже что-то находится (или они ещё не сгенерированы)
        while (randomPosition == null || isGameObjectsContainsCoordinates(randomPosition))
            // генерируем новые координаты
            randomPosition = new Position(random.nextInt(gameField.getSize().width()) + 1, random.nextInt(gameField.getSize().height()) + 1);
        return randomPosition;
    }

    private boolean isGameObjectsContainsCoordinates(Position position) {
        return gameField.getPoints()
            .stream()
            .anyMatch(p -> p.getPosition().equals(position));
    }

    public List<Point> getPointsOnScreen() {
        return gameField.getPoints();
    }

    public int getGarbageNumber() {
        return garbageNumber;
    }

    public int incrementCollectedGarbageCount() {
        return collectedGarbageCount.incrementAndGet();
    }

    /**
     * Проверяет, что на позиции впереди корабля находится астероид
     *
     * @param spaceship - корабль, для которого проверяется курс
     * @return {@code true}, если следующий шаг приведёт к столкновению с астероидом
     */
    public boolean isAsteroidAheadOf(Spaceship spaceship) {
        var asteroidPositions = gameField.getPoints()
            .stream()
            .filter(p -> p.getType() == Type.ASTEROID)
            .map(Point::getPosition)
            .collect(Collectors.toList());
        return checkContaining(spaceship, asteroidPositions);
    }

    /**
     * Проверяет, что на позиции впереди корабля находится мусор
     *
     * @param spaceship - корабль, для которого проверяется курс
     * @return {@code true}, если следующий шаг приведёт к сбору мусора
     */
    public boolean isGarbageAheadOf(Spaceship spaceship) {
        List<Position> garbagePositions = gameField.getPoints()
            .stream()
            .filter(p -> p.getType() == Type.GARBAGE)
            .map(Point::getPosition)
            .collect(Collectors.toList());
        return checkContaining(spaceship, garbagePositions);
    }

    /**
     * Проверяет, что на позиции впереди корабля находится стена
     *
     * @param spaceship - корабль, для которого проверяется курс
     * @return {@code true}, если следующий шаг приведёт корабль к границе экрана
     */
    public boolean isWallAheadOf(Spaceship spaceship) {
        return switch (spaceship.getDirection()) {
            case UP -> spaceship.getY() == 1;
            case RIGHT -> spaceship.getX() == gameField.getSize().width();
            case DOWN -> spaceship.getY() == gameField.getSize().height();
            case LEFT -> spaceship.getX() == 1;
        };
    }

    /**
     * Проверяет, что позиция впереди корабля совпадает с одной из переданных позиций
     *
     * @param spaceship - корабль, для которого проверяется курс
     * @param positions - список позиций, с которыми сравнивается позиция впереди корабля
     * @return {@code true}, если позиция впереди корабля содержится в списке позиций
     */
    private boolean checkContaining(Spaceship spaceship, List<Position> positions) {
        var position = spaceship.positionAhead();
        return positions.contains(position);
    }

    /**
     * Уничтожает переданный корабль, если он существует и находится в живом состоянии
     *
     * @param spaceship - корабль, который необходимо уничтожить
     */
    public void destroySpaceship(Spaceship spaceship) {
        if (spaceship != null && spaceship.getStatus() == Spaceship.Status.ALIVE) {
            spaceship.destroy();
        }
    }

    /**
     * Увеличивает количество шагов корабля на один и сохраняет новое значение в корабле
     *
     * @param spaceship - корабль, для которого увеличивается количество шагов
     * @return новое количество шагов корабля
     * @throws IllegalStateException если достигнут предел шагов
     */
    public Steps incrementSpaceshipSteps(Spaceship spaceship) {
        return spaceship.incrementSteps();
    }

    /**
     * Возвращает текущее количество очков переданного корабля
     *
     * @param spaceship - корабль, для которого запрашивается счёт
     * @return количество очков корабля или {@code 0}, если корабль равен {@code null}
     */
    public int getSpaceshipScore(Spaceship spaceship) {
        if (spaceship == null) {
            return 0;
        }

        return spaceship.getScore().value();
    }
}
