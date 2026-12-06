# Лаба 1. Книга відгуків

Сторінка з формою відгуку і списком відгуків. Дані зберігаються в H2 через JDBC.

## Запуск

```bash
mvn jetty:run          # або run.bat на Windows
```
## API

| Запит | Відповідь |
|---|---|
| `GET /comments` | 200, JSON-список (найновіші зверху) |
| `POST /comments` (`author`, `text`) | 204 · 400 валідація · 500 збій БД |

Валідація: `author` ≤ 64 символи, `text` ≤ 1000, обидва обов'язкові.

**БД:** `jdbc:h2:file:./data/guest;AUTO_SERVER=TRUE`

**Лог:** після додавання — `INFO New comment id=… author='…' length=…`

## Структура

```
guestbook/
├── pom.xml                      # war, Java 21, jetty-maven-plugin 11
└── src/main/
    ├── java/ua/edu/guestbook/
    │   ├── AppInit.java         # старт: пул з'єднань H2 + створення таблиці
    │   ├── Comment.java         # модель відгуку
    │   ├── CommentDao.java      # JDBC: читання і додавання
    │   └── CommentsServlet.java # /comments: GET і POST
    ├── resources/logback.xml    # логування
    └── webapp/index.html        # сторінка з формою
```
