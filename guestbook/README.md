# Книга відгуків (Maven + Jetty 11 + JDBC/H2)

Навчальний веб-додаток на Jakarta Servlet: одна сторінка з формою відгуку та списком відгуків,
JSON-ендпоїнт `/comments`, збереження в H2 через JDBC, логування через SLF4J + Logback.

## Версії

| Компонент | Версія |
|---|---|
| JDK | Eclipse Temurin 21.0.13.1+2 (`<release>21</release>`) |
| Maven | 3.9.11 |
| ОС (перевірено) | Windows 11, x64 |
| Jetty (jetty-maven-plugin) | 11.0.24 (Jakarta Servlet 5.0) |
| jakarta.servlet-api | 5.0.0 (`provided`) |
| H2 | 2.3.232 |
| jackson-databind | 2.18.2 |
| slf4j-api / logback-classic | 2.0.16 / 1.5.12 |

> Перевірити свої версії: `java -version`, `mvn -version`.

## Запуск

```bash
mvn jetty:run
```

Після рядка `Started Server@...` відкрити **http://localhost:8080/**
(контекст задано як `/` у `pom.xml`; якщо прибрати `<contextPath>`, адреса буде `http://localhost:8080/guestbook`).

Зупинка: `Ctrl+C`. Зібрати WAR без запуску: `mvn package` → `target/guestbook.war`.

### Запуск на Windows без встановлених JDK/Maven

* `setup-tools.bat` завантажує портативні Temurin JDK 21 і Maven 3.9.11 у `..\tools` (без інсталяції й прав адміністратора).
* `run.bat` бере JDK і Maven з `..\tools`, записує їхні версії у `versions.txt` і запускає `mvn -B jetty:run`.
  Вивід дублюється у `run.log`.

## База даних

* JDBC URL: `jdbc:h2:file:./data/guest;AUTO_SERVER=TRUE`
* Файл БД: `./data/guest.mv.db` відносно каталогу, з якого запущено `mvn jetty:run` (тобто корінь проєкту).
  Абсолютний шлях друкується в лог під час старту.
* Користувач `sa`, пароль порожній.
* `AUTO_SERVER=TRUE` дозволяє одночасно під'єднатися до тієї ж БД іншим клієнтом (наприклад, H2 Console або IDE),
  поки працює додаток.

DDL (виконується автоматично при старті в `AppInit`):

```sql
CREATE TABLE IF NOT EXISTS comments (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    author     VARCHAR(64)   NOT NULL,
    text       VARCHAR(1000) NOT NULL,
    created_at TIMESTAMP     DEFAULT CURRENT_TIMESTAMP NOT NULL
);
```

## Ендпоїнти

| Метод | Шлях | Опис | Відповідь |
|---|---|---|---|
| `GET` | `/` | HTML-сторінка з формою та списком | 200, `text/html` |
| `GET` | `/comments` | Список відгуків, найновіші зверху | 200, `application/json` |
| `POST` | `/comments` | Додати відгук (`author`, `text`) | **204** без тіла / **400** валідація / **500** збій БД |

`POST /comments` приймає форму (`application/x-www-form-urlencoded`) або JSON.

Правила валідації: `author` — обов'язково, ≤ 64 символи; `text` — обов'язково, ≤ 1000 символів
(пробіли на початку й у кінці відкидаються).

Приклад відповіді `GET /comments`:

```json
[
  {"id":2,"author":"Олена","text":"Все працює!","createdAt":"2026-12-06T18:02:11"},
  {"id":1,"author":"Іван","text":"Перший відгук","createdAt":"2026-12-06T18:01:40"}
]
```

Перевірка з консолі:

```bash
curl -i -X POST -d "author=Іван" -d "text=Перший відгук" http://localhost:8080/comments   # 204
curl -i -X POST -H "Content-Type: application/json" \
     -d '{"author":"Олена","text":"Все працює!"}' http://localhost:8080/comments           # 204
curl -i -X POST -d "author=" -d "text=без автора" http://localhost:8080/comments          # 400
curl -s http://localhost:8080/comments                                                    # JSON
```

## Логування

Після успішного додавання в консоль пишеться один рядок рівня `INFO`:

```
18:02:11.415 INFO  [qtp...-35] u.e.g.CommentsServlet - New comment id=2 author='Олена' length=11
```

Інші події: `INFO` про ініціалізацію БД під час старту, `WARN` про помилку валідації, `ERROR` (зі стек-трейсом) про збій БД.
Налаштування — `src/main/resources/logback.xml` (пакет `ua.edu.guestbook` на рівні `INFO`, решта — `WARN`).

## Структура проєкту

```
guestbook/
├── pom.xml                                   # packaging=war, compiler (release 21), jetty-maven-plugin 11
└── src/main/
    ├── java/ua/edu/guestbook/
    │   ├── AppInit.java                      # @WebListener: пул з'єднань H2 + DDL при старті
    │   ├── Comment.java                      # record-модель (серіалізується в JSON)
    │   ├── CommentDao.java                   # JDBC: findAll(), insert()
    │   └── CommentsServlet.java              # @WebServlet("/comments"): doGet / doPost
    ├── resources/logback.xml                 # конфігурація логування
    └── webapp/index.html                     # сторінка з формою (fetch → /comments)
```

Шлях HTTP-запиту: Jetty приймає з'єднання → за URL обирає сервлет (`/comments` → `CommentsServlet`,
решта → `DefaultServlet`, що віддає `index.html`) → `HttpServlet.service()` за HTTP-методом викликає `doGet()` або `doPost()`
→ сервлет звертається до `CommentDao` → JDBC → H2 → формує статус і (за потреби) JSON-тіло.

## Результати перевірки (06.12.2026, Windows 11)

| Перевірка | Очікування | Результат |
|---|---|---|
| `mvn jetty:run` | сервер на :8080 | `Started Server@... {0.0.0.0:8080}`, старт за ~74 с (перший запуск із завантаженням залежностей) |
| Ініціалізація БД | файл створено | `C:\Users\havrylov\source\guestbook\data\guest.mv.db` |
| 3 × `POST /comments` (форма) | 204 | 204 No Content ×3, лог `INFO New comment id=1..3` |
| `GET /comments` | JSON, останні зверху | 200, `application/json;charset=utf-8`, порядок id 3 → 2 → 1 |
| Порожній `author` | 400 | 400 `{"error":"author is required"}` |
| `text` з пробілів | 400 | 400 `{"error":"text is required"}` |
| `author` 65 символів | 400 | 400 `author must be at most 64 characters` |
| `text` 1001 символ | 400 | 400 `text must be at most 1000 characters` |
| Некоректний JSON | 400 | 400 `{"error":"Malformed JSON"}` |

## Скріншоти

**Сторінка з трьома відгуками:**

![Сторінка](docs/page.png)

**Консоль із логом `New comment ...`:**

![Лог](docs/log.png)

---

## Відповіді на контрольні питання

### 1. Яка різниця між `doGet()` і `doPost()` у `CommentsServlet`?

Обидва методи викликає `HttpServlet.service()` залежно від HTTP-методу запиту до `/comments`.

* **`doGet()`** лише *читає* дані: бере всі записи з БД (`ORDER BY id DESC`, тобто найновіші зверху),
  серіалізує їх Jackson'ом у JSON-масив і повертає `200 OK` з `Content-Type: application/json`.
  Він безпечний та ідемпотентний: повторний виклик не змінює стан сервера.
* **`doPost()`** *змінює* стан: зчитує `author` і `text` (з параметрів форми або з JSON-тіла),
  обрізає пробіли, валідує (обов'язковість і довжина), вставляє рядок через `PreparedStatement`,
  пише `INFO`-лог і повертає `204 No Content` без тіла. Він не ідемпотентний: кожен виклик створює новий запис.
  При помилках повертає `400` або `500` з коротким JSON `{"error": "..."}`.

### 2. Як ініціалізується база даних? Яку роль відіграє `AppInit`?

`AppInit` реалізує `ServletContextListener` і позначений `@WebListener`, тому Jetty знаходить його під час
сканування анотацій і викликає `contextInitialized()` **один раз під час старту додатку, ще до першого запиту**. У ньому:

1. створюється каталог `./data` (якщо його немає);
2. створюється пул з'єднань `JdbcConnectionPool` для URL `jdbc:h2:file:./data/guest;AUTO_SERVER=TRUE`
   (H2 сам створює файл `guest.mv.db` при першому під'єднанні);
3. виконується DDL `CREATE TABLE IF NOT EXISTS comments (...)` з `id ... GENERATED ALWAYS AS IDENTITY`,
   тому повторні запуски безпечні й дані зберігаються між перезапусками;
4. об'єкт `CommentDao` кладеться в атрибут `ServletContext`, звідки його бере `CommentsServlet.init()`;
5. пишеться `INFO`-лог з URL і шляхом до файлу БД.

Якщо ініціалізація не вдалася, лог отримує `ERROR` і кидається виняток, тому додаток не стартує в
напівробочому стані. У `contextDestroyed()` пул з'єднань закривається (`dispose()`).
Отже, `AppInit` — єдина точка підготовки інфраструктури (БД, DAO) для всього додатку.

### 3. Навіщо `<packaging>war</packaging>` і як Maven запускає додаток на Jetty?

`war` (Web Application Archive) каже Maven зібрати проєкт як веб-додаток для сервлет-контейнера, а не як звичайний `jar`.
У стандартній структурі WAR вміст `src/main/webapp` потрапляє в корінь архіву, скомпільовані класи і ресурси —
у `WEB-INF/classes`, а залежності зі scope `compile` (H2, Jackson, Logback) — у `WEB-INF/lib`.
`jakarta.servlet-api` має scope `provided`, бо цей API дає сам контейнер, тому в WAR він не потрапляє.

`mvn jetty:run` запускає `jetty-maven-plugin`. Він спершу виконує фази до `test-compile`, а потім
піднімає вбудований Jetty 11 і розгортає додаток **прямо з `target/classes` і `src/main/webapp`**
(без пакування в `.war`). Порт (8080) і контекст (`/`) задані в конфігурації плагіна.
Jetty сканує анотації `@WebServlet` / `@WebListener`, тому `web.xml` не потрібен.
Готовий архів для розгортання на зовнішньому сервері збирається командою `mvn package`.

### 4. Яку відповідь і код повертає сервер при успішному додаванні? Які коди для помилок?

* **Успіх:** `204 No Content`, тіла немає. Клієнт лише перевіряє статус і потім заново завантажує список через `GET /comments`.
* **`400 Bad Request`**: не пройшла валідація (порожній або відсутній `author` чи `text`, `author` > 64 символи,
  `text` > 1000 символів, некоректний JSON). Тіло: `{"error":"author is required"}` тощо.
* **`500 Internal Server Error`**: збій бази даних (`SQLException` під час запису або читання).
  Тіло `{"error":"Database error"}`, а деталі з винятком пишуться в лог на рівні `ERROR`.
