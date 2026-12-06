# Сучасні фреймворки програмування

Практичні завдання з розробки веб-застосунків на Java (Jakarta Servlet, Maven, Jetty, JDBC/H2).

**Студент:** Гаврилов М. А. · **Група:** ІН.м-62 · **Викладач:** [П'ятаченко Владислав Юрійович](https://mix.sumdu.edu.ua/info/userinfo/bronzeghoste)

## Завдання

| № | Тема | Каталог | Звіт |
|---|---|---|---|
| 1 | Базовий додаток «Книга відгуків» (Maven + Jetty + JDBC/H2) | [guestbook](guestbook/) | [PDF](Zvit_Katalog/lab_1.pdf) |
| 2 | Трирівнева архітектура: core / persistence / web, ArchUnit | [bookcatalog](bookcatalog/) | [PDF](bookcatalog/docs/Zavdannia2_3-rivneva_arhitektura_zvit.pdf) |

Опис, ендпоїнти і деталі кожного завдання — у README його каталогу.

## Середовище

JDK 21 · Maven 3.9 · Jetty 11 · H2 2.3 · Jackson 2.18 · SLF4J + Logback · JUnit 5 · ArchUnit 1.3

## Запуск

```bash
cd guestbook              # або cd bookcatalog
mvn clean install         # збирання і тести
mvn jetty:run             # для bookcatalog: mvn -pl web jetty:run
```

Застосунок відкривається на http://localhost:8080/.
