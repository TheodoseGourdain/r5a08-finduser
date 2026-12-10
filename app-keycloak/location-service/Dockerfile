# Etape 1 : compilation (le cache Maven est conserve entre deux builds)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -q -B package -DskipTests

# Etape 2 : image d'execution, sans Maven ni code source
FROM eclipse-temurin:21-jre
RUN useradd --system app
USER app
COPY --from=build /src/target/*.jar /app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
