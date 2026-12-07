FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app

COPY gradlew .
COPY gradle ./gradle
COPY build.gradle .
COPY settings.gradle .

RUN chmod +x gradlew
RUN ./gradlew dependencies

COPY src ./src
RUN ./gradlew clean build -x test

FROM eclipse-temurin:17-jre-jammy AS runtime
WORKDIR /app

COPY --from=build --chown=10001:10001 \
    /app/build/libs/*.jar \
    app.jar

USER 10001:10001

EXPOSE 8080

CMD ["java", "-jar", "app.jar"]
