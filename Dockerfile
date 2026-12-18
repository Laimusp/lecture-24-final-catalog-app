FROM maven:3-eclipse-temurin-25 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src src
RUN mvn -B package

FROM eclipse-temurin:25-jre
RUN useradd --create-home --uid 10001 appuser
WORKDIR /app
COPY --from=build /workspace/target/lecture-24-final-catalog-app-1.0.0.jar app.jar
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
