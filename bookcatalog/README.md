# Лаба 2. Каталог книг: трирівнева архітектура

Каталог книг із пошуком, пагінацією і відгуками. Відгук можна видалити лише протягом 24 годин.
Правила архітектури перевіряє ArchUnit.

## Запуск

```bash
mvn clean install          # збирання і тести (або test.bat)
mvn -pl web jetty:run      # запуск (або run.bat)
```

Адреса: http://localhost:8080/

## API

| Запит | Коди |
|---|---|
| `GET /books?q=&page=&size=&sort=` | 200, 400 |
| `GET /books/{id}` | 200, 404 |
| `POST /books/{id}/comments` | 201, 400, 404 |
| `DELETE /books/{id}/comments/{commentId}` | 204, 404, 409 |

Помилки — JSON: `{"status":409,"error":"Conflict","message":"…","path":"…"}`

**Лог:** `INFO` — створення/видалення відгуків, `WARN` — 4xx, `ERROR` — 5xx.

## Структура

```
bookcatalog/
├── pom.xml            # parent: модулі core, persistence, web
├── core/              # домен: Book, Comment, Page, PageRequest,
│                      # порти репозиторіїв, сервіси, правило 24 годин
├── persistence/       # JDBC/H2: схема, репозиторії (реалізація портів)
└── web/               # сервлети, JSON-помилки, сторінки, ArchUnit-тести
```

Залежності йдуть лише до `core`; `web` бачить `persistence` тільки під час виконання.

## Лаба 3. Javalin

Той самий HTTP-рівень на мікрофреймворку Javalin 6.7.0: клас `sumdu.edu.ua.web.JavalinBookApp`, порт 7070.
`core` і `persistence` не змінювались, версія на сервлетах лишилась поруч.

```bash
mvn install -DskipTests
mvn -pl web exec:java      # або run-javalin.bat -> http://localhost:7070/books
```

Маршрути ті самі, що в таблиці API, плюс `GET /books/{id}/comments`.
Перевірка маршрутів — файл `requests.http` (розширення REST Client у VS Code).
