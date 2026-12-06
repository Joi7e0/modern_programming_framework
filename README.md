# Сучасні фреймворки програмування

Практичні завдання з розробки веб-застосунків на Java (Jakarta Servlet, Maven, Jetty, JDBC/H2).

**Студент:** Гаврилов М. А. · **Група:** ІН.м-62 · **Викладач:** [П'ятаченко Владислав Юрійович]

## Завдання

| № | Тема | Каталог | Звіт |
|---|---|---|---|
| 1 | Базовий додаток «Книга відгуків» (Maven + Jetty + JDBC/H2) | [guestbook](guestbook/) | [PDF](Zvit_Katalog/lab1.pdf) |
| 2 | Трирівнева архітектура: core / persistence / web, ArchUnit | [bookcatalog](bookcatalog/) | [PDF](Zvit_Katalog/lab2.pdf) |


Опис, ендпоїнти і деталі кожного завдання — у README його каталогу.

## Середовище

JDK 21 · Maven 3.9 · Jetty 11 · H2 2.3 · Jackson 2.18 · SLF4J + Logback · JUnit 5 · ArchUnit 1.3

## Запуск

```bash
cd #назава проекту 
mvn clean install      
mvn jetty:run           # для багатомодульних
```

