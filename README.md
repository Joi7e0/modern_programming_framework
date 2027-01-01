# Сучасні фреймворки програмування

Практичні завдання з розробки веб-застосунків на Java (Jakarta Servlet, Javalin, Spring Boot, Spring MVC, Thymeleaf, FreeMarker, JPA/Hibernate, Flyway, Spring Security, Maven, Jetty, H2).

**Студент:** Гаврилов М. А. · **Група:** ІН.м-62 · **Викладач:** П'ятаченко Владислав Юрійович
**Відеоуроки:** [Плейлист на YouTube](https://www.youtube.com/playlist?list=PLL7moOBKwnWzkdIkVD-bRsouxyARK7qLu)

## Завдання

| № | Тема | Каталог | Звіт |
|---|---|---|---|
| 1 | Базовий додаток «Книга відгуків» (Maven + Jetty + JDBC/H2) | [guestbook](guestbook/) | [PDF](Zvit_Katalog/lab_1.pdf) |
| 2 | Трирівнева архітектура: core / persistence / web, ArchUnit | [bookcatalog](bookcatalog/) | [PDF](Zvit_Katalog/lab_2.pdf) |
| 3 | Мікрофреймворк Javalin: маршрути, Context, middleware (гілка `lab3-javalin`) | [bookcatalog](bookcatalog/) | [PDF](Zvit_Katalog/lab_3.pdf) |
| 4 | Spring Core & Boot: біни, DI, `@Bean`, `application.yaml` (гілка `lab4-spring`) | [bookcatalog/boot](bookcatalog/boot/) | [PDF](Zvit_Katalog/lab_4.pdf) |
| 5 | Spring MVC: DispatcherServlet, `@RestController`, `@EnableWebMvc`, обробка помилок (гілка `lab5-mvc`) | [bookcatalog](bookcatalog/) | [PDF](Zvit_Katalog/lab_5.pdf) |
| 6 | Thymeleaf: шаблони, форма з form binding, фрагменти, локалізація (гілка `lab6-thymeleaf`) | [bookcatalog](bookcatalog/) | [PDF](Zvit_Katalog/lab_6.pdf) |
| 7 | FreeMarker: HTML-лист про нову книгу через Gmail SMTP (гілка `lab7-freemarker`) | [bookcatalog](bookcatalog/) | [PDF](Zvit_Katalog/lab_7.pdf) |
| 8 | JPA/Hibernate, Spring Data, Flyway, сторінка коментарів користувача (гілка `lab8-jpa`) | [bookcatalog](bookcatalog/) | [PDF](Zvit_Katalog/lab_8.pdf) |
| 9 | Spring Security: вхід, реєстрація, ролі USER / ADMIN, захист API (гілка `lab9-security`) | [bookcatalog](bookcatalog/) | [PDF](Zvit_Katalog/lab_9.pdf) |
| 10 | Обробка винятків, AOP, тести з Mockito: видалення коментаря (гілка `lab10-exceptions`) | [bookcatalog](bookcatalog/) | [PDF](Zvit_Katalog/lab_10.pdf) |
| 11 | Комплексна: Docker, PostgreSQL і Web Service на Render, Actuator, GitHub Actions (гілка `deploy`) | [bookcatalog](bookcatalog/) | [PDF](Zvit_Katalog/lab_11.pdf) |
| Курсач | «Маршрутник»: вебзастосунок для планування подорожей. Spring Boot, Spring MVC, Thymeleaf, Spring Security (ролі USER / ADMIN), PostgreSQL, Flyway | [traveler-web](traveler-web/) | [PDF](Zvit_Katalog/kursova.pdf) |

Опис, ендпоїнти і деталі кожного завдання — у README його каталогу.

## Середовище

JDK 21 · Maven 3.9 · Jetty 11 · H2 2.3/2.4 · Jackson 2.18 · SLF4J + Logback · JUnit 5/6 · ArchUnit 1.3 · Javalin 6.7 · Spring Boot 4.1 · Hibernate 7 · Flyway 12 · Spring Security 7 · Spring AOP · Mockito · PostgreSQL · Docker · Render · GitHub Actions

## Запуск

Кожна лаба запускається зі свого каталогу (на Windows — двічі клацнути відповідний `.bat`).

| Лаба | Команди | `.bat` | Адреса |
|---|---|---|---|
| 1 | `cd guestbook` → `mvn jetty:run` | `run.bat` | http://localhost:8080/ |
| 2 | `cd bookcatalog` → `mvn clean install` → `mvn -pl web jetty:run` | `test.bat`, `run.bat` | http://localhost:8080/ |
| 3 | `git checkout lab3-javalin` → `cd bookcatalog` → `mvn install` → `mvn -pl web exec:java` | `run-javalin.bat` | http://localhost:7070/books |
| 4 | `git checkout lab4-spring` → `cd bookcatalog` → `mvn install` → `mvn -pl boot spring-boot:run` | `run-boot.bat` | http://localhost:8081/info |
| 5 | `git checkout lab5-mvc` → `cd bookcatalog` → `mvn install` → `mvn -pl web spring-boot:run` | `test.bat`, `run.bat`, `curl-check.bat` | http://localhost:8080/books |
| 6 | `git checkout lab6-thymeleaf` → `cd bookcatalog` → `mvn install` → `mvn -pl web spring-boot:run` | `test.bat`, `run.bat`, `curl-check.bat` | http://localhost:8080/books |
| 7 | як лаба 6 (гілка `lab7-freemarker`); пошта — `mail.local.bat` за зразком `mail.local.bat.example` | `test.bat`, `run.bat` | http://localhost:8080/books/add |
| 8 | як лаба 6 (гілка `lab8-jpa`); H2 Console — `/h2-console` | `test.bat`, `run.bat`, `curl-check.bat` | http://localhost:8080/users/1/comments |
| 9 | як лаба 6 (гілка `lab9-security`); вхід `maksym` / `password` (ADMIN) | `test.bat`, `run.bat`, `curl-check.bat` | http://localhost:8080/login |
| 10 | як лаба 6 (гілка `lab10-exceptions`); `POST /comments/delete` | `test.bat`, `run.bat`, `curl-check.bat` | http://localhost:8080/login |
| 11 | як лаба 6 (гілка `deploy`); у хмарі - Render | `test.bat`, `run.bat`, `db-check.bat` | публічний URL Render, `/actuator/health` |
| Курсач | `cd traveler-web` → `mvn spring-boot:run` (потрібен PostgreSQL, див. [README](traveler-web/README.md)) | `run.bat`, `test.bat` | http://localhost:8080/plans |

Команди лаби 2 — для гілки `main`. Лаби 1, 2, 5-11 і курсач використовують порт 8080, тож одночасно працює лише одна з них.
