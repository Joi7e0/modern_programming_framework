# Каталог книг: core / persistence / web

Каталог книг із пошуком, пагінацією і відгуками. Відгук можна видалити лише протягом 24 годин.
Правила архітектури перевіряє ArchUnit.

Гілки: `main` — лаба 2 (сервлети), `lab3-javalin` — Javalin, `lab4-spring` — Spring Boot (модуль `boot`),
`lab5-mvc` — Spring MVC (JSON), `lab6-thymeleaf` — сторінки на Thymeleaf,
`lab7-freemarker` — лаба 7: лист про нову книгу (FreeMarker + Gmail SMTP).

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

## Лаба 7. FreeMarker і лист через Gmail

Після додавання книги через форму `/books/add` застосунок надсилає HTML-лист «Нова книга в каталозі».
Сторінки лишаються на Thymeleaf, FreeMarker використовується лише для листа.

| Файл | Роль |
|---|---|
| `web/.../mail/EmailFreemarkerConfig` | окрема конфігурація FreeMarker, шаблони з `resources/mail-templates/` |
| `web/.../mail/EmailTemplateProcessor` | рендерить `.ftl` з моделлю в HTML |
| `web/.../mail/MailService` | модель листа, `MimeMessageHelper`, надсилання через `JavaMailSender` |
| `web/src/main/resources/mail-templates/new_book.ftl` | шаблон листа: змінні, «Раритетне видання!» (`<#if>`), логотип, футер |
| `web/src/main/resources/static/img/logo.png` | логотип, у листі — через raw-URL з GitHub |

Налаштування пошти (Gmail, потрібен App Password):

1. Скопіювати `mail.local.bat.example` у `mail.local.bat` і вписати `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_TO`.
2. `mail.local.bat` є в `.gitignore` і в репозиторій не потрапляє; `run.bat` читає його сам.
3. Без `mail.local.bat` книга додається, а надсилання листа просто вимкнене.

Якщо SMTP відмовив (неправильний пароль, немає мережі), книга все одно зберігається,
на сторінці з'являється попередження, а причина — у лозі (`run.log`).

## Структура

```
bookcatalog/
├── pom.xml            # parent: модулі core, persistence, web
├── core/              # домен: Book, Comment, Page, порти, сервіси (пошук, додавання книги, відгуки)
├── persistence/       # JDBC/H2: схема, репозиторії (реалізація портів)
└── web/               # Spring MVC + Thymeleaf + FreeMarker-листи: контролери, шаблони, JSON API, пошта, тести
```

Залежності йдуть лише до `core`; `web` бачить `persistence` тільки під час виконання.
