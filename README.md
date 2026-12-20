# Кадр · Online Cinema

[GitHub repository](https://github.com/abbasnurgazyev070724-cyber/OnlineCinema) · Java 21 · Spring Boot 4.2.0 · JdbcTemplate · H2

Кинотеатр короткой анимации. Зритель ищет фильмы по названию и жанру, сортирует их по рейтингу, году или цене, совершает учебную покупку и смотрит видео в своей коллекции. Администратор управляет каталогом и привязывает к карточке один из шести встроенных 12-секундных роликов. Цены указаны в тенге. Реальных платежей нет.

![Каталог](docs/catalog.jpg)

## Build and run

Нужны JDK 21 и интернет для первого скачивания зависимостей. Из корня проекта с Maven 3.9+ выполните

```sh
mvn spring-boot:run
```

Без установленного Maven используйте wrapper. Для Windows PowerShell выполните ` .\mvnw.cmd spring-boot:run`, для Linux или macOS — `./mvnw spring-boot:run`. В IntelliJ IDEA откройте pom.xml как проект Maven, выберите SDK 21 и запустите CinemaApplication.

Откройте [127.0.0.1:8080](http://127.0.0.1:8080). Остановите приложение через Ctrl+C. Если порт занят, запустите собранный JAR с аргументом `--server.port=8090` и откройте порт 8090.

```sh
mvn test
mvn package
java -jar target/online-cinema-1.0.0.jar
```

После сборки JAR работает офлайн с Java 21. Для запуска в Windows можно использовать Start.cmd. Он ищет готовый JAR рядом с собой или в target и при необходимости запускает Maven Wrapper.

## Демо-аккаунты

| Роль | Логин | Пароль | Возможности |
|---|---|---|---|
| Зритель | viewer | movie-demo | Покупка, просмотр, история |
| Второй зритель | guest | movie-demo | Независимая коллекция |
| Администратор | admin | screen-demo | Создание, изменение и удаление фильмов |

Без входа доступен каталог. Для демонстрации купите фильм под viewer, запустите его из коллекции, затем выйдите и войдите под admin. Нажмите «Добавить фильм». Для редактирования и удаления нажмите карточку в разделе «Управление». Купленные фильмы защищены от удаления.

Демо настроено на 127.0.0.1. Учётные записи Spring Security хранятся в памяти. Пароли для локального показа публичны, их можно заменить переменными окружения CINEMA_ADMIN_PASSWORD и CINEMA_VIEWER_PASSWORD. Перед размещением в интернете потребуется заменить демо-аутентификацию и убрать подсказку демо-пароля из формы.

## Архитектура и данные

- `domain` содержит неизменяемые Java records Movie и Purchase. Movie копирует коллекцию жанров через Set.copyOf. Методы equals, hashCode и toString генерируются по компонентам записи.
- `web` обрабатывает HTTP, права ролей, CSRF и преобразование ошибок в JSON.
- `service` содержит правила цены, рейтинга, года, доступа и границы транзакций. CinemaException различает неверные данные, отсутствие объекта, конфликт и запрет доступа.
- `repository` определяет интерфейс CinemaRepository. JdbcCinemaRepository выполняет параметризованные запросы JdbcTemplate. Spring внедряет зависимости через конструкторы.
- `src/main/resources/static` содержит HTML, CSS и JavaScript. Видео лежат вне static, доступ к ним проверяет сервис.
- [application.properties](src/main/resources/application.properties) задаёт файловую H2 в ./data/cinema.mv.db относительно рабочего каталога. [schema.sql](src/main/resources/schema.sql) создаёт таблицы и ограничения. [data.sql](src/main/resources/data.sql) однократно добавляет фильмы через seed_history. Для сохранения изменений при перезапуске используйте один рабочий каталог.
- [CinemaTests](src/test/java/cinema/CinemaTests.java) проверяет CRUD, валидацию, дубликаты, доступ, историю цены и защиту покупок на изолированной H2 в памяти.

```mermaid
erDiagram
    VIEWERS ||--o{ PURCHASES : makes
    MOVIES ||--o{ PURCHASES : appears_in
    MOVIES ||--o{ MOVIE_GENRES : has
    GENRES ||--o{ MOVIE_GENRES : classifies
```

Один зритель имеет много покупок (1:N). Фильм и жанр связаны через movie_genres (N:M). Составной ключ purchases(viewer, movie_id) блокирует повторную покупку. Поле paid сохраняет цену на момент операции.

## Endpoints

| Метод | URL | Доступ и результат |
|---|---|---|
| GET | / | Интерфейс, вкладки /#catalog, /#library и /#admin |
| GET | /api/session | Логин, признак администратора и CSRF-токен |
| POST | /login | Форма username, password, успех 204 |
| POST | /logout | Завершение сессии, 204 |
| GET | /api/movies | Публичный каталог |
| GET | /api/movies/{id} | Карточка фильма |
| GET | /api/genres | Справочник жанров |
| GET | /api/library | Покупки текущего зрителя |
| POST | /api/library/{id} | Зритель покупает фильм, 201 |
| GET | /api/library/{id}/video | Видео MP4 для владельца покупки |
| POST | /api/admin/movies | Администратор создаёт фильм, 201 |
| PUT | /api/admin/movies/{id} | Администратор заменяет данные, 200 |
| DELETE | /api/admin/movies/{id} | Администратор удаляет фильм, 204 |

Перед POST, PUT или DELETE получите token через GET /api/session и передайте его в заголовке X-CSRF-TOKEN с той же сессионной cookie. После входа или выхода запросите новый токен. Идентификатор в путях обозначает фильм. Для создания и обновления используйте Content-Type application/json и тело вида

```json
{
  "title": "Сумерки",
  "year": 2024,
  "rating": 8.5,
  "price": 350,
  "synopsis": "Закат над горным перевалом.",
  "clip": 1,
  "genres": ["Драма", "Путешествия"]
}
```

Ошибки HTTP включают 400 для неверных полей, 401 без входа, 403 при отсутствии прав или CSRF-токена, 404 для неизвестного фильма и 409 при конфликте данных.
