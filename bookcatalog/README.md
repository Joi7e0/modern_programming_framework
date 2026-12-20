# Каталог книг: core / persistence / web

Каталог книг із пошуком, пагінацією і відгуками. Відгук можна видалити лише протягом 24 годин.
Правила архітектури перевіряє ArchUnit.

Гілки: `main` — лаба 2 (сервлети), `lab3-javalin` — Javalin, `lab4-spring` — Spring Boot (модуль `boot`),
`lab5-mvc` — Spring MVC (JSON), `lab6-thymeleaf` — лаба 6: сторінки на Thymeleaf.

## Лаба 6. Thymeleaf

```bash
mvn clean install            # збирання і тести (або test.bat)
mvn -pl web spring-boot:run  # запуск (або run.bat) -> http://localhost:8080/books
```

| Адреса | Що повертає |
|---|---|
| `GET /books?q=&page=&sort=` | сторінка `books.html`: список книг (`th:each`), «Немає книг» (`th:if`) |
| `GET /books/add` | сторінка `book-form.html`: форма (`th:object`, `th:field`) |
| `POST /books/add` | перевірка полів; помилки — на формі, успіх — redirect на `/books` |
| `/api/books`, `/api/comments` | JSON API з лаби 5 |

Мова береться з `Accept-Language` браузера; перемикач UA / EN у шапці (`?lang=uk|en`, запам'ятовується в cookie).
Тексти — `web/src/main/resources/messages.properties` (українська) і `messages_en.properties`.

```
web/src/main/resources/
├── templates/
│   ├── books.html, book-form.html, error.html
│   └── fragments/header.html (head, header), footer.html
├── static/css/style.css     # світла і темна тема
├── messages.properties, messages_en.properties
└── application.yaml
```

Перевірка: `curl-check.bat` (JSON API і мова сторінки за `Accept-Language`) або `requests.http` (REST Client у VS Code).

## Структура

```
bookcatalog/
├── pom.xml            # parent: модулі core, persistence, web
├── core/              # домен: Book, Comment, Page, порти, сервіси (пошук, додавання книги, відгуки)
├── persistence/       # JDBC/H2: схема, репозиторії (реалізація портів)
└── web/               # Spring MVC + Thymeleaf: контролери, шаблони, JSON API, обробка помилок, тести
```

Залежності йдуть лише до `core`; `web` бачить `persistence` тільки під час виконання.
