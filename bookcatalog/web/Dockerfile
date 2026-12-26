# Лаба 11: Docker-образ веб-модуля для Render.
# Контекст збірки - папка bookcatalog (у ній батьківський pom.xml і модулі core / persistence / web).
# На Render: Dockerfile Path = bookcatalog/web/Dockerfile, Docker Build Context Directory = bookcatalog.
# Локально (якщо є Docker): з папки bookcatalog -> docker build -f web/Dockerfile -t bookcatalog-web .

# --- 1. Збірка: Maven збирає JAR усередині образу (target/ у git немає, тому JAR не копіюється з ПК) ---
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml ./
COPY core/pom.xml core/
COPY persistence/pom.xml persistence/
COPY web/pom.xml web/
COPY core/src core/src
COPY persistence/src persistence/src
COPY web/src web/src
# тести запускає GitHub Actions (mvn test), тут лише збірка web і модулів, від яких він залежить
RUN mvn -B -ntp -DskipTests -pl web -am package

# --- 2. Запуск: лише JRE і готовий JAR ---
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 app
COPY --from=build /build/web/target/bookcatalog-web.jar app.jar
USER app
# профіль prod (application-prod.yaml); пам'ять JVM - частка від ліміту контейнера (безкоштовний Render - 512 МБ)
ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
