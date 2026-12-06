# Сучасні фреймворки програмування

Практичні завдання з розробки веб-застосунків на Java (Jakarta Servlet, Maven, Jetty, JDBC/H2).

**Студент:** Гаврилов М. А. · **Група:** ІН.м-62 · **Викладач:** [П'ятаченко Владислав Юрійович](https://mix.sumdu.edu.ua/info/userinfo/bronzeghoste)

## Завдання

| № | Тема | Каталог | Звіт |
|---|---|---|---|
| 1 | Базовий додаток «Книга відгуків» (Maven + Jetty + JDBC/H2) | [guestbook](guestbook/) | [PDF](guestbook/docs/Zavdannia1_Knyha_vidhukiv_zvit.pdf) |
| 2 | Трирівнева архітектура: core / persistence / web, ArchUnit | [bookcatalog](bookcatalog/) | [PDF](bookcatalog/docs/Zavdannia2_3-rivneva_arhitektura_zvit.pdf) |
| 3 | _…_ | | |

Опис, ендпоїнти і деталі кожного завдання — у README його каталогу.

## Середовище

JDK 21 · Maven 3.9 · Jetty 11 · H2 2.3 · Jackson 2.18 · SLF4J + Logback · JUnit 5 · ArchUnit 1.3

## Запуск

```bash
cd #назава проекту 
mvn clean install       # збирання, тести
mvn jetty:run           # для багатомодульних
```

