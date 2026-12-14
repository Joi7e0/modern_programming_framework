# Каталог книг: core / persistence / web

Каталог книг із пошуком, пагінацією і відгуками. Відгук можна видалити лише протягом 24 годин.
Правила архітектури перевіряє ArchUnit.

Гілки: `main` — лаба 2 (сервлети), `lab3-javalin` — Javalin, `lab4-spring` — Spring Boot (модуль `boot`),
`lab5-mvc` — лаба 5: модуль `web` на Spring MVC.

## Лаба 5. Spring MVC

```bash
mvn clean install            # збирання і тести (або test.bat)
mvn -pl web spring-boot:run  # запуск (або run.bat) -> http://localhost:8080/books
```

Перевірка запитів: `curl-check.bat` (curl, вивід також у `curl-check.log`) або `requests.http` (REST Client у VS Code).

| Запит | Контролер | Коди |
|---|---|---|
| `GET /books?q=&page=&size=&sort=` | `BooksController.list()` | 200, 400 |
| `GET /books/{id}` — книга з відгуками | `BooksController.show()` | 200, 400, 404 |
| `GET /books/{id}/comments` | `BooksController.comments()` | 200, 404 |
| `POST /comments` `{"bookId","author","text"}` | `CommentsController.add()` | 201, 400, 404 |
| `DELETE /books/{id}/comments/{commentId}` | `BooksController.deleteComment()` | 204, 404, 409 |

Помилки — JSON: `{"status":409,"error":"Conflict","message":"…","path":"…"}` (`ApiExceptionHandler`).

| Клас | Роль |
|---|---|
| `BookCatalogApplication` | `@SpringBootApplication`, `main()`; DispatcherServlet реєструється автоматично |
| `config/WebConfig` | `@EnableWebMvc`, перехоплювач запитів, JSON за замовчуванням |
| `config/CoreConfig` | `@Bean`: сервіси core, репозиторії persistence (через ServiceLoader) |
| `controller/*` | `@RestController` / `@Controller` + `@ResponseBody` замість сервлетів |
| `dto/*` | моделі відповіді й запиту (`BookDetails`, `CommentView`, `CommentRequest`) |
| `http/*` | `ApiExceptionHandler`, `ApiError`, `RequestLogInterceptor` |

Налаштування — `web/src/main/resources/application.yaml` (порт, URL БД, розмір сторінки). БД лежить у `web/data/`.

## Структура

```
bookcatalog/
├── pom.xml            # parent: модулі core, persistence, web
├── core/              # домен: Book, Comment, Page, порти, сервіси, правила валідації
├── persistence/       # JDBC/H2: схема, репозиторії (реалізація портів)
└── web/               # Spring MVC: контролери, конфігурація, обробка помилок, тести
```

Залежності йдуть лише до `core`; `web` бачить `persistence` тільки під час виконання.
