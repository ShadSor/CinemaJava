# CinemaJava

Приложение для кинотеатра: фильмы, залы, сеансы и продажа билетов.
Есть веб-интерфейс на сервлетах и консольный интерфейс, данные хранятся в PostgreSQL.

## База данных

Для работы нужен PostgreSQL. Схема создаётся автоматически миграциями Flyway при запуске приложения.

Базу можно поднять в Docker:

```
docker compose up -d db
```

Параметры подключения задаются переменными окружения `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.
По умолчанию используются `jdbc:postgresql://127.0.0.1:5434/cinema`, пользователь `cinema` и пароль `cinema`.

## Веб-версия

```
./gradlew run --console=plain --args="--web"
```

Приложение будет доступно по адресу http://localhost:8080.
Порт можно изменить: `--args="--web --port=8081"`.

## Консольная версия

```
./gradlew run --console=plain
```

На Windows: `gradlew.bat run --console=plain`. Флаг `--console=plain` нужен, чтобы меню нормально читало ввод.

При первом запуске на пустой базе загружаются демо-данные (несколько фильмов, залы, сеансы на завтра и пара билетов).
Чтобы не загружать их: `./gradlew run --console=plain --args="--empty"`.

## Запуск в Docker

```
docker compose up --build
```

Веб-версия будет доступна по адресу http://localhost:8080.
Консольную версию можно запустить так:

```
docker compose run --rm app --empty
```

## Структура

- `domain.entity` — `Movie`, `Hall`, `Screening` (сеанс), `Ticket`, общий `AbstractEntity`
- `domain.exception` — `CinemaException`, `ValidationException`, `NotFoundException`, `DatabaseException`
- `config` — настройка подключения и миграции базы данных
- `repository` — интерфейсы репозиториев, `repository.jdbc` — JDBC-реализации
- `service` — доменные сервисы `MovieService`, `HallService`, `ScreeningService`, `TicketService` с бизнес-правилами, `service.validator` — проверки входных данных
- `ui` — консольный интерфейс; `ui.command` — команды меню (паттерн «Команда»), `ui.Menu` — вызывающая сторона
- `web` — сервлеты и запуск встроенного Tomcat
- `webapp` — JSP-страницы и стили
- `resources/db/migration` — SQL-миграции

## Правила

- Сеанс нельзя назначить в прошлом или поверх другого сеанса в том же зале.
- Билет нельзя продать на занятое место, на начавшийся сеанс или покупателю младше возрастного ограничения фильма.
- Фильм, зал или сеанс нельзя удалить, пока с ними связаны сеансы или проданные билеты.
