Сервер игры "Asteroids" на Kotlin и Java. Принимает TCP-соединения от клиентов, управляет игровым процессом: регистрацией пользователей, созданием игр (комнат), обработкой команд кораблей (движение, сбор мусора) и рассылкой состояния игры.

## Стек
- Java 21
- Kotlin 2.1.10 (JVM)
- JUnit 5 (junit-jupiter-params, kotlin-test-junit5)
- Gradle 8.14 (Kotlin DSL), wrapper включён

## Язык кода
- Стек смешанный: Java + Kotlin. Миграция Java → Kotlin не выполняется.
- Новый код пишется на Kotlin.
- Существующие Java-классы сохраняются; перевод на Kotlin — только отдельной задачей.

## Конвенции
- Архитектура: Domain Driven Design
- Пакетная структура: `ru.kiseru.asteroid.server.*`, интерфейсы и реализации разделяются (`handler` / `handler.impl`, `service` / `service.impl`).
- Тесты пишутся с JUnit 5 и кладутся в `src/test/kotlin/` зеркально пакету тестируемого класса.
- Тесты должны делиться на блоки: given (подготовка тестовых данных), when (запуск тестируемого метода), then (проверки результата запуска) и when & then (когда нельзя разделить when и then)
- Нельзя оставлять комментарии в коде
- Все циклы и ветвления должны быть обернуто в {}, кроме тернарного оператора
- Javadoc на русском

## Целевая структура пакетов

```
ru.kiseru.asteroid.server
├── domain
│   ├── model
│   │   ├── game        Game (агрегат-корень), GameField, Point (sealed)
│   │   ├── spaceship   Spaceship (агрегат), SpaceshipStatus
│   │   ├── obstacle    Asteroid, Garbage
│   │   ├── user        User, UserId
│   │   └── vo          Position, ScreenSize, Direction, Score, Steps
│   ├── event           AllGarbageCollected, SpaceshipDestroyed, ...
│   ├── service         (доменные сервисы, если логика не влезает в агрегат)
│   └── repository      GameRepository, RoomRepository (интерфейсы)
├── application
│   ├── command/query   (DTO входов/выходов)
│   └── service         GameApplicationService, RoomApplicationService
├── infrastructure
│   ├── network         Server, ConnectionReceiver, UserHandlerAdapter, команды
│   ├── presentation    ScreenRenderer, RatingFormatter
│   ├── persistence     InMemoryGameRepository, InMemoryRoomRepository
│   └── di              Сборка зависимостей (App)
└── App.kt
```

Правило зависимостей: `infrastructure → application → domain`. Домен не зависит ни от чего, кроме стандартной библиотеки.

# Команды
- Сборка проекта: gradlew build
- Запуск тестов: gradlew test
- Запуск сервера: gradlew run