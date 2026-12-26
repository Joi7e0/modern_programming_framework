# Каталог книг: core / persistence / web

Каталог книг із пошуком, пагінацією і відгуками. Відгук можна видалити лише протягом 24 годин.
Правила архітектури перевіряє ArchUnit.

Гілки: `main` — лаба 2 (сервлети), `lab3-javalin` — Javalin, `lab4-spring` — Spring Boot (модуль `boot`),
`lab5-mvc` — Spring MVC (JSON), `lab6-thymeleaf` — сторінки на Thymeleaf,
`lab7-freemarker` — лаба 7: лист про нову книгу (FreeMarker + Gmail SMTP),
`lab8-jpa` — лаба 8: JPA/Hibernate, Spring Data, Flyway, користувачі та їхні коментарі,
`lab9-security` — лаба 9: Spring Security (вхід, реєстрація, ролі USER / ADMIN),
`lab10-exceptions` — лаба 10: власні винятки, глобальний обробник помилок, AOP, Mockito-тести.
`deploy` — комплексна лаба: розгортання на Render (Docker + PostgreSQL), Actuator, GitHub Actions.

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

## Лаба 8. JPA, Hibernate, Flyway

JDBC-код прибрано: дані читаються і пишуться через JPA/Hibernate і Spring Data. Схему БД створює Flyway.
Порти лишаються в `core`, адаптери на Spring Data - у `persistence`, тому `core` не знає про JPA.

| Що | Де |
|---|---|
| Сутності `BookEntity`, `UserEntity`, `CommentEntity` (`@OneToMany` / `@ManyToOne`, LAZY, `CascadeType.ALL`) | `persistence/.../entity` |
| `BookRepository`, `UserRepository`, `CommentRepository` (`findByUserId`) | `persistence/.../repository` |
| Адаптери портів core на Spring Data | `persistence/.../adapter` |
| Міграції `V1__init.sql` (таблиці і ключі), `V2__test_data.sql` (15 книг, 4 користувачі, 8 відгуків) | `persistence/src/main/resources/db/migration` |
| `@Transactional` (jakarta) у сервісах core | `core/.../service` |

Нові сторінки: `/books/{id}` (книга, відгуки, форма відгуку, видалення книги), `/users`, `/users/{id}/comments`.
H2 Console: http://localhost:8080/h2-console, JDBC URL `jdbc:h2:file:./data/library;AUTO_SERVER=TRUE`, користувач `sa`, пароль порожній.
Нова база - файл `web/data/library.mv.db`; стара `web/data/catalog.mv.db` більше не використовується.
Тестові користувачі: `olena`, `andriy`, `iryna`, `maksym` (у БД - хеш BCrypt пароля `password`).

## Лаба 9. Spring Security

| Що | Де |
|---|---|
| `SecurityConfig`: два ланцюжки фільтрів - `/api/**` (HTTP Basic, 401 для гостя) і сайт (форма `/login`, вихід, CSRF) | `web/.../config` |
| `DbUserDetailsService` - користувачі з БД через `UserService` core, паролі BCrypt | `web/.../security` |
| `AuthController`, шаблони `auth/login.html`, `auth/register.html` | `web/.../controller`, `templates/auth` |
| `@RolesAllowed` у `CatalogService`, `CommentService` (`@EnableMethodSecurity(jsr250Enabled = true)`) | `core/.../service` |
| Міграція `V3__plain_bcrypt_passwords.sql` - хеші тестових користувачів без префікса `{bcrypt}` | `persistence/.../db/migration` |

Ролі: гість бачить лише `/login` і `/register`; USER переглядає книги і пише відгуки; ADMIN ще додає і видаляє книги,
видаляє відгуки, відкриває H2 Console. Без прав - 403, API без входу - 401.
Тестові користувачі: `olena`, `andriy`, `iryna` (USER), `maksym` (ADMIN), пароль `password`.
Перевірка API: `curl-check.bat` (сервер має бути запущений).

## Комплексна лаба. Розгортання на Render

| Що | Де |
|---|---|
| Код | GitHub, гілка `deploy` (Render деплоїть її після кожного push) |
| Застосунок | Render Web Service, середовище Docker (`web/Dockerfile`, контекст `bookcatalog`) |
| База | Render PostgreSQL; схема і тестові дані - міграції Flyway V1-V3 |
| Підключення до БД | змінні середовища `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` |
| Профіль | `prod` (`application-prod.yaml`), вмикається в Dockerfile |
| Health-check | `GET /actuator/health` -> `{"status":"UP"}` (без входу) |
| CI | `.github/workflows/ci.yml`: `mvn verify` (усі тести) + JAR `bookcatalog-web` як артефакт |

Змінні середовища Web Service на Render:

| Змінна | Значення |
|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://<host з Internal Database URL>:5432/<ім'я БД>` |
| `SPRING_DATASOURCE_USERNAME` | користувач БД |
| `SPRING_DATASOURCE_PASSWORD` | пароль БД |
| `APP_BASE_URL` | публічна адреса, наприклад `https://bookcatalog-xxxx.onrender.com` |

Локально все як раніше: без цих змінних застосунок бере H2-файл `web/data/library`.
Пошта на безкоштовному Render вимкнена (там заблоковано SMTP-порти), листи працюють лише локально.
Таблиці хмарної БД: `setup-psql.bat` (один раз), `db.local.bat` з External Database URL, потім `db-check.bat` -> `db-check.log`.

## Лаба 10. Винятки, AOP, тестування

| Що | Де |
|---|---|
| `CommentService.delete(bookId, commentId, createdAt)`: перевірки, потім `repo.delete(bookId, commentId)` | `core/.../service` |
| `InvalidCommentDeleteException`, `CommentTooOldException`, `BookNotFoundException` | `core/.../error` |
| `GlobalApiExceptionHandler` (`@RestControllerAdvice`): виняток -> статус + `{"error", "status", "path"}` + лог | `web/.../http` |
| `CommentsController`: `POST /comments/delete?bookId=&commentId=&createdAt=` (ADMIN, HTTP Basic) | `web/.../controller/api` |
| `CommentServiceLoggingAspect` (`@Around`): аргументи, час, помилка `CommentService.delete` | `web/.../aop` |
| `PageExceptionHandler` (`@ControllerAdvice`): помилка сторінки -> редирект на `/problem` з повідомленням | `web/.../controller` |
| Тести: `CommentServiceTest` (Mockito), `CommentDeleteExceptionIT` (`@MockitoBean`), `CommentsDeleteEndpointTest` | `core/src/test`, `web/src/test` |

| Запит | Відповідь |
|---|---|
| id <= 0, немає `createdAt` або `createdAt` не збігається з БД | 400 `InvalidCommentDeleteException` |
| `createdAt` старше 24 годин | 400 "Коментар створено більше ніж 24 години тому і не може бути видалений" |
| книги немає / відгуку немає в книзі | 404 |
| USER / гість | 403 / 401 |
| усе правильно | 200 `{"deleted": true, ...}` |

Сервіс бере `createdAt` із запиту, але видаляє лише тоді, коли дата збігається з датою в БД.
Перевірка: `test.bat`, потім `run.bat` і `curl-check.bat` (кроки 8-16); рядки `[AOP]` - у `run.log`.

## Структура

```
bookcatalog/
├── pom.xml            # parent: модулі core, persistence, web
├── core/              # домен: Book, Comment, User, Page, порти, сервіси (книги, відгуки, користувачі)
├── persistence/       # JPA/Hibernate + Spring Data + Flyway (H2): сутності, репозиторії, адаптери портів, міграції
└── web/               # Spring MVC + Thymeleaf + FreeMarker-листи: контролери, шаблони, JSON API, пошта, тести
```

Залежності йдуть лише до `core`; `web` бачить `persistence` тільки під час виконання.
